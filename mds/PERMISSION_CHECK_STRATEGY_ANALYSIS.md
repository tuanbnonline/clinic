# PHÂN TÍCH: CHECK PERMISSION THEO MENUID HAY RESOURCE?

## 📊 HIỆN TRẠNG

### Cấu trúc hiện tại

```
Permission = Action + Resource (business concept)
Menu có resourceId (UI concept)
1 Resource → N Menu (1-n relationship)

RBAC Check: menuId → UserRoleMenuAction → Actions
ABAC Check: resourceId/resourceCode → ResourcePolicy → Decision
```

### Vấn đề

1. **Không nhất quán**: RBAC check theo `menuId` nhưng Permission được định nghĩa theo `Resource + Action`
2. **Phụ thuộc UI**: Menu là UI concept, có thể thay đổi khi redesign
3. **Không tận dụng Resource**: Permission structure có Resource nhưng không dùng trong check
4. **Khác biệt với ABAC**: ABAC check theo Resource, RBAC check theo Menu

---

## 🔍 PHÂN TÍCH CÁC OPTIONS

### Option 1: Check theo Resource (RECOMMENDED) ⭐

**Cách hoạt động:**
```kotlin
// 1. Lấy resourceId từ menuId
val menu = menuRepository.findById(menuId)
val resourceId = menu?.resourceId

// 2. Check permission theo resourceId + action
val permissions = permissionRepository.findByResourceIdAndActionId(resourceId, actionId)
val userHasPermission = checkUserHasPermission(userId, siteId, permissions)
```

**Ưu điểm:**
- ✅ **Phù hợp với Permission structure**: Permission = Action + Resource
- ✅ **Nhất quán với ABAC**: Cả RBAC và ABAC đều check theo Resource
- ✅ **Ổn định hơn**: Resource là business concept, ít thay đổi hơn Menu
- ✅ **Reusable**: Một Resource có nhiều Menu, nhưng chỉ cần check 1 lần
- ✅ **Business logic alignment**: Permission được định nghĩa theo business domain

**Nhược điểm:**
- ❌ **Cần map menuId → resourceId**: Menu có thể không có resourceId (null)
- ❌ **Breaking change**: Cần thay đổi query logic và cache keys
- ❌ **Migration effort**: Cần migrate dữ liệu và update tất cả queries

**Implementation:**
```kotlin
// SecurityJDBCClient
fun mergeAllActionByResourceIdAndUserId(
    resourceId: UUID, 
    userId: UUID, 
    siteId: UUID
): List<UserResourceActionProjection> {
    return jdbcClient.sql("""
        SELECT DISTINCT
            surma.user_id,
            surma.menu_id,
            surma.action_id,
            m.resource_id
        FROM system.sys_user_role_menu_action surma
        INNER JOIN system.sys_user_role ur
            ON ur.user_id = surma.user_id
           AND ur.role_id = surma.role_id
           AND ur.site_id = :siteId
        INNER JOIN system.sys_menu m
            ON m.id = surma.menu_id
        WHERE m.resource_id = :resourceId
          AND surma.user_id = :userId
          AND surma.is_active = TRUE
        -- Ưu tiên custom permissions
        ORDER BY surma.action_id, surma.is_custom DESC
    """).param("resourceId", resourceId)
        .param("userId", userId)
        .param("siteId", siteId)
        .query(UserResourceActionProjection::class.java)
        .list()
}
```

---

### Option 2: Check theo MenuId (HIỆN TẠI)

**Cách hoạt động:**
```kotlin
// Check trực tiếp theo menuId
val userActions = securityJDBCClient.mergeAllActionByMenuIdAndUserId(menuId, userId, siteId)
```

**Ưu điểm:**
- ✅ **Đơn giản**: Không cần map menuId → resourceId
- ✅ **Phù hợp UI flow**: Mỗi page có menuId, dễ track
- ✅ **Đã implement**: Không cần thay đổi nhiều

**Nhược điểm:**
- ❌ **Không phù hợp Permission structure**: Permission = Resource + Action, không phải Menu + Action
- ❌ **Phụ thuộc UI**: Menu có thể thay đổi khi redesign
- ❌ **Không nhất quán**: ABAC check theo Resource, RBAC check theo Menu
- ❌ **Redundant**: Nếu 1 Resource có 3 Menu, phải check 3 lần (nhưng cùng permission)

---

### Option 3: Hybrid - Check theo Resource, fallback MenuId

**Cách hoạt động:**
```kotlin
val menu = menuRepository.findById(menuId)
val resourceId = menu?.resourceId

if (resourceId != null) {
    // Check theo Resource (preferred)
    checkByResource(resourceId, userId, siteId, actions)
} else {
    // Fallback về MenuId (backward compatible)
    checkByMenuId(menuId, userId, siteId, actions)
}
```

**Ưu điểm:**
- ✅ **Linh hoạt**: Hỗ trợ cả Resource và Menu
- ✅ **Backward compatible**: Menu không có resourceId vẫn hoạt động
- ✅ **Gradual migration**: Có thể migrate từng bước

**Nhược điểm:**
- ❌ **Phức tạp**: Cần maintain 2 logic
- ❌ **Có thể gây confusion**: Không rõ nên dùng cách nào
- ❌ **Không giải quyết root cause**: Vẫn có 2 cách check

---

### Option 4: Check theo Resource + MenuId (Validation)

**Cách hoạt động:**
```kotlin
// 1. Check theo menuId (như hiện tại)
val userActions = checkByMenuId(menuId, userId, siteId)

// 2. Validate: menu.resourceId phải match với Permission.resourceId
val menu = menuRepository.findById(menuId)
val resourceId = menu?.resourceId
if (resourceId != null) {
    validateResourceConsistency(resourceId, userActions)
}
```

**Ưu điểm:**
- ✅ **Giữ nguyên logic hiện tại**: Không breaking change
- ✅ **Thêm validation**: Đảm bảo consistency
- ✅ **Best of both worlds**: Vừa check menuId, vừa validate resourceId

**Nhược điểm:**
- ❌ **Không giải quyết root cause**: Vẫn check theo menuId
- ❌ **Performance overhead**: Thêm validation step
- ❌ **Chỉ là workaround**: Không phải giải pháp lâu dài

---

## 🎯 KHUYẾN NGHỊ

### **Option 1: Check theo Resource** (RECOMMENDED) ⭐

**Lý do:**
1. **Phù hợp với Permission structure**: Permission = Action + Resource (không phải Menu + Action)
2. **Nhất quán với ABAC**: Cả RBAC và ABAC đều check theo Resource
3. **Business logic alignment**: Resource là business concept, ổn định hơn Menu
4. **Industry best practice**: Hầu hết hệ thống permission check theo Resource, không phải UI element

**Migration path:**
1. **Phase 1**: Thêm method check theo Resource, giữ nguyên method check theo MenuId
2. **Phase 2**: Update `DynamicAccessControlAspect` để ưu tiên check theo Resource, fallback MenuId
3. **Phase 3**: Đảm bảo tất cả Menu có resourceId
4. **Phase 4**: Remove method check theo MenuId, chỉ dùng Resource

**Implementation steps:**
```kotlin
// Step 1: Thêm method check theo Resource
fun mergeAllActionByResourceIdAndUserId(
    resourceId: UUID, 
    userId: UUID, 
    siteId: UUID
): List<UserResourceActionProjection>

// Step 2: Update DynamicAccessControlAspect
val menuId = requestUtils.getMenuId()
val menu = menuRepository.findById(menuId)
val resourceId = menu?.resourceId

if (resourceId != null) {
    // Check theo Resource (preferred)
    checkByResource(resourceId, userId, siteId, actions)
} else {
    // Fallback về MenuId (backward compatible)
    checkByMenuId(menuId, userId, siteId, actions)
}

// Step 3: Update cache keys
// Từ: perm:{userId}:{siteId}:{menuId}
// Sang: perm:{userId}:{siteId}:{resourceId}
```

---

## 📋 SO SÁNH CHI TIẾT

| Tiêu chí | Option 1: Resource | Option 2: MenuId | Option 3: Hybrid | Option 4: Validation |
|----------|-------------------|-----------------|------------------|---------------------|
| **Phù hợp Permission structure** | ✅ | ❌ | ⚠️ | ⚠️ |
| **Nhất quán với ABAC** | ✅ | ❌ | ⚠️ | ⚠️ |
| **Ổn định (không phụ thuộc UI)** | ✅ | ❌ | ⚠️ | ⚠️ |
| **Đơn giản** | ⚠️ | ✅ | ❌ | ⚠️ |
| **Breaking change** | ❌ | ✅ | ⚠️ | ✅ |
| **Performance** | ✅ | ⚠️ | ⚠️ | ❌ |
| **Maintainability** | ✅ | ⚠️ | ❌ | ⚠️ |
| **Industry best practice** | ✅ | ❌ | ⚠️ | ❌ |

---

## 🔧 IMPLEMENTATION PLAN

### Phase 1: Preparation (1-2 days)
- [ ] Thêm method `mergeAllActionByResourceIdAndUserId` vào `SecurityJDBCClient`
- [ ] Thêm method `getResourceId()` vào `RequestUtils` (map từ menuId)
- [ ] Update DTOs để support resourceId
- [ ] Update cache keys để support resourceId

### Phase 2: Hybrid Implementation (2-3 days)
- [ ] Update `DynamicAccessControlAspect` để ưu tiên Resource, fallback MenuId
- [ ] Update `DatabaseSecurityService` và `CacheAsidePermissionMenuService`
- [ ] Test với cả Resource và MenuId
- [ ] Monitor performance và errors

### Phase 3: Data Migration (1 day)
- [ ] Đảm bảo tất cả Menu có resourceId (nếu chưa có thì tạo)
- [ ] Validate data consistency
- [ ] Update documentation

### Phase 4: Full Migration (1-2 days)
- [ ] Remove fallback logic (chỉ check theo Resource)
- [ ] Remove method check theo MenuId
- [ ] Update all tests
- [ ] Update documentation

**Total: 5-8 days**

---

## ⚠️ RISKS & MITIGATION

### Risk 1: Menu không có resourceId
**Mitigation:**
- Phase 2: Fallback về MenuId nếu resourceId null
- Phase 3: Đảm bảo tất cả Menu có resourceId trước khi remove fallback

### Risk 2: Performance degradation
**Mitigation:**
- Cache resourceId mapping (menuId → resourceId)
- Index database properly
- Monitor query performance

### Risk 3: Breaking changes
**Mitigation:**
- Phase 2: Hybrid approach để backward compatible
- Gradual migration với feature flag
- Comprehensive testing

---

## 📝 KẾT LUẬN

**Khuyến nghị: Option 1 - Check theo Resource**

**Lý do chính:**
1. Phù hợp với Permission structure (Action + Resource)
2. Nhất quán với ABAC
3. Ổn định hơn, không phụ thuộc UI
4. Industry best practice

**Migration strategy:**
- Hybrid approach (Phase 2) để backward compatible
- Gradual migration với validation
- Đảm bảo tất cả Menu có resourceId trước khi remove fallback

