# RÀ SOÁT VÀ BỔ SUNG ACTION ENUM

## 📊 TỔNG QUAN

### Actions hiện có (trước khi bổ sung)
```kotlin
VIEW, ADD, EDIT, DELETE, CONFIG, EXPORT, PRINT, APPROVE, CONFIRM, CANCEL, FINISH
```

### Actions đã bổ sung
```kotlin
IMPORT, REJECT, EXECUTE, RELEASE, RESTORE, DUPLICATE, REVERT, ARCHIVE
```

### Tổng số Actions: **19** (từ 11 → 19)

---

## 📋 CHI TIẾT CÁC ACTION

### 1. **CRUD CƠ BẢN** (4 actions)

| Action | Mô tả | Use Case |
|--------|-------|----------|
| `VIEW` | Xem dữ liệu | Xem danh sách, chi tiết |
| `ADD` | Thêm mới | Tạo mới record |
| `EDIT` | Chỉnh sửa | Cập nhật thông tin |
| `DELETE` | Xóa | Xóa record (soft/hard delete) |

### 2. **QUẢN LÝ** (4 actions)

| Action | Mô tả | Use Case | Mới? |
|--------|-------|----------|------|
| `CONFIG` | Cấu hình | Cấu hình hệ thống, settings | ❌ |
| `EXPORT` | Xuất dữ liệu | Export Excel, PDF, CSV | ❌ |
| `IMPORT` | Nhập dữ liệu | Import từ file, bulk insert | ✅ **MỚI** |
| `PRINT` | In ấn | In hóa đơn, báo cáo | ❌ |

**Lý do bổ sung IMPORT:**
- Đối với EXPORT, cần có IMPORT để đối xứng
- Hệ thống cần phân quyền cho việc nhập dữ liệu (có thể nguy hiểm nếu không kiểm soát)

### 3. **WORKFLOW** (7 actions)

| Action | Mô tả | Use Case | Khác biệt | Mới? |
|--------|-------|----------|-----------|------|
| `APPROVE` | Phê duyệt | Duyệt đơn, yêu cầu | - | ❌ |
| `REJECT` | Từ chối | Từ chối đơn (có lý do) | Khác CANCEL | ✅ **MỚI** |
| `CONFIRM` | Xác nhận | Xác nhận nội bộ | Nội bộ | ❌ |
| `CANCEL` | Hủy bỏ | Hủy đơn, hủy lịch | - | ❌ |
| `FINISH` | Hoàn thành | Kết thúc quy trình | - | ❌ |
| `EXECUTE` | Thực hiện | Bắt đầu thực hiện | Khác FINISH | ✅ **MỚI** |
| `RELEASE` | Phát hành | Phát hành kết quả ra ngoài | Khác CONFIRM | ✅ **MỚI** |

**Lý do bổ sung:**

1. **REJECT** (Từ chối):
   - Khác với CANCEL: REJECT = từ chối với lý do (có thể audit), CANCEL = hủy bỏ đơn giản
   - Use case: Từ chối đơn hàng, từ chối yêu cầu thanh toán, từ chối kết quả xét nghiệm

2. **EXECUTE** (Thực hiện):
   - Khác với FINISH: EXECUTE = bắt đầu thực hiện, FINISH = hoàn thành
   - Use case: Bắt đầu thực hiện dịch vụ, bắt đầu xử lý đơn hàng
   - Đã thấy trong code: `ParaclinicalAction.EXECUTED`

3. **RELEASE** (Phát hành):
   - Khác với CONFIRM: RELEASE = phát hành ra ngoài (cho khách hàng), CONFIRM = xác nhận nội bộ
   - Use case: Phát hành kết quả xét nghiệm, phát hành hóa đơn
   - Đã thấy trong code: `ParaclinicalAction.RELEASE_RESULT`

### 4. **QUẢN LÝ DỮ LIỆU** (4 actions) - **TẤT CẢ MỚI**

| Action | Mô tả | Use Case | Mới? |
|--------|-------|----------|------|
| `RESTORE` | Khôi phục | Khôi phục dữ liệu đã xóa | ✅ **MỚI** |
| `DUPLICATE` | Sao chép | Clone record, copy | ✅ **MỚI** |
| `REVERT` | Hoàn nguyên | Rollback về trạng thái trước | ✅ **MỚI** |
| `ARCHIVE` | Lưu trữ | Lưu trữ dữ liệu cũ | ✅ **MỚI** |

**Lý do bổ sung:**

1. **RESTORE** (Khôi phục):
   - Use case: Khôi phục dữ liệu đã soft delete
   - Quan trọng cho audit và data recovery

2. **DUPLICATE** (Sao chép):
   - Use case: Clone đơn hàng, copy template, duplicate record
   - Khác với ADD: ADD = tạo mới từ đầu, DUPLICATE = copy từ record có sẵn

3. **REVERT** (Hoàn nguyên):
   - Use case: Rollback thay đổi, undo operation
   - Quan trọng cho version control và audit trail

4. **ARCHIVE** (Lưu trữ):
   - Use case: Lưu trữ dữ liệu cũ, archive records
   - Khác với DELETE: ARCHIVE = lưu trữ (có thể khôi phục), DELETE = xóa

---

## 🔍 PHÂN BIỆT CÁC ACTION TƯƠNG TỰ

### 1. REJECT vs CANCEL

| Tiêu chí | REJECT | CANCEL |
|----------|--------|--------|
| **Ý nghĩa** | Từ chối với lý do | Hủy bỏ đơn giản |
| **Audit** | Có thể có lý do chi tiết | Không cần lý do |
| **Use case** | Từ chối đơn hàng, yêu cầu | Hủy lịch hẹn, hủy đơn |
| **Workflow** | Có thể yêu cầu phê duyệt lại | Không thể phục hồi |

**Ví dụ:**
- REJECT: Từ chối đơn hàng vì thiếu thông tin → có thể sửa và gửi lại
- CANCEL: Hủy lịch hẹn → không thể phục hồi

### 2. RELEASE vs CONFIRM

| Tiêu chí | RELEASE | CONFIRM |
|----------|---------|---------|
| **Ý nghĩa** | Phát hành ra ngoài | Xác nhận nội bộ |
| **Đối tượng** | Khách hàng, bên ngoài | Nội bộ hệ thống |
| **Use case** | Phát hành kết quả, hóa đơn | Xác nhận đã nhận, đã xử lý |

**Ví dụ:**
- RELEASE: Phát hành kết quả xét nghiệm cho bệnh nhân
- CONFIRM: Xác nhận đã nhận mẫu xét nghiệm (nội bộ)

### 3. EXECUTE vs FINISH

| Tiêu chí | EXECUTE | FINISH |
|----------|---------|--------|
| **Ý nghĩa** | Bắt đầu thực hiện | Hoàn thành |
| **Trạng thái** | Đang xử lý | Đã xong |
| **Use case** | Bắt đầu dịch vụ | Kết thúc dịch vụ |

**Ví dụ:**
- EXECUTE: Bắt đầu thực hiện xét nghiệm
- FINISH: Hoàn thành xét nghiệm

### 4. RESTORE vs ARCHIVE vs DELETE

| Tiêu chí | RESTORE | ARCHIVE | DELETE |
|----------|---------|---------|--------|
| **Ý nghĩa** | Khôi phục | Lưu trữ | Xóa |
| **Có thể phục hồi** | ✅ | ✅ | ⚠️ (soft delete) |
| **Mục đích** | Phục hồi dữ liệu | Lưu trữ dữ liệu cũ | Xóa dữ liệu |

**Ví dụ:**
- RESTORE: Khôi phục record đã xóa
- ARCHIVE: Lưu trữ dữ liệu cũ (không dùng nữa nhưng cần lưu)
- DELETE: Xóa record (soft delete)

---

## 📊 SO SÁNH TRƯỚC VÀ SAU

### Trước khi bổ sung (11 actions)
```
VIEW, ADD, EDIT, DELETE, CONFIG, EXPORT, PRINT, APPROVE, CONFIRM, CANCEL, FINISH
```

### Sau khi bổ sung (19 actions)
```
CRUD: VIEW, ADD, EDIT, DELETE
Quản lý: CONFIG, EXPORT, IMPORT, PRINT
Workflow: APPROVE, REJECT, CONFIRM, CANCEL, FINISH, EXECUTE, RELEASE
Data management: RESTORE, DUPLICATE, REVERT, ARCHIVE
```

### Tăng: **+8 actions** (73% tăng)

---

## ✅ CHECKLIST SỬ DỤNG

### Actions cần sync vào database

Sau khi update enum, cần sync các action mới vào bảng `sys_action`:

```kotlin
// Gọi API sync actions
POST /api/v1/actions/sync
Body: [
  { "code": "IMPORT", "name": "Nhập dữ liệu" },
  { "code": "REJECT", "name": "Từ chối" },
  { "code": "EXECUTE", "name": "Thực hiện" },
  { "code": "RELEASE", "name": "Phát hành" },
  { "code": "RESTORE", "name": "Khôi phục" },
  { "code": "DUPLICATE", "name": "Sao chép" },
  { "code": "REVERT", "name": "Hoàn nguyên" },
  { "code": "ARCHIVE", "name": "Lưu trữ" }
]
```

### Actions cần cập nhật permissions

Cần review và cập nhật permissions cho các resource:
- Resource nào cần IMPORT?
- Resource nào cần REJECT?
- Resource nào cần EXECUTE/RELEASE?
- Resource nào cần RESTORE/DUPLICATE/REVERT/ARCHIVE?

---

## 🎯 KHUYẾN NGHỊ SỬ DỤNG

### 1. **IMPORT**
- Sử dụng cho: Import dữ liệu từ file, bulk insert
- Nên có quyền riêng vì có thể nguy hiểm (data corruption)
- Thường chỉ dành cho admin

### 2. **REJECT**
- Sử dụng cho: Workflow có bước từ chối
- Khác với CANCEL: REJECT có thể có lý do và audit trail
- Ví dụ: Từ chối đơn hàng, từ chối yêu cầu thanh toán

### 3. **EXECUTE**
- Sử dụng cho: Bắt đầu thực hiện dịch vụ
- Thường đi kèm với FINISH
- Ví dụ: Bắt đầu xét nghiệm, bắt đầu điều trị

### 4. **RELEASE**
- Sử dụng cho: Phát hành kết quả ra ngoài
- Khác với CONFIRM: RELEASE = ra ngoài, CONFIRM = nội bộ
- Ví dụ: Phát hành kết quả xét nghiệm, phát hành hóa đơn

### 5. **RESTORE**
- Sử dụng cho: Khôi phục dữ liệu đã xóa
- Quan trọng cho audit và data recovery
- Thường chỉ dành cho admin

### 6. **DUPLICATE**
- Sử dụng cho: Clone record, copy template
- Khác với ADD: DUPLICATE = copy từ record có sẵn
- Ví dụ: Clone đơn hàng, copy template dịch vụ

### 7. **REVERT**
- Sử dụng cho: Rollback thay đổi
- Quan trọng cho version control
- Thường chỉ dành cho admin hoặc người có quyền cao

### 8. **ARCHIVE**
- Sử dụng cho: Lưu trữ dữ liệu cũ
- Khác với DELETE: ARCHIVE = lưu trữ (có thể khôi phục)
- Ví dụ: Lưu trữ hóa đơn cũ, lưu trữ báo cáo cũ

---

## 📝 KẾT LUẬN

**Đã bổ sung 8 actions mới:**
1. ✅ **IMPORT** - Nhập dữ liệu (đối với EXPORT)
2. ✅ **REJECT** - Từ chối (khác CANCEL)
3. ✅ **EXECUTE** - Thực hiện (khác FINISH)
4. ✅ **RELEASE** - Phát hành (khác CONFIRM)
5. ✅ **RESTORE** - Khôi phục
6. ✅ **DUPLICATE** - Sao chép
7. ✅ **REVERT** - Hoàn nguyên
8. ✅ **ARCHIVE** - Lưu trữ

**Tổng số actions: 19** (từ 11 → 19)

**Next steps:**
1. Sync actions mới vào database (`sys_action`)
2. Review và cập nhật permissions cho các resource
3. Update documentation và training materials
4. Test các action mới trong các use case thực tế

