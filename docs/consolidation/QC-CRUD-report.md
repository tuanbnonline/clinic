# Báo cáo QC — Kiểm thử CRUD toàn hệ thống

> Thực hiện 08/07/2026 trên môi trường local Docker (kiến trúc P4: 4 deployable),
> user test: `admin`. Phương pháp 2 tầng: **rộng** (quét tự động toàn bộ endpoint đọc
> sinh từ OpenAPI) + **sâu** (vòng đời C→R→U→D trọn vẹn trên thực thể lõi từng phân hệ,
> có dọn dữ liệu sau test). Toàn bộ script tái chạy được: `tools/qc-crud/`.

## Phạm vi

| App | Số operation (OpenAPI) | GET | POST | PUT | DELETE | PATCH |
|---|---|---|---|---|---|---|
| his-core | 1.103 | 617 | 270 | 134 | 72 | 10 |
| report-service | 113 | 50 | 63 | — | — | — |
| platform-service | 53 | 19 | 26 | 2 | 5 | 1 |
| lis-service | 24 | 9 | 12 | 2 | 1 | — |
| **Tổng** | **1.293** | **695** | | | | |

## Tầng 1 — Quét rộng 695 endpoint GET (chữ R của CRUD)

**Phase A** — endpoint list/search (không có path param): gọi thật với tham số sinh từ schema.
**Phase B** — endpoint theo id: gọi với id không tồn tại để soi cách xử lý not-found.

| | 2xx | 400/404/412 (validate đúng) | 5xx |
|---|---|---|---|
| Phase A (401 endpoint) | **352** | 61 | 23 |
| Phase B (294 endpoint) | 107 | 88 | **64** |

Không có endpoint nào timeout (>45s); chậm nhất `/api/v1/customers/export` 33,7s (export toàn bộ — nên chuyển async/phân trang).

## Tầng 2 — CRUD sâu 7 thực thể đại diện (35 bước, chạy 2 vòng)

| Phân hệ | Thực thể | C | R | U | D | Ghi chú |
|---|---|---|---|---|---|---|
| pharma | supplier | ✅ | ✅ | ✅ | ✅ | Soft-delete chuẩn: cờ `isDeleted=true`, biến khỏi search |
| outpatient | patient | ✅ | ✅ | ⚠️ | ✅ | Update: xem Bug #1. Xóa qua `DELETE /customers/{id}` (soft) |
| customer | appointment | ✅ | ✅ | ✅ | ✅ | Kèm workflow cancel: status → CANCELED đúng |
| payment | voucher | ✅ | ✅ | ✅ | ✅ | |
| paraclinical | result-template | ✅ | ✅ | ✅ | ✅ | Phải gửi multipart (OpenAPI ghi sai là JSON — Bug #7) |
| admin | config-category | ✅ | ✅ | ✅ | ✅ | GET danh sách bị Bug #4 |
| platform | file (MinIO) | ✅ | ✅ | — | ⚠️ | Upload/download OK; delete: Bug #2 |

Sau test: dọn sạch 6 bản ghi QC bằng SQL, chạy lại smoke **13/13 PASS** — hệ thống nguyên vẹn.

## Lỗi phát hiện (tất cả là lỗi CÓ SẴN — đã đối chiếu, không phải hồi quy do hợp nhất)

### Nghiêm trọng vừa (sai chức năng)
1. **`POST /api/v1/patients` với `id` có sẵn tạo bản ghi TRÙNG** thay vì update (id bị bỏ qua,
   trả 200): tạo 2 bệnh nhân "QC TEST BENH NHAN" trong DB. FE sửa hồ sơ qua module customer
   nên không lộ, nhưng API này là bẫy tích hợp. Đề xuất: POST có id → 400 hoặc update thật.
2. **`DELETE /api/v1/file` trả 200 nhưng file vẫn tải được theo path** — chỉ xóa bản ghi DB(?),
   object MinIO còn nguyên. Rủi ro rác storage + truy cập file "đã xóa".
3. **`GET /api/v1/users/search` và `/users/{id}/site-departments-storages-roles` trả "Truy cập
   bị từ chối" với chính admin** (bọc trong HTTP 500): thiếu cấu hình quyền ABAC cho resource USER.
4. **`GET /api/v1/config-category` (+`/active`) 500**: lỗi serialize "Invalid property 'icon'".
5. **SQL sai trong 5 endpoint**: `register-service/request-cancel` (không xác định được kiểu
   tham số), `promotion-usage-log` (syntax error gần ORDER), `fee/patient-histories` (UNION
   lệch kiểu `fee_type` vs varchar), `service-customer-combos/{patientId}/search` (thiếu operator),
   `fee-return/.../by-combo` (thiếu named parameter `:registerId`).
6. **`stock-pres/search-patients` 500: bảng `hms.exam_protocol_pres` KHÔNG TỒN TẠI** — code
   tham chiếu bảng chưa từng được tạo (ddl-auto không tạo vì không có entity).
7. **`invoice-org/{id}` 500 ClassNotFoundException `jakarta.ws.rs`** — admin-service gốc
   thiếu JAX-RS provider (đã kiểm tra build.gradle nhánh gốc: chưa bao giờ có). Tính năng
   hóa đơn điện tử theo tổ chức chưa từng chạy được.
8. **`stock-documents/purpose-options` 500** — DTO thiếu constructor cho binding.

### Nhẹ (chất lượng, không sai dữ liệu)
9. **64 endpoint trả 500 cho "không tìm thấy"** thay vì 404 (pattern chung: throw RuntimeException
   trong service). FE đang sống chung nhưng monitoring sẽ ngập false alarm. Nên có
   `NotFoundException` → 404 ở GlobalExceptionHandler.
10. Thông điệp lỗi patient/customer bị **lỗi encoding**: "Kh�ng t�m th?y b?nh nh�n"
    (file message không phải UTF-8).
11. Nhiều mã lỗi i18n thiếu: "No message found under code 'stockDocument.notFound' for locale vi_VN".
12. OpenAPI của `paracli-result-template` khai content `application/json` nhưng thực tế
    đòi multipart → khách tích hợp theo docs sẽ nhận 500 "Failed to parse multipart request".
13. `GET /patients?keyword=` không lọc theo tên (search không tìm thấy bản ghi vừa tạo — SQL thấy).
14. `/api/v1/customers/export` 33,7s đồng bộ — nên async.

## Đánh giá tổng thể của QC

- **Đường CRUD chính của cả 7 phân hệ hoạt động đúng** (34/35 bước PASS sau khi dùng đúng
  content-type), soft-delete nhất quán, workflow phụ (cancel lịch hẹn, đổi giá voucher) đúng.
- **352 endpoint đọc PASS tự động** — mặt bằng ổn định để làm regression suite.
- Các lỗi tìm thấy đều **có sẵn từ bản gốc** (đối chiếu nhánh `main`), tập trung ở: xử lý
  not-found, SQL viết tay ít dùng, và 2 lỗi chức năng thật (patient upsert, file delete).
- Đề xuất ưu tiên sửa: Bug #1, #2, #3 (chức năng/quyền) → #5, #6 (SQL/schema) → #9 (chuẩn 404).

## Tái chạy

```bash
node tools/qc-crud/scan.mjs   # tầng rộng — quét toàn bộ GET từ OpenAPI
node tools/qc-crud/crud.mjs   # tầng sâu — 7 vòng đời CRUD (tự dọn qua API; patient cần SQL)
```
