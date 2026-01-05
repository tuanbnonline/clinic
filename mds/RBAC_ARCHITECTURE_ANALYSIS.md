# PHÂN TÍCH KIẾN TRÚC QUAN HỆ RBAC

## 📊 CẤU TRÚC HIỆN TẠI

### ✅ QUAN HỆ CHUẨN (Qua Permission Layer)

```
User
  └─> UserRole (sys_user_role)
      ├─ userId
      ├─ siteId ✅ (có site scope)
      └─ roleId
          └─> Role
              └─> RolePermission (sys_role_permission)
                  ├─ roleId
                  └─ permissionId
                      └─> Permission (sys_permission)
                          ├─ actionId
                          └─ resourceId
                              └─> Resource (sys_resource)
                                  └─> Menu[] (sys_menu) - 1 resource có nhiều menu
```

**Flow chuẩn:**
1. User có Role tại Site (UserRole có siteId)
2. Role có Permissions (RolePermission)
3. Permission = Action + Resource
4. Resource có nhiều Menu
5. Sync tạo UserRoleMenuAction từ chain trên

### ❌ QUAN HỆ KHÔNG CHUẨN (Bỏ qua Permission)

```
Role
  └─> RoleMenuAction (sys_role_menu_action)
      ├─ roleId
      ├─ menuId
      └─ actionId
          └─> UserRoleMenuAction (sys_user_role_menu_action) - denormalized
              ├─ userId
              ├─ roleId
              ├─ menuId
              ├─ actionId
              ├─ isActive
              └─ isCustom
```

**Vấn đề:**
- Bỏ qua Permission layer → không thể reuse Permission cho nhiều Role
- Không có Resource concept → khó quản lý permissions theo domain
- PermissionService.saveRoleMenuAction() tạo trực tiếp, không qua Permission

---

## 🔴 VẤN ĐỀ NGHIÊM TRỌNG

### 1. **Dual Permission System - 2 cách gán quyền**

**Hiện tại:**
- Cách 1: Role → RolePermission → Permission → (Action + Resource) → Menu ✅ Chuẩn
- Cách 2: Role → RoleMenuAction → (Menu + Action) ❌ Không chuẩn

**Hậu quả:**
- Confusion: Admin không biết dùng cách nào
- Inconsistency: Quyền có thể được tạo từ 2 nguồn khác nhau
- Maintenance: Phải maintain 2 hệ thống song song

**Ví dụ:**
```kotlin
// Cách 1: Qua Permission (chuẩn)
RolePermission(roleId, permissionId) 
  → Permission(actionId=VIEW, resourceId=USER_RESOURCE)
  → Resource → Menu[]

// Cách 2: Trực tiếp (không chuẩn)
RoleMenuAction(roleId, menuId, actionId=VIEW)
  → UserRoleMenuAction(userId, roleId, menuId, actionId)
```

### 2. **UserRoleMenuAction thiếu siteId trong Entity**

**Hiện tại:**
```kotlin
data class UserRoleMenuAction(
    val userId: UUID,
    val roleId: UUID,
    val menuId: UUID,
    val actionId: UUID,
    // ❌ THIẾU: val siteId: UUID
)
```

**Hậu quả:**
- Không thể lưu trữ permissions theo site trong denormalized table
- Phải join với UserRole mỗi lần query (đã fix ở SecurityJDBCClient)
- Sync logic không xét siteId → có thể sync sai permissions

**Fix đã làm:**
- Query join với UserRole để filter theo siteId ✅
- Nhưng entity vẫn thiếu siteId → không thể optimize

### 3. **Sync Logic không xét siteId**

**Vấn đề trong UserRoleMenuActionService.syncUserRoleMenuActions():**
```kotlin
userRoles.forEach { ur ->
    // ❌ Không filter theo siteId
    // ❌ Sync tất cả permissions của role cho tất cả sites của user
}
```

**Hậu quả:**
- User có role ở Site A và Site B
- Sync sẽ tạo permissions cho cả 2 sites
- Nhưng query đã filter theo siteId → OK
- Nhưng denormalized table có dữ liệu thừa

### 4. **Menu không có Action mapping**

**Hiện tại:**
```kotlin
data class Menu(
    val resourceId: UUID?,
    // ❌ Không có actionId
)
```

**Vấn đề:**
- Menu không biết cần Action nào
- Phải suy luận từ: Menu → Resource → Permission → Action
- Không thể gán action trực tiếp cho menu

**Giải pháp hiện tại:**
- Tất cả Actions của Permission được apply cho tất cả Menus của Resource
- Có thể không đúng: Menu A của Resource X chỉ cần VIEW, Menu B cần VIEW+EDIT

---

## ⚠️ VẤN ĐỀ TRUNG BÌNH

### 5. **Permission = Action + Resource (đúng) nhưng thiếu flexibility**

**Hiện tại:**
```kotlin
data class Permission(
    var actionId: UUID?,
    var resourceId: UUID?
)
```

**Vấn đề:**
- 1 Permission = 1 Action + 1 Resource
- Không thể: 1 Permission = nhiều Actions trên 1 Resource
- Phải tạo nhiều Permission records

**Best practice:**
- Permission nên là: Resource + Set<Action>
- Hoặc giữ nguyên nhưng có PermissionGroup

### 6. **Resource không có owner/scope**

**Hiện tại:**
```kotlin
class Resource(
    var ownerService: String?,
    // ❌ Không có siteId, tenantId
)
```

**Vấn đề:**
- Resource là global, không có scope
- Không thể có Resource khác nhau cho từng Site/Tenant

---

## ✅ ĐIỂM TỐT

1. **UserRole có siteId** ✅ - Multi-tenant support
2. **Denormalized UserRoleMenuAction** ✅ - Performance tốt
3. **isActive flag** ✅ - Có thể disable permissions
4. **isCustom flag** ✅ - Phân biệt custom vs synced permissions
5. **Resource → Menu mapping** ✅ - 1 Resource có nhiều Menu

---

## 🎯 ĐỀ XUẤT CẢI THIỆN

### Priority 1: Fix Dual System

**Option A: Loại bỏ RoleMenuAction (Recommended)**
- Chỉ dùng Permission-based system
- Migration: Convert RoleMenuAction → RolePermission + Permission
- Remove PermissionService.saveRoleMenuAction()

**Option B: Deprecate Permission System**
- Chỉ dùng RoleMenuAction
- Migration: Convert RolePermission → RoleMenuAction
- Remove Permission, RolePermission entities

**Recommendation: Option A** - Permission-based là chuẩn industry

### Priority 2: Thêm siteId vào UserRoleMenuAction

```kotlin
data class UserRoleMenuAction(
    val userId: UUID,
    val siteId: UUID,  // ADD
    val roleId: UUID,
    val menuId: UUID,
    val actionId: UUID,
    var isActive: Boolean = true,
    val isCustom: Boolean = false
)
```

**Benefits:**
- Không cần join với UserRole khi query
- Có thể index (userId, siteId, menuId) cho performance
- Sync logic rõ ràng hơn

### Priority 3: Fix Sync Logic

```kotlin
fun syncUserRoleMenuActions() {
    userRoles.forEach { ur ->
        // ✅ Filter theo siteId
        val rolePerms = rolePermissions.filter { 
            it.id.roleId == ur.roleId 
        }
        
        // ✅ Sync chỉ cho site này
        syncForSite(ur.userId, ur.siteId, rolePerms)
    }
}
```

### Priority 4: Menu-Action Mapping (Optional)

```kotlin
data class Menu(
    val resourceId: UUID?,
    val requiredActions: Set<Action>? = null  // Optional
)
```

**Logic:**
- Nếu `requiredActions` null → dùng tất cả Actions của Permission
- Nếu có → chỉ dùng Actions trong set này

---

## 📋 CHECKLIST KIẾN TRÚC CHUẨN

| Aspect | Status | Notes |
|--------|--------|-------|
| User → Role (có siteId) | ✅ | UserRole có siteId |
| Role → Permission | ✅ | RolePermission exists |
| Permission = Action + Resource | ✅ | Permission có actionId + resourceId |
| Resource → Menu | ✅ | Menu có resourceId |
| Denormalized table | ✅ | UserRoleMenuAction cho performance |
| Site isolation | ⚠️ | Query OK nhưng entity thiếu siteId |
| Single source of truth | ❌ | Có 2 cách: Permission vs RoleMenuAction |
| Menu-Action mapping | ⚠️ | Phải suy luận từ Resource |

---

## 🎯 KẾT LUẬN

**Tổng thể: 6.5/10**

**Điểm mạnh:**
- Có Permission layer (chuẩn)
- Multi-site support (UserRole có siteId)
- Denormalized table cho performance

**Điểm yếu:**
- Dual system gây confusion
- Entity thiếu siteId
- Sync logic không xét siteId
- Menu không có action mapping

**Recommendation:**
1. **Immediate:** Fix sync logic để xét siteId
2. **Short-term:** Thêm siteId vào UserRoleMenuAction entity
3. **Long-term:** Loại bỏ RoleMenuAction, chỉ dùng Permission-based system

