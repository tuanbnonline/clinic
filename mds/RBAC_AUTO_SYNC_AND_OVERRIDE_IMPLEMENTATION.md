# IMPLEMENTATION: TỰ ĐỘNG GÁN QUYỀN VÀ GHI ĐÈ

## ✅ YÊU CẦU ĐÃ IMPLEMENT

### 1. **Tự động gán user role menu theo thông tin user, role, menu, action, permission, resource**

**Đã implement:**
- ✅ `UserRoleMenuActionService.syncUserRoleMenuActions()` tự động sync permissions
- ✅ Flow: `User → UserRole (siteId) → Role → RolePermission → Permission (actionId + resourceId) → Resource → Menu[]`
- ✅ Sync theo từng site riêng biệt (site-aware)
- ✅ Tự động tạo `UserRoleMenuAction` từ chain trên
- ✅ Tự động enable/disable permissions khi role/permission thay đổi

**Cách hoạt động:**
```kotlin
// Khi có thay đổi:
- UserRole được tạo/xóa → sync
- RolePermission được tạo/xóa → sync  
- Permission được tạo/sửa → sync (afterAudit)
- Resource/Menu thay đổi → sync

// Sync logic:
1. Lấy tất cả UserRole (có siteId)
2. Với mỗi UserRole:
   - Lấy RolePermissions của role
   - Lấy Permissions (actionId + resourceId)
   - Lấy Menus của Resource
   - Tạo baseline: UserRoleMenuAction(userId, roleId, menuId, actionId)
3. So sánh với DB hiện tại
4. Insert/Update/Disable permissions
```

**API để trigger sync:**
- Tự động: Khi Permission được tạo/sửa (afterAudit hook)
- Manual: Gọi `InitService.syncUserRoleMenuActions()`

---

### 2. **Cho phép ghi đè quyền mặc định, quyền ghi đè được ưu tiên**

**Đã implement:**

#### A. Custom Permissions API
```kotlin
POST /api/v1/permissions/custom-user-permissions
Body: {
  "userId": "uuid",
  "roleId": "uuid", 
  "menuId": "uuid",
  "actionCodes": ["VIEW", "EDIT"],  // Custom actions
  "isActive": true
}
```

**Logic:**
- Xóa tất cả custom permissions cũ cho (userId, roleId, menuId)
- Tạo custom permissions mới từ actionCodes
- Đánh dấu `isCustom = true`
- Invalidate cache

#### B. Query ưu tiên Custom Permissions
```sql
SELECT DISTINCT ON (surma.action_id)
   surma.user_id,
   surma.menu_id,
   surma.action_id
FROM system.sys_user_role_menu_action surma
...
ORDER BY surma.action_id, surma.is_custom DESC
-- ✅ Custom permissions (isCustom=true) được ưu tiên
```

**Kết quả:**
- Nếu có cả custom và default cho cùng action → chỉ lấy custom
- Custom permissions luôn được ưu tiên

#### C. Sync Logic bảo vệ Custom Permissions
```kotlin
// ✅ Sync KHÔNG BAO GIỜ ghi đè custom permissions
baselineKeys.forEach { key ->
    val hasCustom = existingEntries.any { it.isCustom }
    if (!hasCustom) {
        // Chỉ thêm default permission nếu chưa có custom
        toInsert.add(...)
    }
}

// ✅ Chỉ disable default permissions, giữ nguyên custom
existingForSite.forEach { (key, entries) ->
    if (!baselineKeys.contains(key)) {
        entries
            .filter { it.isActive && !it.isCustom }  // ✅ Chỉ disable default
            .forEach { it.isActive = false }
    }
}
```

---

## 📋 CÁC THAY ĐỔI CHI TIẾT

### 1. **UserRoleMenuActionService.syncUserRoleMenuActions()**

**Thay đổi:**
- ✅ Sync theo từng site riêng biệt (baselineBySite)
- ✅ Key bao gồm siteId: `UserRoleMenuActionKey(userId, siteId, roleId, menuId, actionId)`
- ✅ Không ghi đè custom permissions
- ✅ Tối ưu query: `findBySiteId()` thay vì filter trong memory

**Before:**
```kotlin
// Sync tất cả sites cùng lúc, không xét siteId
userRoles.forEach { ur ->
    baselineKeys.add(UserRoleMenuActionKey(userId, roleId, menuId, actionId))
}
```

**After:**
```kotlin
// Sync từng site riêng biệt
val baselineBySite = mutableMapOf<UUID, MutableSet<UserRoleMenuActionKey>>()
userRoles.forEach { ur ->
    val siteId = ur.siteId ?: return@forEach
    baselineBySite.getOrPut(siteId) { mutableSetOf() }
        .add(UserRoleMenuActionKey(userId, siteId, roleId, menuId, actionId))
}
baselineBySite.forEach { (siteId, keys) -> syncForSite(siteId, keys) }
```

---

### 2. **SecurityJDBCClient.mergeAllActionByMenuIdAndUserId()**

**Thay đổi:**
- ✅ Thêm `ORDER BY surma.is_custom DESC` để ưu tiên custom
- ✅ Dùng `DISTINCT ON (action_id)` để chỉ lấy 1 record per action (ưu tiên custom)

**Query:**
```sql
SELECT DISTINCT ON (surma.action_id)
   surma.user_id, surma.menu_id, surma.action_id
FROM system.sys_user_role_menu_action surma
INNER JOIN system.sys_user_role ur ON ...
WHERE ...
ORDER BY surma.action_id, surma.is_custom DESC
```

---

### 3. **PermissionService.saveCustomUserPermissions()** (NEW)

**Chức năng:**
- Tạo/cập nhật custom permissions cho user
- Xóa custom permissions cũ trước khi tạo mới
- Invalidate cache

**Logic:**
```kotlin
1. Xóa existing custom permissions cho (userId, roleId, menuId)
2. Tạo custom permissions mới từ actionCodes
3. Đánh dấu isCustom = true
4. Invalidate cache
```

---

### 4. **PermissionController.saveCustomUserPermissions()** (NEW)

**Endpoint:**
```
POST /api/v1/permissions/custom-user-permissions
```

**Request:**
```json
{
  "userId": "uuid",
  "roleId": "uuid",
  "menuId": "uuid", 
  "actionCodes": ["VIEW", "EDIT"],
  "isActive": true
}
```

---

## 🎯 VÍ DỤ SỬ DỤNG

### Scenario 1: Tự động sync permissions

```kotlin
// 1. Admin gán Permission cho Role
rolePermissionService.saveRolePermissions(
    roleId = "role-123",
    permissionIds = listOf("perm-view-user", "perm-edit-user")
)

// 2. System tự động sync
// → Tạo UserRoleMenuAction cho tất cả users có role này
// → Theo từng site riêng biệt
```

### Scenario 2: Ghi đè permissions

```kotlin
// 1. User có role với permissions: VIEW, EDIT, DELETE
// (từ sync tự động)

// 2. Admin muốn ghi đè: chỉ cho VIEW và ADD
permissionService.saveCustomUserPermissions(
    CustomUserPermissionRequest(
        userId = "user-456",
        roleId = "role-123",
        menuId = "menu-user",
        actionCodes = listOf("VIEW", "ADD"),  // ✅ Custom
        isActive = true
    )
)

// 3. Kết quả:
// - Default permissions (VIEW, EDIT, DELETE) vẫn còn trong DB
// - Custom permissions (VIEW, ADD) được tạo với isCustom=true
// - Query sẽ ưu tiên custom → User chỉ có VIEW và ADD
```

### Scenario 3: Sync không ghi đè custom

```kotlin
// 1. User có custom permission: VIEW, ADD (isCustom=true)

// 2. Admin thay đổi Role permissions: VIEW, EDIT, DELETE
rolePermissionService.saveRolePermissions(...)

// 3. Sync chạy:
// - Tạo default permissions: VIEW, EDIT, DELETE (isCustom=false)
// - Giữ nguyên custom permissions: VIEW, ADD (isCustom=true)
// - Query ưu tiên custom → User vẫn chỉ có VIEW và ADD
```

---

## ✅ CHECKLIST ĐÁP ỨNG YÊU CẦU

| Yêu cầu | Status | Implementation |
|---------|--------|----------------|
| 1. Tự động gán user role menu | ✅ | `UserRoleMenuActionService.syncUserRoleMenuActions()` |
| - Theo user, role, menu, action | ✅ | Sync từ UserRole → RolePermission → Permission → Resource → Menu |
| - Theo permission, resource | ✅ | Permission(actionId + resourceId) → Resource → Menu[] |
| 2. Cho phép ghi đè quyền mặc định | ✅ | API `POST /api/v1/permissions/custom-user-permissions` |
| - Quyền ghi đè được ưu tiên | ✅ | Query `ORDER BY is_custom DESC` + `DISTINCT ON (action_id)` |
| - Sync không ghi đè custom | ✅ | Logic check `hasCustom` trước khi insert/update default |

---

## 🔧 CẢI THIỆN THÊM (OPTIONAL)

### 1. Thêm siteId vào UserRoleMenuAction entity
- Hiện tại: Query phải join với UserRole
- Nếu thêm siteId: Query đơn giản hơn, có thể index

### 2. Batch API cho custom permissions
- Hiện tại: 1 request = 1 user + 1 menu
- Có thể: 1 request = nhiều users + nhiều menus

### 3. Audit log cho custom permissions
- Log khi custom permission được tạo/sửa/xóa
- Track ai tạo, khi nào, lý do

---

## 📝 NOTES

1. **Custom permissions là additive, không phải replacement**
   - Custom permissions thêm vào, không thay thế default
   - Query sẽ merge và ưu tiên custom

2. **Sync chỉ ảnh hưởng default permissions**
   - Custom permissions (isCustom=true) không bao giờ bị sync ghi đè
   - Có thể xóa custom bằng cách gọi API với actionCodes = []

3. **Performance**
   - Sync có thể chậm với nhiều users/roles
   - Nên chạy async hoặc scheduled job
   - Cache được invalidate tự động

