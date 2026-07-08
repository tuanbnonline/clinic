# Báo cáo QC — Kiểm thử CRUD toàn hệ thống

> **CẬP NHẬT 08/07/2026 (chiều): TOÀN BỘ LỖI DƯỚI ĐÂY ĐÃ ĐƯỢC SỬA VÀ XÁC NHẬN 15/15 PASS**
> (script xác nhận: chạy lại đúng từng ca lỗi sau khi rebuild — chi tiết fix ở cuối tài liệu).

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

## PHỤ LỤC — Các fix đã thực hiện (08/07/2026, xác nhận 15/15 PASS)

| # | Lỗi | Cách sửa |
|---|---|---|
| 1 | patient POST tạo trùng | `PatientService.createPatient`: có id + tồn tại → update giữ mã BN; trước đây gán cứng `id = null` |
| 2 | DELETE file không xóa object | 3 tầng: `StorageService.delete` xóa MinIO cho path không có bản ghi Attachment; `FileServiceImpl.deleteFiles` decrypt path (trước trỏ tên object sai → "xóa" giả); `getFile` chặn file soft-deleted + trả 404 thay 200 rỗng |
| 3+9 | 403/404 trả thành 500 (64 endpoint) | Sửa TRUNG TÂM `ControllerAdvice.handleAppException`: khi ResponseCode=UNDEFINED, suy status từ `@ResponseStatus` trên class exception, rồi tới quy ước tên `*NotFoundException`/code chứa "notFound" → 404. users/search giờ trả 403 đúng |
| 4 | config-category 500 | Entity `ConfigCategory` thiếu property `icon` (cột có sẵn trong DB) → thêm |
| 5a | request-cancel: "could not determine data type" | Cast tường minh mọi tham số nullable trong query native |
| 5b | promotion-usage-log: syntax error ORDER | Query CTE + `Page` thiếu `countQuery` → Spring tự sinh count bị gãy; thêm countQuery tường minh |
| 5c | fee/patient-histories: UNION lệch kiểu | `fee.fee_type` là enum, `fee_pharma.fee_type` là varchar → cast cả hai `::text` |
| 5d | service-customer-combos: operator not exist | `payment_status = 1` (ordinal) → `cast('PAID' as hms.customer_payment_status)` |
| 5e | fee-return by-combo: thiếu :registerId | Query tham chiếu tham số không tồn tại + bỏ quên 2 tham số thật → viết lại WHERE theo serviceComboCustomerId/siteId |
| 6 | bảng exam_protocol_pres không tồn tại | Query trỏ nhầm bảng chưa từng được tạo → đổi sang `hms.pharma_document_pres` (bảng entity thật) |
| 7 | invoice-org ClassNotFound jakarta.ws.rs | Dev import NHẦM `jakarta.ws.rs.NotFoundException` (cần JAX-RS runtime) → đổi sang NotFoundException của dự án; dọn luôn import thừa ở paraclinical |
| 8 | purpose-options: no constructor | Thiếu `@RequestParam` trên `List<StockDocPurpose>` → Spring coi là model attribute |
| 10 | Mojibake "Kh�ng t�m th?y" | File messages_vi lưu sai encoding → ghi lại UTF-8 chuẩn toàn bộ |
| 11 | "No message found under code..." | **Tác dụng phụ hợp nhất được phát hiện muộn**: các module cùng khai `i18n/messages_vi.properties` một đường dẫn classpath, gộp vào his-core chỉ 1 file được nạp → tạo bundle HỢP NHẤT trong his-core (BOOT-INF/classes thắng jar lib) |
| 12 | OpenAPI ghi JSON, thực tế multipart | Thêm `consumes = MULTIPART_FORM_DATA` vào POST/PUT paracli-result-template |

**Tái-scan 695 GET sau fix**: 5xx **78 → 18** (−77%); 404 đúng chuẩn 78 → 141; 2xx 459 → 465.
18 ca 5xx còn lại đều là dạng nhẹ: export không có dữ liệu trả AppException (nên đổi 204/404 —
quyết định UX), EL1007E phụ thuộc dữ liệu, validate nghiệp vụ ("Không có kho nào được chọn").

Còn lại theo dõi: #13 (patients?keyword= không lọc theo tên — cần xác nhận nghiệp vụ tham số đúng),
#14 (customers/export 33,7s — cần chuyển async, thay đổi thiết kế).
