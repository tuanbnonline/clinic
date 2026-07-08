# P1 — Báo cáo hợp nhất platform-service & giải thể schedule-service

> Thực hiện 08/07/2026 trên môi trường local Docker. Trạng thái: **HOÀN THÀNH, QC PASS**.

## Thay đổi

| Hạng mục | Chi tiết |
|---|---|
| **platform-service (mới)** | App tổng hợp `auth + abac + file + log`. 4 module cũ giữ nguyên code, chuyển thành library (`bootJar disabled`); app class, config, schema.sql hợp nhất tại `platform-service/`. Port 8900. |
| **schedule-service (giải thể)** | 2 cron + entity `seq_generate_table` chuyển vào `admin-service` package `business.schedule.*`; module đã xóa khỏi repo. |
| **ShedLock (mới)** | `system.shedlock` (tạo qua schema.sql của admin) + `JdbcTemplateLockProvider`; gắn `@SchedulerLock` cho 3 job: resetSeq, stockPres, abacStartupSync. |
| **Gateway** | 3 route `/auth-service/**`, `/file-service/**`, `/log-service/**` → `lb://platform-service`. **Prefix không đổi → frontend không sửa gì.** |
| **Feign** | `AuthClient`, `AbacClient`, `FileClient` → `name="platform-service"` + `contextId` riêng (bắt buộc khi nhiều client trùng name). |
| **Compose** | Xóa 5 service khỏi `docker-compose.yml`; thêm `platform-service` (+ Dockerfile chuẩn 2-stage). |

## Sự cố gặp & cách xử lý (kinh nghiệm cho P2/P3)

1. **Kotlin nested comment**: chuỗi `/**` trong ví dụ đường dẫn (`/api/v1/auth/**`) bên trong KDoc
   mở comment lồng → "Unclosed comment". Tránh viết glob-pattern trong block comment.
2. **`sys_resource.owner_service` gắn với `spring.application.name`**: ResourceRegistryService
   (libraries/security) đăng ký resource ABAC theo tên app → app gộp tạo resource mới, vỡ unique
   `(code)` của `sys_resource_attribute` → **crash loop lúc khởi động**. Fix: migration idempotent
   trong `platform-service/src/main/resources/schema.sql` chuyển owner của 4 service cũ về
   `platform-service`. ⚠️ **Bước bắt buộc khi triển khai staging/prod** (schema.sql tự chạy).
   → P2/P3 sẽ gặp lại đúng vấn đề này khi outpatient/payment đổi tên → dùng cùng pattern.
3. **Bean trùng tên giữa module**: WebConfig/JacksonConfig (auth≡abac, giữ bản auth),
   SwaggerConfig (giữ bản file — bản auth bị giới hạn @Profile). Đã xóa bản thừa tận gốc
   (không dựa vào allow-bean-definition-overriding).

## Kết quả QC (12 hạng mục)

| # | Kiểm tra | Kết quả |
|---|---|---|
| 1 | Eureka đúng 10 app, 5 tên cũ biến mất | ✅ |
| 2 | Smoke test 12 bước (URL giữ nguyên 100%) | ✅ 12/12 PASS |
| 3 | Sai mật khẩu bị từ chối, message đúng (500 là hành vi cũ của GlobalExceptionHandler) | ✅ không regression |
| 4 | Refresh-token qua cookie | ✅ 200 |
| 5 | File search qua route cũ `/file-service/**` | ✅ 200 |
| 6 | Migration `sys_resource`: log-service → platform-service (2 rows) | ✅ |
| 7 | Bảng `system.shedlock` tạo tự động | ✅ |
| 8 | Kafka pipeline: login → producer (auth) → consumer (log) → `log.audit_log` +1 row | ✅ |
| 9 | Consumer group `audit-log-group` LAG=0, host = platform | ✅ |
| 10 | ShedLock đã cấp khóa (`abacStartupSync` có row) | ✅ |
| 11 | Abac sync từ admin thành công (hết FeignException sau khi platform lên) | ✅ |
| 12 | Frontend proxy :4200 (validate 200, page 200) + ArchUnit PASS | ✅ |

## Số liệu trước/sau

| Chỉ số | P0 baseline | Sau P1 |
|---|---|---|
| Container | 21 | **16** |
| JVM backend | 15 (10.7 GiB) | **11 (~9.0 GiB)** |
| RAM 4 service gộp | 2.43 GiB (657+546+620+608 MiB) | **862 MiB** (−65%) |
| Khởi động platform | auth riêng đã 249s | **60s** (warm DB) |
| Route/URL frontend | — | **0 thay đổi** |

## Ghi chú vận hành

- Phiên đăng nhập cũ trong Redis mất hiệu lực sau đổi tên service → người dùng đăng nhập lại 1 lần.
- Image cũ của 5 service giữ trong registry ≥ 2 tuần để rollback (trỏ lại route + compose cũ).
- WARN DDL `hms.attachment ... file_object_type` là noise `ddl-auto: update` có sẵn từ trước
  (đã có ở file-service standalone) — sẽ hết khi P2 chuyển sang Flyway + `validate`.
- Phát hiện P0 cần đính chính: **Flyway chưa từng chạy ở admin** (có config, thiếu dependency)
  → P2 đưa Flyway vào là greenfield, không phải mở rộng.
