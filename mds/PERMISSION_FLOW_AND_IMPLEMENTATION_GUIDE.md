# HƯỚNG DẪN LUỒNG PHÂN QUYỀN VÀ IMPLEMENTATION

## 📋 MỤC LỤC

1. [Tổng quan luồng phân quyền](#1-tổng-quan-luồng-phân-quyền)
2. [Các bước cấu hình trên giao diện](#2-các-bước-cấu-hình-trên-giao-diện)
3. [Implementation trong Source Code](#3-implementation-trong-source-code)
4. [Ví dụ: Màn hình Quản lý Người dùng](#4-ví-dụ-màn-hình-quản-lý-người-dùng)
5. [Kiểm tra và Debug](#5-kiểm-tra-và-debug)

---

## 1. TỔNG QUAN LUỒNG PHÂN QUYỀN

### 1.1. Kiến trúc tổng quan

```
┌─────────────────────────────────────────────────────────────────┐
│                        BACKEND (Kotlin/Spring Boot)             │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  ┌──────────────┐    ┌──────────────┐    ┌──────────────┐       │
│  │    User      │───▶│  UserRole    │───▶│     Role    │       │
│  │              │    │ (siteId)     │    │              │       │
│  └──────────────┘    └──────────────┘    └──────┬───────┘       │
│                                                 │               │
│  ┌──────────────┐    ┌──────────────┐           │               │
│  │  Permission  │◀───│RolePermission│◀─────────┘               │
│  │(action+res)  │    │              │                           │
│  └──────┬───────┘    └──────────────┘                           │
│         │                                                       │
│         │    ┌──────────────┐    ┌──────────────┐               │
│         └───▶│   Resource   │───▶│     Menu    │               │
│              └──────────────┘    └──────────────┘               │
│                                                                 │
│  ┌──────────────────────────────────────────────────────────┐   │
│  │  UserRoleMenuAction (Denormalized - Performance)         │   │
│  │  - userId, roleId, menuId, actionId, siteId              │   │
│  │  - isActive, isCustom (ghi đè)                           │   │
│  └──────────────────────────────────────────────────────────┘   │
│                                                                 │
│  ┌──────────────────────────────────────────────────────────┐   │
│  │  @Permission(Action.VIEW, Action.EDIT)                   │   │
│  │  → DynamicAccessControlAspect                            │   │
│  │  → PermissionCheckStrategy                               │   │
│  │  → SecurityJDBCClient.verify()                           │   │
│  └──────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────┐
│                        FRONTEND (Angular)                       │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  ┌──────────────────────────────────────────────────────────┐   │
│  │  ActionPermissionService                                 │   │
│  │  - loadActions(menuId) → GET /user-menu-actions          │   │
│  │  - hasAction$(action) → Observable<boolean>              │   │
│  └──────────────────────────────────────────────────────────┘   │
│                                                                 │
│  ┌──────────────────────────────────────────────────────────┐   │
│  │  AppActionPermissionDirective                            │   │
│  │  *appActionPermission="ComponentActions.VIEW"            │   │
│  │  → Show/Hide button/action                               │   │
│  └──────────────────────────────────────────────────────────┘   │
│                                                                 │
│  ┌──────────────────────────────────────────────────────────┐   │
│  │  @RequireActionPermission(ComponentActions.EDIT)         │   │
│  │  → Check permission before method execution              │   │
│  │  → Show MessageService warning if denied                 │   │
│  └──────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────┘
```

### 1.2. Luồng kiểm tra quyền

#### Backend (API Protection)

```
1. Request đến API endpoint
   ↓
2. DynamicAccessControlAspect intercept
   ↓
3. Kiểm tra @Permission annotation
   ↓
4. Lấy userId, menuId, siteId từ RequestUtils
   ↓
5. PermissionCheckStrategy.verify()
   ↓
6. Query UserRoleMenuAction từ DB/Cache
   ↓
7. Kiểm tra user có action cần thiết không
   ↓
8. Nếu có → proceed()
   Nếu không → throw ForbiddenException (403)
```

#### Frontend (UI Protection)

```
1. Component load → ActionPermissionService.loadActions(menuId)
   ↓
2. GET /api/v1/permissions/user-menu-actions?userId=...&menuId=...
   ↓
3. Cache actions trong actionMap (ReplaySubject)
   ↓
4. Directive/Decorator check hasAction$(action)
   ↓
5. Show/Hide button hoặc block method execution
```

### 1.3. Các loại Permission

#### A. Default Permissions (Tự động sync)
- **Nguồn**: Role → RolePermission → Permission → Resource → Menu
- **Cách tạo**: 
  - Admin gán Permission cho Role
  - System tự động sync → UserRoleMenuAction (isCustom=false)
- **Đặc điểm**: 
  - Tự động cập nhật khi Role/Permission thay đổi
  - Có thể bị sync ghi đè (trừ khi có custom)

#### B. Custom Permissions (Ghi đè)
- **Nguồn**: Admin cấu hình trực tiếp cho User
- **Cách tạo**: 
  - POST /api/v1/permissions/custom-user-permissions
  - Tạo UserRoleMenuAction với isCustom=true
- **Đặc điểm**: 
  - Ưu tiên cao hơn default permissions
  - Không bị sync ghi đè
  - Có thể xóa bằng cách gọi API với actionCodes=[]

---

## 2. CÁC BƯỚC CẤU HÌNH TRÊN GIAO DIỆN

### 2.1. Cấu hình cơ bản (Thiết lập ban đầu)

#### Bước 1: Tạo Resource
```
Menu: Quản trị hệ thống → Resource
→ Tạo Resource mới:
   - Code: USER_RESOURCE
   - Name: Quản lý Người dùng
   - Owner Service: admin-service
```

#### Bước 2: Tạo Menu và gán Resource
```
Menu: Quản trị hệ thống → Menu
→ Tạo Menu mới:
   - Code: USER_MANAGEMENT
   - Name: Quản lý Người dùng
   - Resource: USER_RESOURCE (chọn từ dropdown)
   - Path: /user-management
   - Component: USER_MANAGEMENT
```

#### Bước 3: Tạo Permission
```
Menu: Quản trị hệ thống → Permission
→ Tạo Permission mới:
   - Code: PERM_USER_VIEW
   - Action: VIEW (chọn từ dropdown)
   - Resource: USER_RESOURCE (chọn từ dropdown)
```

**Lưu ý**: Cần tạo nhiều Permission cho các Action khác nhau:
- `PERM_USER_VIEW` (Action: VIEW)
- `PERM_USER_ADD` (Action: ADD)
- `PERM_USER_EDIT` (Action: EDIT)
- `PERM_USER_DELETE` (Action: DELETE)
- `PERM_USER_CONFIG` (Action: CONFIG)

#### Bước 4: Tạo Role
```
Menu: Quản trị hệ thống → Role
→ Tạo Role mới:
   - Code: ADMIN
   - Name: Quản trị viên
```

#### Bước 5: Gán Permission cho Role
```
Menu: Quản trị hệ thống → Role → Chọn Role "ADMIN"
→ Tab "Permissions"
→ Chọn các Permission:
   - PERM_USER_VIEW
   - PERM_USER_ADD
   - PERM_USER_EDIT
   - PERM_USER_DELETE
   - PERM_USER_CONFIG
→ Lưu
```

**Lưu ý**: Sau khi lưu, system sẽ tự động sync → tạo UserRoleMenuAction cho tất cả users có role này.

#### Bước 6: Gán Role cho User
```
Menu: Quản trị hệ thống → User → Chọn User
→ Tab "Phòng ban - Vai trò"
→ Thêm:
   - Site: Chọn site
   - Department: Chọn phòng ban
   - Role: ADMIN (chọn từ dropdown)
→ Lưu
```

**Lưu ý**: Sau khi lưu, system sẽ tự động sync → tạo UserRoleMenuAction cho user này tại site này.

### 2.2. Cấu hình nâng cao (Ghi đè quyền)

#### Bước 7: Ghi đè quyền cho User cụ thể
```
Menu: Quản trị hệ thống → Phân quyền
→ Chọn "Người dùng" tab
→ Chọn User cần ghi đè
→ Chọn Menu: USER_MANAGEMENT
→ Chọn Role: ADMIN
→ Chọn Actions: VIEW, ADD (chỉ cho VIEW và ADD, không cho EDIT/DELETE)
→ Lưu
```

**Kết quả**:
- Default permissions (VIEW, ADD, EDIT, DELETE, CONFIG) vẫn còn trong DB
- Custom permissions (VIEW, ADD) được tạo với isCustom=true
- Query sẽ ưu tiên custom → User chỉ có VIEW và ADD

### 2.3. Cấu hình trực tiếp (Role → Menu → Action)

#### Bước 8: Cấu hình trực tiếp Role → Menu → Action
```
Menu: Quản trị hệ thống → Phân quyền
→ Chọn "Vai trò" tab
→ Chọn Role: ADMIN
→ Chọn Menu Group: Quản trị hệ thống
→ Chọn Menu: USER_MANAGEMENT
→ Chọn Actions: VIEW, ADD, EDIT, DELETE, CONFIG
→ Lưu
```

**Lưu ý**: 
- Cách này tạo trực tiếp RoleMenuAction (bỏ qua Permission layer)
- System sẽ tự động tạo UserRoleMenuAction cho tất cả users có role này
- Không khuyến khích dùng cách này (nên dùng Permission-based)

---

## 3. IMPLEMENTATION TRONG SOURCE CODE

### 3.1. Backend Implementation

#### A. Bảo vệ API Endpoint

**File**: `Controller.kt`

```kotlin
import vn.vietlife.core.config.Permission
import vn.vietlife.core.config.Action

@RestController
@RequestMapping("/api/v1/users")
class UserController {
    
    // Bảo vệ endpoint với 1 action
    @GetMapping
    @Permission(Action.VIEW)
    fun getUsers(): BaseResponse<List<User>> {
        // Logic lấy danh sách users
    }
    
    // Bảo vệ endpoint với nhiều actions (user cần có TẤT CẢ)
    @PostMapping
    @Permission(Action.ADD, Action.EDIT)
    fun createUser(@RequestBody user: User): BaseResponse<User> {
        // Logic tạo user
    }
    
    // Bảo vệ endpoint với strict mode (chỉ cho phép nếu action khớp chính xác)
    @DeleteMapping("/{id}")
    @Permission(Action.DELETE, strict = true)
    fun deleteUser(@PathVariable id: UUID): BaseResponse<Unit> {
        // Logic xóa user
    }
    
    // Bảo vệ class-level (tất cả methods trong class)
    @Permission(Action.VIEW)
    class UserController {
        // Tất cả methods đều yêu cầu VIEW permission
    }
}
```

**Giải thích**:
- `@Permission(Action.VIEW)`: User cần có VIEW action trên menu hiện tại
- `@Permission(Action.ADD, Action.EDIT)`: User cần có CẢ ADD VÀ EDIT
- `strict = true`: Chỉ cho phép nếu user có CHÍNH XÁC các actions này (không thừa, không thiếu)
- `dataSource = DataSource.CACHE`: Sử dụng cache (mặc định)
- `dataSource = DataSource.DATABASE`: Query trực tiếp từ DB (khi cache down)

#### B. Custom Permission Service

**File**: `PermissionService.kt`

```kotlin
@Service
class PermissionService {
    
    /**
     * Lưu custom permissions cho user
     * Custom permissions sẽ ghi đè default permissions
     */
    @Transactional
    fun saveCustomUserPermissions(request: CustomUserPermissionRequest) {
        // 1. Xóa custom permissions cũ
        // 2. Tạo custom permissions mới với isCustom=true
        // 3. Invalidate cache
    }
    
    /**
     * Lưu role menu actions (trực tiếp, không qua Permission layer)
     */
    @Transactional
    fun saveRoleMenuAction(roleId: UUID, menuActions: Map<UUID, List<String>>) {
        // 1. Tạo RoleMenuAction
        // 2. Tạo UserRoleMenuAction cho tất cả users có role này
        // 3. Invalidate cache
    }
}
```

### 3.2. Frontend Implementation

#### A. Show/Hide Button với Directive

**File**: `user.component.html`

```html
<!-- Button chỉ hiển thị khi user có VIEW permission -->
<button
  *appActionPermission="ComponentActions.VIEW"
  (click)="getUsers()">
  Tải lại
</button>

<!-- Button chỉ hiển thị khi user có ADD permission -->
<button
  *appActionPermission="ComponentActions.ADD"
  (click)="navigateSave()">
  Thêm mới
</button>

<!-- Button trong table row, chỉ hiển thị khi user có EDIT permission -->
<button
  *appActionPermission="ComponentActions.EDIT"
  (click)="editUser(user.id)">
  Sửa
</button>

<!-- Button trong table row, chỉ hiển thị khi user có DELETE permission -->
<button
  *appActionPermission="ComponentActions.DELETE"
  (click)="deleteUser(user.id)">
  Xóa
</button>

<!-- Button trong menu, chỉ hiển thị khi user có CONFIG permission -->
<button
  *appActionPermission="ComponentActions.CONFIG"
  (click)="navigateSiteDepartmentRole()">
  Cấu hình
</button>
```

**Giải thích**:
- `*appActionPermission="ComponentActions.VIEW"`: Directive sẽ check permission và show/hide button
- Nếu user không có permission → button sẽ không hiển thị
- Directive tự động subscribe vào `ActionPermissionService.hasAction$()` và update UI

#### B. Bảo vệ Method với Decorator

**File**: `user.component.ts`

```typescript
import { RequireActionPermission } from '@utils/action-permission.decorate';
import { ComponentActions } from '@constants/components/actions';
import { MessageService } from 'primeng/api';

export class UserComponent {
  
  constructor(
    private messageService: MessageService,
    // ... other services
  ) {}
  
  /**
   * Method chỉ thực thi khi user có EDIT permission
   * Nếu không có → hiển thị warning message
   */
  @RequireActionPermission(ComponentActions.EDIT)
  editUser(userId: UUID) {
    // Logic edit user
    const editUserPath = this.storeService.getMenuPath(ComponentKeys['USER_MANAGEMENT.EDIT']);
    void this.router.navigate(mapPathParams(editUserPath, { userId }), { relativeTo: this.route });
  }
  
  /**
   * Method chỉ thực thi khi user có DELETE permission
   * Nếu không có → hiển thị warning message
   */
  @RequireActionPermission(ComponentActions.DELETE)
  deleteUser(userId: UUID) {
    // Logic delete user
    this.confirmationService.confirm(
      confirmationDeleteOption({
        accept: () => {
          this.userApiService.deleteUser(userId).pipe(
            handleApiResponse({
              onSuccess: () => {
                this.getUsers();
              },
            }),
          ).subscribe();
        },
      }),
    );
  }
  
  /**
   * Method chỉ thực thi khi user có ADD permission
   */
  @RequireActionPermission(ComponentActions.ADD)
  navigateSave() {
    const newUserPath = this.storeService.getMenuPath(ComponentKeys['USER_MANAGEMENT.NEW']);
    void this.router.navigate([newUserPath], { relativeTo: this.route });
  }
  
  /**
   * Method chỉ thực thi khi user có CONFIG permission
   */
  @RequireActionPermission(ComponentActions.CONFIG)
  navigateSiteDepartmentRole() {
    const configRolePath = this.storeService.getMenuPath(ComponentKeys['USER_MANAGEMENT.SITE_DEPARTMENT_ROLE']);
    void this.router.navigate(mapPathParams(configRolePath, { userId: this.selectedUserId }), { relativeTo: this.route });
  }
}
```

**Giải thích**:
- `@RequireActionPermission(ComponentActions.EDIT)`: Decorator sẽ check permission trước khi thực thi method
- Nếu user không có permission:
  - Method sẽ không được thực thi
  - `MessageService` sẽ hiển thị warning: "Không có quyền thực hiện hành động này."
- Nếu user có permission → method thực thi bình thường

#### C. Dynamic Permission Check (Conditional Action)

**File**: `save-user.component.ts`

```typescript
/**
 * Method với permission động (dựa trên context)
 * - Nếu đang edit (có userId) → cần EDIT permission
 * - Nếu đang tạo mới (không có userId) → cần ADD permission
 */
@RequireActionPermission((ctx) => (ctx.userId ? ComponentActions.EDIT : ComponentActions.ADD))
saveUser() {
  // Logic save user
}
```

**Giải thích**:
- `@RequireActionPermission((ctx) => ...)`: Decorator nhận function để tính toán action động
- `ctx` là context của component (this)
- Function trả về action code (string) dựa trên logic

#### D. Load Actions trong Component

**File**: `user.component.ts`

```typescript
import { ActionPermissionService } from '@commons/permission/action-permission.service';

export class UserComponent implements OnInit {
  
  constructor(
    private actionPermissionService: ActionPermissionService,
    private route: ActivatedRoute,
    // ... other services
  ) {}
  
  ngOnInit(): void {
    // Load actions cho menu hiện tại
    // ActionPermissionService sẽ tự động detect menuId từ route
    // Hoặc có thể load thủ công:
    const menuId = this.route.snapshot.data['id']; // Lấy từ route data
    this.actionPermissionService.loadActions(menuId).subscribe((actions) => {
      console.log('User has actions:', actions);
      // actions = ['VIEW', 'ADD', 'EDIT', 'DELETE', 'CONFIG']
    });
  }
}
```

**Lưu ý**:
- `ActionPermissionService` tự động detect `menuId` từ route data (`route.data['id']`)
- Actions được cache trong `actionMap` (ReplaySubject) để tránh query nhiều lần
- Khi user logout → cache được clear

#### E. Manual Permission Check (Programmatic)

**File**: `user.component.ts`

```typescript
import { firstValueFrom } from 'rxjs';

export class UserComponent {
  
  async checkPermissionBeforeAction() {
    // Check permission programmatically
    const hasEditPermission = await firstValueFrom(
      this.actionPermissionService.hasAction$(ComponentActions.EDIT)
    );
    
    if (hasEditPermission) {
      // User có quyền → thực hiện action
      this.editUser(this.selectedUserId);
    } else {
      // User không có quyền → hiển thị warning
      this.messageService.add({
        severity: 'warn',
        summary: 'Lưu ý',
        detail: 'Bạn không có quyền chỉnh sửa người dùng này.',
      });
    }
  }
}
```

---

## 4. VÍ DỤ: MÀN HÌNH QUẢN LÝ NGƯỜI DÙNG

### 4.1. Component Structure

```
user.component.ts
├── ngOnInit()
│   └── getUsers() // Load danh sách users
├── editUser(userId)
│   └── @RequireActionPermission(ComponentActions.EDIT)
├── deleteUser(userId)
│   └── @RequireActionPermission(ComponentActions.DELETE)
├── navigateSave()
│   └── @RequireActionPermission(ComponentActions.ADD)
└── navigateSiteDepartmentRole()
    └── @RequireActionPermission(ComponentActions.CONFIG)

user.component.html
├── Search form
├── Button "Thêm mới" (*appActionPermission="ComponentActions.ADD")
├── Table users
│   ├── Button "Sửa" (*appActionPermission="ComponentActions.EDIT")
│   ├── Button "Xóa" (*appActionPermission="ComponentActions.DELETE")
│   └── Menu "Cấu hình" (*appActionPermission="ComponentActions.CONFIG")
└── Pagination
```

### 4.2. Implementation Chi Tiết

#### Step 1: Setup Component

**File**: `user.component.ts`

```typescript
import { Component, OnInit } from '@angular/core';
import { ActionPermissionService } from '@commons/permission/action-permission.service';
import { RequireActionPermission } from '@utils/action-permission.decorate';
import { ComponentActions } from '@constants/components/actions';
import { MessageService } from 'primeng/api';

@Component({
  selector: 'app-user',
  templateUrl: './user.component.html',
  styleUrls: ['./user.component.scss'],
})
export class UserComponent implements OnInit {
  
  users: User[] = [];
  
  constructor(
    private actionPermissionService: ActionPermissionService,
    private messageService: MessageService,
    private route: ActivatedRoute,
    private router: Router,
    private userApiService: UserApiService,
    private confirmationService: ConfirmationService,
    private storeService: StoreService,
  ) {}
  
  ngOnInit(): void {
    // ActionPermissionService tự động load actions từ route data
    // Không cần gọi thủ công nếu route đã có data['id']
    this.getUsers();
  }
  
  getUsers() {
    this.userApiService.getUsers(this.searchUserForm.value, this.page)
      .pipe(
        handleApiResponse({
          onSuccess: (data) => {
            this.users = data.content;
            this.totalRecords = data.page.totalElements;
          },
        }),
      )
      .subscribe();
  }
}
```

#### Step 2: Implement Methods với Permission Protection

**File**: `user.component.ts` (tiếp)

```typescript
  /**
   * Edit user - Yêu cầu EDIT permission
   * Nếu không có → hiển thị warning message
   */
  @RequireActionPermission(ComponentActions.EDIT)
  editUser(userId: UUID) {
    const editUserPath = this.storeService.getMenuPath(ComponentKeys['USER_MANAGEMENT.EDIT']);
    void this.router.navigate(mapPathParams(editUserPath, { userId }), { relativeTo: this.route });
  }
  
  /**
   * Delete user - Yêu cầu DELETE permission
   * Nếu không có → hiển thị warning message
   */
  @RequireActionPermission(ComponentActions.DELETE)
  deleteUser(userId: UUID) {
    this.confirmationService.confirm(
      confirmationDeleteOption({
        accept: () => {
          this.userApiService.deleteUser(userId)
            .pipe(
              handleApiResponse({
                onSuccess: () => {
                  this.getUsers(); // Reload danh sách
                },
              }),
            )
            .subscribe();
        },
      }),
    );
  }
  
  /**
   * Navigate to add user page - Yêu cầu ADD permission
   */
  @RequireActionPermission(ComponentActions.ADD)
  navigateSave() {
    const newUserPath = this.storeService.getMenuPath(ComponentKeys['USER_MANAGEMENT.NEW']);
    void this.router.navigate([newUserPath], { relativeTo: this.route });
  }
  
  /**
   * Navigate to config page - Yêu cầu CONFIG permission
   */
  @RequireActionPermission(ComponentActions.CONFIG)
  navigateSiteDepartmentRole() {
    const configRolePath = this.storeService.getMenuPath(ComponentKeys['USER_MANAGEMENT.SITE_DEPARTMENT_ROLE']);
    void this.router.navigate(mapPathParams(configRolePath, { userId: this.selectedUserId }), { relativeTo: this.route });
  }
```

#### Step 3: Implement Template với Directive

**File**: `user.component.html`

```html
<div class="flex flex-col">
  <!-- Search form -->
  <div class="card">
    <p-accordion value="0">
      <p-accordion-panel value="0">
        <p-accordion-header>Tìm kiếm</p-accordion-header>
        <p-accordion-content>
          <form [formGroup]="searchUserForm" (ngSubmit)="getUsers()">
            <!-- Search fields -->
          </form>
        </p-accordion-content>
      </p-accordion-panel>
    </p-accordion>
  </div>

  <!-- Action buttons -->
  <div class="card">
    <div class="flex justify-between items-center">
      <h2>Danh sách Người dùng</h2>
      <div class="flex gap-2">
        <!-- Button "Thêm mới" - chỉ hiển thị khi có ADD permission -->
        <button
          *appActionPermission="ComponentActions.ADD"
          type="button"
          pButton
          label="Thêm mới"
          icon="pi pi-plus"
          (click)="navigateSave()">
        </button>
      </div>
    </div>

    <!-- Users table -->
    <p-table [value]="users" [paginator]="true" [rows]="page.size" [totalRecords]="totalRecords" (onPage)="onPage($event)">
      <ng-template pTemplate="header">
        <tr>
          <th>Tên tài khoản</th>
          <th>Tên nhân viên</th>
          <th>Trạng thái</th>
          <th>Thao tác</th>
        </tr>
      </ng-template>
      <ng-template pTemplate="body" let-user>
        <tr>
          <td>{{ user.userTitle }}</td>
          <td>{{ user.employeeName }}</td>
          <td>
            <p-tag [value]="user.status" [severity]="getStatusSeverity(user.status)"></p-tag>
          </td>
          <td>
            <div class="flex gap-2">
              <!-- Button "Sửa" - chỉ hiển thị khi có EDIT permission -->
              <button
                *appActionPermission="ComponentActions.EDIT"
                type="button"
                pButton
                icon="pi pi-pencil"
                (click)="editUser(user.id)"
                pTooltip="Sửa">
              </button>
              
              <!-- Button "Xóa" - chỉ hiển thị khi có DELETE permission -->
              <button
                *appActionPermission="ComponentActions.DELETE"
                type="button"
                pButton
                icon="pi pi-trash"
                (click)="deleteUser(user.id)"
                pTooltip="Xóa">
              </button>
              
              <!-- Menu "Cấu hình" - chỉ hiển thị khi có CONFIG permission -->
              <button
                *appActionPermission="ComponentActions.CONFIG"
                type="button"
                pButton
                icon="pi pi-cog"
                (click)="showConfigMenu($event, user.id)"
                pTooltip="Cấu hình">
              </button>
            </div>
          </td>
        </tr>
      </ng-template>
    </p-table>
  </div>
</div>
```

#### Step 4: Setup Route với Menu ID

**File**: `app.routes.ts` hoặc `user.routes.ts`

```typescript
export const routes: Routes = [
  {
    path: 'user-management',
    component: UserComponent,
    data: {
      id: 'menu-id-from-database', // Menu ID từ database
      // Hoặc có thể dùng constant:
      // id: MenuIds.USER_MANAGEMENT
    },
  },
];
```

**Lưu ý**: 
- `data['id']` phải khớp với `menuId` trong database
- `ActionPermissionService` sẽ tự động lấy `menuId` từ route data để load actions

### 4.3. MessageService Warning

Khi user không có permission và cố gắng thực hiện action (qua decorator `@RequireActionPermission`), system sẽ tự động hiển thị warning:

```typescript
// Trong action-permission.decorate.ts
messageService.add({
  severity: 'warn',
  summary: 'Lưu ý',
  detail: 'Không có quyền thực hiện hành động này.',
});
```

**Custom Message** (nếu cần):

Có thể modify decorator để custom message:

```typescript
@RequireActionPermission(ComponentActions.EDIT, {
  message: 'Bạn không có quyền chỉnh sửa người dùng này.',
  severity: 'error',
})
editUser(userId: UUID) {
  // ...
}
```

---

## 5. KIỂM TRA VÀ DEBUG

### 5.1. Kiểm tra Permission trong Backend

#### A. Check UserRoleMenuAction trong DB

```sql
-- Kiểm tra permissions của user
SELECT 
    surma.user_id,
    surma.role_id,
    surma.menu_id,
    surma.action_id,
    a.code as action_code,
    surma.is_active,
    surma.is_custom
FROM system.sys_user_role_menu_action surma
INNER JOIN system.sys_action a ON a.id = surma.action_id
WHERE surma.user_id = 'user-uuid-here'
  AND surma.menu_id = 'menu-uuid-here'
  AND surma.is_active = true
ORDER BY surma.is_custom DESC, a.code;
```

#### B. Check API Response

```bash
# Get user menu actions
curl -X GET "http://localhost:8888/admin-service/api/v1/permissions/user-menu-actions?userId=user-uuid&menuId=menu-uuid" \
  -H "Authorization: Bearer token"
```

**Response**:
```json
{
  "success": true,
  "data": [
    {
      "userId": "user-uuid",
      "roleId": "role-uuid",
      "menuId": "menu-uuid",
      "actionId": "action-uuid",
      "action": "VIEW"
    },
    {
      "userId": "user-uuid",
      "roleId": "role-uuid",
      "menuId": "menu-uuid",
      "actionId": "action-uuid",
      "action": "ADD"
    }
  ]
}
```

### 5.2. Kiểm tra Permission trong Frontend

#### A. Check Actions trong Console

```typescript
// Trong component
ngOnInit() {
  this.actionPermissionService.loadActions(this.menuId).subscribe((actions) => {
    console.log('User has actions:', actions);
    // Output: ['VIEW', 'ADD', 'EDIT', 'DELETE', 'CONFIG']
  });
  
  // Check specific action
  this.actionPermissionService.hasAction$(ComponentActions.EDIT).subscribe((hasPermission) => {
    console.log('Has EDIT permission:', hasPermission);
    // Output: true hoặc false
  });
}
```

#### B. Check Directive trong Browser DevTools

1. Mở Browser DevTools (F12)
2. Inspect element (button có `*appActionPermission`)
3. Check trong Elements tab:
   - Nếu button hiển thị → user có permission
   - Nếu button không hiển thị → user không có permission

#### C. Check Decorator trong Console

```typescript
// Khi user click button nhưng không có permission
// Console sẽ log:
// [Permission Denied] Action "EDIT" bị chặn.
```

### 5.3. Debug Common Issues

#### Issue 1: Button không hiển thị dù user có permission

**Nguyên nhân**:
- `menuId` không khớp với route data
- Actions chưa được load
- Cache chưa được invalidate

**Giải pháp**:
```typescript
// 1. Check menuId
console.log('Menu ID:', this.route.snapshot.data['id']);

// 2. Force reload actions
this.actionPermissionService.loadActions(this.menuId).subscribe((actions) => {
  console.log('Actions loaded:', actions);
});

// 3. Check actionMap
console.log('Action map:', this.actionPermissionService.actionMap);
```

#### Issue 2: API trả về 403 dù user có permission

**Nguyên nhân**:
- `menuId` không được truyền trong request header
- `siteId` không khớp
- Permission chưa được sync

**Giải pháp**:
```kotlin
// Check trong Backend
val userId = requestUtils.getUserId()
val menuId = requestUtils.getMenuId()
val siteId = requestUtils.getSiteId()

logger.info("Permission check: userId=$userId, menuId=$menuId, siteId=$siteId")
```

#### Issue 3: Custom permission không được ưu tiên

**Nguyên nhân**:
- Query không có `ORDER BY is_custom DESC`
- Cache chưa được invalidate

**Giải pháp**:
```sql
-- Check query có ORDER BY is_custom DESC không
SELECT DISTINCT ON (surma.action_id)
   surma.action_id,
   surma.is_custom
FROM system.sys_user_role_menu_action surma
WHERE surma.user_id = 'user-uuid'
  AND surma.menu_id = 'menu-uuid'
ORDER BY surma.action_id, surma.is_custom DESC;
```

---

## 6. CHECKLIST IMPLEMENTATION

### Backend Checklist

- [ ] Tạo Resource cho module
- [ ] Tạo Menu và gán Resource
- [ ] Tạo Permissions (VIEW, ADD, EDIT, DELETE, CONFIG, ...)
- [ ] Tạo Role
- [ ] Gán Permissions cho Role
- [ ] Gán Role cho User
- [ ] Thêm `@Permission` annotation vào Controller methods
- [ ] Test API với user có/không có permission

### Frontend Checklist

- [ ] Import `AppActionPermissionDirective` vào component
- [ ] Import `RequireActionPermission` decorator
- [ ] Setup route với `data['id']` = menuId
- [ ] Thêm `*appActionPermission` directive vào buttons
- [ ] Thêm `@RequireActionPermission` decorator vào methods
- [ ] Test UI với user có/không có permission
- [ ] Verify MessageService warning hiển thị đúng

---

## 7. TÓM TẮT

### Luồng hoàn chỉnh:

1. **Backend Setup**:
   - Tạo Resource, Menu, Permission, Role
   - Gán Permission cho Role
   - Gán Role cho User
   - System tự động sync → UserRoleMenuAction

2. **Backend Protection**:
   - Thêm `@Permission(Action.VIEW)` vào Controller methods
   - `DynamicAccessControlAspect` tự động check permission

3. **Frontend Setup**:
   - Setup route với `data['id']` = menuId
   - `ActionPermissionService` tự động load actions

4. **Frontend Protection**:
   - Thêm `*appActionPermission` directive vào buttons → Show/Hide
   - Thêm `@RequireActionPermission` decorator vào methods → Block execution + Warning

5. **Custom Permissions** (nếu cần):
   - Admin cấu hình custom permissions cho user
   - Custom permissions ưu tiên hơn default permissions

---

## 8. TÀI LIỆU THAM KHẢO

- [RBAC Architecture Analysis](./RBAC_ARCHITECTURE_ANALYSIS.md)
- [Auto Sync and Override Implementation](./RBAC_AUTO_SYNC_AND_OVERRIDE_IMPLEMENTATION.md)
- [Action Enum Review](./ACTION_ENUM_REVIEW_FROM_APIS.md)

---

**Tác giả**: AI Assistant  
**Ngày tạo**: 2024  
**Phiên bản**: 1.0

