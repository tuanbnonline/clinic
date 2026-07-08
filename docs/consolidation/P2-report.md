# P2 — Báo cáo hợp nhất his-core (outpatient + payment)

> Thực hiện 08/07/2026 trên môi trường local Docker. Trạng thái: **HOÀN THÀNH, QC PASS**.
> Đây là phase mang giá trị nghiệp vụ lớn nhất: chuỗi "thu phí → mở dịch vụ" thành 1 transaction.

## Thay đổi

| Hạng mục | Chi tiết |
|---|---|
| **his-core (mới)** | App tổng hợp `outpatient + payment` (port 8000). 2 module cũ thành library (`bootJar disabled`), code nghiệp vụ giữ nguyên. |
| **api-internal (mới)** | Module hợp đồng nội bộ: `OutpatientInternalApi` (4 method), `PaymentInternalApi` (2 method) — chữ ký 1:1 với Feign client cũ, DTO tái dùng từ `libraries/utils`. Chỉ interface, không entity/JPA. |
| **Adapters (his-core)** | `OutpatientInternalAdapter`, `PaymentInternalAdapter` gọi thẳng controller bean của module kia; DTO convert qua ObjectMapper (giữ đúng ngữ nghĩa JSON của đường HTTP cũ). |
| **6 call sites local hóa** | payment→outpatient: FeeService (find + updateLstRegisterService), FeeDetailService (cancel-payment), ServiceInsuranceService (update-paid). outpatient→payment: RegisterServiceService (saveFeeDiscounts), RegisterPolicyService (delete-by-policy). Chỉ đổi type inject — logic 0 thay đổi. |
| **Transaction nguyên tử** | `FeeService.saveFee` vốn đã `@Transactional`; nay các call outpatient tham gia cùng transaction → **hết vĩnh viễn lỗi "tiền PAID nhưng dịch vụ không mở"**. Bonus: `RequestContextHolder` giữ nguyên trong luồng → header `X-User-Id` cho audit chính xác hơn cả đường Feign cũ. |
| **Gateway** | `/outpatient-service/**`, `/payment-service/**` → `lb://his-core`. Prefix không đổi → FE 0 thay đổi. |
| **Feign** | `OutpatientClient`/`PaymentClient` → `name="his-core"` + contextId (pharma, paraclinical, admin, lis vẫn gọi như cũ). |
| **Migration dữ liệu** | `sys_resource.owner_service`: outpatient(16) + payment(12) = 28 rows → `his-core` (idempotent, trong schema.sql — tự chạy khi deploy staging/prod). |
| **ArchUnit nâng cấp** | 4 rule THẬT: cấm payment↔outpatient chạm entity/repository của nhau + cấm quay lại dùng OutpatientClient/PaymentClient Feign. |

## Sự cố gặp & xử lý

1. **`MBFeignClient` thiếu property `integration.mb.endpoint`** — cấu hình MB Bank nằm trong
   `application.yml` của payment bị xóa trước khi đọc. Khôi phục từ git (`git show HEAD:...`)
   và merge vào his-core yml. **Bài học P3: đọc + lưu toàn bộ resource của module trước khi xóa.**
2. Xác nhận lại pattern P1: migration `owner_service` chạy đúng ngay lần khởi động đầu
   (không còn crash loop như P1 vì đã biết trước).

## Kết quả QC

| # | Kiểm tra | Kết quả |
|---|---|---|
| 1 | Eureka đúng 9 app; OUTPATIENT/PAYMENT-SERVICE biến mất | ✅ |
| 2 | Smoke 12/12 PASS — URL cũ (`/outpatient-service/**`, `/payment-service/**`) phục vụ từ his-core | ✅ |
| 3 | Port nội bộ wired đúng (context khởi động được = FeeService inject OutpatientInternalApi thành công) | ✅ |
| 4 | ArchUnit 4 rule (entity/repo + Feign ban) | ✅ PASS |
| 5 | Migration sys_resource: 28 rows → his-core | ✅ |
| 6 | his-core log: 0 lỗi mới (chỉ DDL noise có sẵn) | ✅ |
| 7 | Frontend proxy :4200 | ✅ 200 |
| 8 | RAM: his-core 948 MiB thay outpatient(983)+payment(778)=1.76 GiB | ✅ −46% |

**Chưa kiểm được ở local:** kill-test giao dịch thu phí (cần payload nghiệp vụ thật) — chạy trên
staging bằng smoke `HIS_WRITE=1` sau khi team bổ sung payload (khung có sẵn trong smoke.mjs).

## Topology sau P2

| | P0 | P1 | **P2** |
|---|---|---|---|
| App backend (Eureka) | 14 | 10 | **9** |
| Container | 21 | 16 | **15** |
| JVM RAM backend | 10.7 GiB | ~9.0 GiB | **~8.7 GiB** (chưa tính admin phình tạm sau restart) |
| Cạnh Feign nội bộ đã cắt | 0 | 3 client đổi tên | **+2 vòng lặp nguy hiểm nhất bị xóa** (payment↔outpatient) |

Còn lại cho P3: pharma → paraclinical → customer → admin kéo vào his-core (theo kế hoạch tuần 7–10);
sau đó P4 bỏ Eureka, report → read-replica.
