# P0 — Baseline metrics trước hợp nhất kiến trúc

> **CẬP NHẬT sau P1 (08/07/2026):** platform-service (auth+abac+file+log) đã chạy: 862 MiB
> thay cho 2.43 GiB của 4 JVM cũ (**−1.57 GiB**); schedule-service (530 MiB) gộp vào admin;
> container 21 → 16; khởi động platform 60s. Smoke 12/12 PASS, ArchUnit PASS.
> Xem chi tiết: `docs/consolidation/P1-report.md`.

> Đo ngày 08/07/2026 trên môi trường Docker local (Windows 11, 8 core, 32GB RAM,
> Docker Desktop 29.5.3), dữ liệu restore từ dump production 22/05/2026.
> Dùng làm mốc so sánh cho nghiệm thu P1→P4 (kế hoạch hợp nhất 14 service → 4 deployable).

## 1. Bộ nhớ (docker stats, hệ thống idle sau khởi động)

| Container | RAM | | Container | RAM |
|---|---|---|---|---|
| admin-service | 1.50 GiB | | log-service | 608 MiB |
| outpatient-service | 983 MiB | | lis-service | 605 MiB |
| customer-service | 950 MiB | | report-service | 583 MiB |
| pharma-service | 863 MiB | | abac-service | 546 MiB |
| paraclinical-service | 819 MiB | | schedule-service | 530 MiB |
| payment-service | 778 MiB | | eureka-server | 347 MiB |
| auth-service | 657 MiB | | his-gateway | 343 MiB |
| file-service | 620 MiB | | | |

- **Tổng 15 JVM backend: ≈ 10.7 GiB** ← con số cần giảm về ~3–4 GiB
- Hạ tầng: postgres 370 + kafka 404 + zookeeper 114 + redis 13 + minio 84 ≈ **1.0 GiB**
- Đáng chú ý: `schedule-service` (224 LOC, chỉ chạy 2 cron job) chiếm 530 MiB;
  `abac-service` (346 LOC) chiếm 546 MiB.

## 2. Build & deploy

| Chỉ số | Giá trị |
|---|---|
| Gradle build 15 bootJar (cache deps sẵn) | **15m 35s** |
| Gradle lần đầu (tải dependency) | +~10m |
| Docker image mỗi service | 760–867 MB (15 image ≈ **11.7 GB** registry) |
| Số pipeline CI (gitlab-ci) | 14 |
| Khởi động 1 service (auth, đo thực tế) | **249s** đến trạng thái UP |
| Toàn hệ thống sẵn sàng (14 app đăng ký Eureka) | ~5 phút sau `up -d` |

## 3. Độ trễ API qua gateway (lần gọi đầu, chưa warm JIT — smoke test 08/07/2026)

| Bước | ms |
|---|---|
| POST /auth/validate | 1147 |
| POST /auth/login (kèm build 448 menu) | 1402 |
| GET admin /roles | 23 |
| GET outpatient /patients (search p=0,s=1) | 197 |
| GET payment /fee | 35 |
| GET pharma /fee-pharma | 97 |
| GET customer /appointments | 73 |
| GET paraclinical /paracli-result-template/search | 67 |

> Chạy lại bất kỳ lúc nào bằng: `node tools/smoke-test/smoke.mjs` (12 bước, exit code ≠ 0 nếu FAIL).

## 4. Kiểm kê @Scheduled (chuẩn bị ShedLock trước khi chạy đa instance)

| Vị trí | Lịch | Cần khóa phân tán? |
|---|---|---|
| schedule-service `ResetSeqAtMidNight` (seqGenerate) | 0h hằng ngày | **Có** — reset bộ đếm, chạy đôi sẽ sai số phiếu |
| schedule-service `ResetSeqAtMidNight` (stockpres) | 0h hằng ngày | **Có** |
| admin-service `AbacStartupSync` | mỗi 30s | Nên có (idempotent nhưng tốn tài nguyên khi chạy đôi) |
| libraries/security `RedisHealthWatcher` | mỗi 10s | **Không** — cố ý per-instance |

→ Kế hoạch: thêm ShedLock (LockProvider Redis — Redisson sẵn có) vào P1 khi gộp
schedule vào admin; chưa cần trong P0 vì mỗi service hiện chạy 1 instance.

## 5. Hiện trạng rác đã xử lý / ghi nhận trong P0

| Mục | Kết luận | Hành động |
|---|---|---|
| `pharma-service/application.yml` (root module, ngoài src) | File **rỗng**, lạc chỗ | Đã xóa |
| `settings.gradle.kts` include `gateway` 2 lần | Trùng lặp vô hại | Đã bỏ dòng trùng |
| `mobile-api-service` | Chỉ còn dòng comment trong settings, thư mục không tồn tại | Giữ comment làm dấu vết, không cần làm gì |
| 13 file .kt đặt tên thường (`registerService.kt`, `fee-advance.kt`…) | **Không** trùng tên hoa/thường cùng thư mục → không vỡ build; chỉ sai quy ước | Backlog style, không sửa trong P0 (tránh rebuild ồ ạt) |
| Cột trạng thái chết `status2`, `status_bak`, `fee_status2` (hms) | Dấu vết migration enum cũ | Backlog P3: xóa sau khi xác nhận report không đọc |
| log-service `GET /v1/api-docs` trả 500 | Bug springdoc có sẵn (không chặn nghiệp vụ) | Backlog sửa khi gộp vào platform-service (P1) |

## 6. Mục tiêu so sánh khi nghiệm thu P4

| Chỉ số | Baseline (P0) | Mục tiêu (P4) |
|---|---|---|
| Container | 21 | 10 |
| RAM backend | ~10.7 GiB | ~3–4 GiB |
| Cạnh Feign nội bộ | 36 | 0 |
| Pipeline CI | 14 | 4 |
| Build toàn hệ thống | ~15m | ~5m |
| Khởi động 1 app | ~4m | <1m |
