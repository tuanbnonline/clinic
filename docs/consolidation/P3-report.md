# P3 — Báo cáo hợp nhất hoàn tất his-core (6 module nghiệp vụ)

> Thực hiện 08/07/2026 local Docker, 2 đợt release. Trạng thái: **HOÀN THÀNH, QC PASS**.
> Kiến trúc đích của kế hoạch đã đạt: **4 deployable** (his-core, platform-service, lis-service*, report-service).
> (*lis-service sẽ đổi tên lis-connector và cắt SQL trực tiếp trong P4.)

## Topology sau P3

| Deployable | Nội dung | RAM |
|---|---|---|
| **his-core** | outpatient + payment + pharma + paraclinical + customer + admin (6 module, ~95k LOC) | 2.42 GiB (thay 5.9 GiB của 6 JVM cũ, **−59%**) |
| **platform-service** | auth + abac + file + log | 866 MiB |
| **lis-service** | driver máy XN | 546 MiB |
| **report-service** | báo cáo | 620 MiB |

**11 container** (từ 21) · **5 app Eureka** (từ 14) · backend JVM ≈ **5.0 GiB** (từ 10.7).

## Thực hiện theo 2 đợt

**Đợt 1 — pharma + paraclinical + customer** (mỗi bước theo playbook P1/P2):
- 2 `PacsFeignClient` trùng name (utils + paraclinical) → thêm `contextId` riêng từng bên.
- 4 bean trùng tên → đặt tên bean tường minh (`@RestController("outpatientCustomerController")`,
  3 `@Service("payment…")`) — không đổi tên class, injection by-type không ảnh hưởng.
- JPA entity name trùng `ServiceComboCustomerHistory` (payment↔customer cùng map 1 bảng)
  → `@Entity(name = "PaymentServiceComboCustomerHistory")` phía payment (đã kiểm không có JPQL string).
- `ServiceMachine` nghi trùng hóa ra bản paraclinical bị comment toàn bộ — không phải entity thật.

**Đợt 2 — admin:**
- REST collision thật duy nhất: `POST /api/v1/pharma-price` (admin CRUD vs pharma tính giá).
  Bản pharma **không có caller nào** (FE chỉ dùng bản admin) → đổi sang `/api/v1/pharma-price/calculate`. **FE: 0 thay đổi.**
- `/api/v1/resources` hóa ra KHÔNG đụng (method+path đầy đủ khác nhau) — giữ nguyên cả hai.
- Bean trùng: `StoragePeriodBeginningService` (admin↔pharma), `PharmaPriceController` → qualify tên bean;
  cặp `SeqGenerateTableService/Repository` (admin P1 ↔ outpatient) → đổi tên bản admin thành `ScheduleSeqReset*`.
- Entity `Banking` thiếu schema → thêm `schema="system"`; kéo theo migration đồng bộ
  `sys_resource.schema_name` (xem Sự cố #2).
- `@EnableScheduling` chuyển lên HisCoreApplication (cron admin + ShedLock chạy trong his-core).

## Sự cố gặp & xử lý (bài học cho team)

1. **Resource ABAC "kẹt đôi" khi boot lỗi giữa chừng**: registry tự tạo bản ghi `his-core` mới
   trước khi migration kịp chuyển bản cũ → thêm bước dọn tự-sửa-chữa vào schema.sql
   (xóa bản his-core **không có attribute** khi còn bản cũ cùng code/schema). Idempotent, chạy mỗi boot.
2. **Đổi `@Table(schema=…)` làm lệch khóa resource**: `sys_resource` khóa theo (code, schema_name,
   owner) — thêm schema tường minh cho `Banking` khiến registry tìm không thấy bản cũ (schema rỗng)
   → crash `BANKING.SITE_ID` unique. Fix: UPDATE đồng bộ schema_name trong migration.
   **Quy tắc rút ra: mọi thay đổi @Table(schema) phải kèm UPDATE sys_resource tương ứng.**
3. **Đổi tên Feign client = phải rebuild MỌI consumer của libraries**: sau khi gộp admin,
   platform/lis/report vẫn chạy jar cũ gọi `admin-service` → login 500 (auth lấy site-menus qua
   AdminClient). Rebuild 3 service là hết. **Monorepo = một lần đổi libraries, redeploy tất cả.**

## Kết quả QC (đầy đủ)

| # | Kiểm tra | Kết quả |
|---|---|---|
| 1 | Eureka đúng 5 app; PHARMA/CUSTOMER/PARACLINICAL/ADMIN-SERVICE biến mất | ✅ |
| 2 | Smoke 12/12 — cả 6 prefix cũ phục vụ từ his-core, FE 0 thay đổi | ✅ |
| 3 | Login flow xuyên app: platform (auth) →Feign→ his-core (admin menu) | ✅ 448 menu |
| 4 | Collision fix: admin `pharma-price/search` 200; pharma `calculate` route sống (400 với body rỗng, không 404) | ✅ |
| 5 | `sys_resource`: 121 rows his-core + 2 platform; BANKING schema_name='system' | ✅ |
| 6 | Kafka pipeline: login → `log.audit_log` +1 | ✅ |
| 7 | ShedLock cấp khóa trong his-core (`abacStartupSync` locked_by = container his-core) | ✅ |
| 8 | Abac sync his-core→platform: 0 FeignException | ✅ |
| 9 | Frontend proxy :4200 validate + page | ✅ 200/200 |
| 10 | ArchUnit 4 rule ranh giới | ✅ PASS |
| 11 | Error scan his-core: chỉ heartbeat transient lúc redeploy + DDL noise có sẵn | ✅ |

## Tech debt ghi nhận (chuyển P4/backlog)

- Các Feign client nội bộ cũ (AdminClient, PharmaClient, CustomerClient, ParaclinicalClient,
  OutpatientClient, PaymentClient) giờ là **Feign-to-self** trong his-core (HTTP loopback):
  hoạt động đúng nhưng nên port dần sang `api-internal` như cặp payment↔outpatient (mỗi sprint 1 client).
- lis-service còn `HisJDBCTemplate` query thẳng `hms.*` → P4: chuyển sang gọi API his-core.
- 2 entity đôi cùng bảng (`service_combo_customer_history`, `sys_user` admin bản đọc) — hợp lệ
  nhưng nên hợp nhất về 1 chủ sở hữu khi ổn định.
- report-service → read-replica (P4).
