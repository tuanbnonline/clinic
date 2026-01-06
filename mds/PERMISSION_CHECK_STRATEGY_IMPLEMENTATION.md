# IMPLEMENTATION: PERMISSION CHECK STRATEGY (TỐI ƯU, DỄ MỞ RỘNG, DỄ CẤU HÌNH)

## 🎯 GIẢI PHÁP ĐÃ IMPLEMENT

### **Strategy Pattern + Configuration-Based Approach**

Giải pháp sử dụng **Strategy Pattern** với **Configuration Properties**, cho phép:
- ✅ **Tối ưu**: Chọn strategy phù hợp (Resource-based cho performance, MenuId cho simplicity)
- ✅ **Dễ mở rộng**: Thêm strategy mới chỉ cần implement interface
- ✅ **Dễ cấu hình**: Switch strategy qua config file, không cần code change
- ✅ **Backward compatible**: Hybrid mode đảm bảo tương thích ngược

---

## 📁 CẤU TRÚC FILES

```
libraries/security/src/main/kotlin/vn/vietlife/sercurity/
├── config/
│   └── PermissionCheckConfig.kt          # Configuration properties
├── strategy/
│   ├── PermissionCheckStrategy.kt        # Strategy interface
│   ├── ResourceBasedPermissionCheckStrategy.kt    # Resource-based (recommended)
│   ├── MenuIdBasedPermissionCheckStrategy.kt       # MenuId-based (current)
│   ├── HybridPermissionCheckStrategy.kt           # Hybrid (fallback)
│   └── PermissionCheckStrategyFactory.kt           # Factory to select strategy
└── DynamicAccessControlAspect.kt          # Updated to use strategy
```

---

## ⚙️ CẤU HÌNH

### 1. Thêm vào `application.properties` hoặc `application.yml`

#### Option A: YAML format
```yaml
security:
  permission-check:
    mode: HYBRID              # RESOURCE | MENU_ID | HYBRID
    fallback-enabled: true    # Only for RESOURCE mode
    cache-menu-to-resource: true
    menu-resource-cache-ttl: 3600  # seconds
```

#### Option B: Properties format
```properties
# Permission check strategy configuration
security.permission-check.mode=HYBRID
security.permission-check.fallback-enabled=true
security.permission-check.cache-menu-to-resource=true
security.permission-check.menu-resource-cache-ttl=3600
```

### 2. Các Mode

| Mode | Mô tả | Khi nào dùng |
|------|-------|--------------|
| **RESOURCE** | Check theo resourceId (recommended) | Khi tất cả Menu đã có resourceId, muốn tối ưu và nhất quán với ABAC |
| **MENU_ID** | Check theo menuId (current) | Khi muốn giữ nguyên logic hiện tại, không có breaking change |
| **HYBRID** | Ưu tiên Resource, fallback MenuId | **Default** - Best choice cho migration và flexibility |

---

## 🔧 CÁCH HOẠT ĐỘNG

### 1. **Resource-Based Strategy** (Recommended)

```kotlin
// Flow:
menuId → getResourceIdFromMenuId() → checkByResourceId()
```

**Ưu điểm:**
- Phù hợp Permission structure (Action + Resource)
- Nhất quán với ABAC
- Ổn định, không phụ thuộc UI
- Performance tốt (1 Resource có thể có nhiều Menu)

**Yêu cầu:**
- Menu phải có `resourceId` (không null)

### 2. **MenuId-Based Strategy** (Current)

```kotlin
// Flow:
menuId → checkByMenuId()
```

**Ưu điểm:**
- Đơn giản, không cần mapping
- Đã được test và stable
- Không breaking change

**Nhược điểm:**
- Phụ thuộc UI structure
- Không nhất quán với Permission structure

### 3. **Hybrid Strategy** (Default - Best Choice)

```kotlin
// Flow:
1. Try Resource-based check
   ├─ Success → Return true
   └─ Fail (no resourceId or no permission)
       └─ Fallback to MenuId-based check
```

**Ưu điểm:**
- **Best of both worlds**: Tối ưu khi có thể, backward compatible luôn
- **Flexible**: Hỗ trợ gradual migration
- **Safe**: Không bao giờ fail nếu MenuId-based hoạt động

---

## 📊 SO SÁNH PERFORMANCE

| Strategy | Query Complexity | Cache Efficiency | Best For |
|----------|------------------|------------------|----------|
| **Resource** | Medium (join với Menu) | High (1 cache cho nhiều Menu) | Production (khi đã có resourceId) |
| **MenuId** | Low (direct query) | Medium (1 cache per Menu) | Development, Legacy |
| **Hybrid** | Medium (try Resource first) | High (Resource) → Medium (MenuId) | **Default** - All cases |

---

## 🚀 MIGRATION PATH

### Phase 1: Setup (Day 1)
```properties
# Start with HYBRID mode (safe, backward compatible)
security.permission-check.mode=HYBRID
security.permission-check.fallback-enabled=true
```

**Action:**
- Deploy code với HYBRID mode
- Monitor logs để xem tỷ lệ Resource vs MenuId fallback
- Đảm bảo không có regression

### Phase 2: Data Migration (Day 2-3)
**Action:**
- Đảm bảo tất cả Menu có `resourceId`
- Update data nếu cần:
  ```sql
  UPDATE system.sys_menu m
  SET resource_id = (SELECT id FROM system.sys_resource WHERE code = '...')
  WHERE m.resource_id IS NULL;
  ```

### Phase 3: Switch to Resource (Day 4)
```properties
# Switch to RESOURCE mode (optimal)
security.permission-check.mode=RESOURCE
security.permission-check.fallback-enabled=true  # Safety net
```

**Action:**
- Monitor performance và errors
- Nếu có issues, fallback về HYBRID

### Phase 4: Remove Fallback (Day 5+)
```properties
# Full Resource mode (no fallback)
security.permission-check.mode=RESOURCE
security.permission-check.fallback-enabled=false
```

**Action:**
- Chỉ khi đã chắc chắn 100% Menu có resourceId
- Monitor closely

---

## 🔍 MONITORING & DEBUGGING

### Logs

Strategy sẽ log khi:
- Resource-based check passes
- Fallback to MenuId-based
- Resource-based check fails

**Example logs:**
```
DEBUG: Permission check passed via Resource-based strategy for menuId: xxx
DEBUG: Falling back to MenuId-based permission check for menuId: xxx
```

### Metrics to Monitor

1. **Strategy usage ratio**: Resource vs MenuId
2. **Fallback rate**: % requests fallback to MenuId
3. **Performance**: Response time per strategy
4. **Errors**: Failures per strategy

---

## 🎨 MỞ RỘNG (EXTENSIBILITY)

### Thêm Strategy Mới

1. **Implement interface:**
```kotlin
@Component
class CustomPermissionCheckStrategy : PermissionCheckStrategy {
    override fun supports(param: VerifyActionParam): Boolean {
        // Check if this strategy can handle the request
    }
    
    override fun verify(param: VerifyActionParam): Boolean {
        // Your custom logic
    }
}
```

2. **Add to factory:**
```kotlin
// PermissionCheckStrategyFactory.kt
fun getStrategy(): PermissionCheckStrategy {
    return when (config.mode) {
        PermissionCheckMode.CUSTOM -> customStrategy
        // ... existing cases
    }
}
```

3. **Add config:**
```kotlin
// PermissionCheckConfig.kt
enum class PermissionCheckMode {
    RESOURCE,
    MENU_ID,
    HYBRID,
    CUSTOM  // New mode
}
```

**Không cần thay đổi:**
- `DynamicAccessControlAspect` (đã dùng factory)
- Existing strategies
- Configuration structure

---

## ✅ CHECKLIST DEPLOYMENT

- [ ] Add configuration to `application.properties`/`application.yml`
- [ ] Set mode to `HYBRID` (default, safe)
- [ ] Deploy and monitor logs
- [ ] Verify no regression
- [ ] Check fallback rate
- [ ] Ensure all Menu have `resourceId` (for Phase 3)
- [ ] Gradually switch to `RESOURCE` mode
- [ ] Monitor performance improvement
- [ ] Remove fallback when stable

---

## 📝 KẾT LUẬN

**Giải pháp này là TỐI ƯU vì:**
1. ✅ **Strategy Pattern**: Dễ mở rộng, maintainable
2. ✅ **Configuration-based**: Switch strategy không cần code change
3. ✅ **Hybrid approach**: Tối ưu khi có thể, safe luôn
4. ✅ **Backward compatible**: Không breaking change
5. ✅ **Performance**: Resource-based tối ưu hơn MenuId-based

**Recommended setup:**
```properties
security.permission-check.mode=HYBRID
security.permission-check.fallback-enabled=true
```

Sau khi đảm bảo tất cả Menu có resourceId:
```properties
security.permission-check.mode=RESOURCE
security.permission-check.fallback-enabled=true
```

