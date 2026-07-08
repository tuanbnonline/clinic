# VLG SmartHIS — Backend

Hệ thống thông tin bệnh viện (HIS) cho chuỗi phòng khám Vietlife (7 cơ sở).
Kotlin · Spring Boot 3.4.4 · Spring Cloud 2024.0.1 · PostgreSQL · Redis · Kafka (KRaft) · MinIO.

> Frontend (Angular 19 + PrimeNG) nằm ở repo riêng: **[tuanbnonline/clinic-frontend](https://github.com/tuanbnonline/clinic-frontend)**.
> Tách 2 repo vì backend/frontend có vòng đời build – deploy – review độc lập, lịch sử git không liên quan nhau.

## Cấu trúc nhánh — vì sao có 2 nhánh chính

| Nhánh | Nội dung |
|---|---|
| **`clinic`** (mặc định) | Kiến trúc **đã hợp nhất: 4 deployable** — kết quả dự án tinh gọn hệ thống (07–08/2026) |
| `main` | Mã nguồn **gốc 14 microservice** — giữ nguyên để so sánh/diff và truy vết |

Toàn bộ thay đổi hợp nhất gói trong 1 commit `f54a11e8d` trên `clinic` — diff với `main` là thấy đủ phạm vi.

## Vì sao hợp nhất? (tóm tắt lý do kiến trúc)

Hệ thống cũ là **distributed monolith**: 14 service nhưng dùng chung 1 database,
36 cạnh gọi Feign chéo nhau (có vòng lặp outpatient↔payment↔pharma), 434 điểm SQL
chéo schema, 5 service "vỏ rỗng" dưới 2k dòng code. Nghĩa là: chi phí vận hành của
microservice (15 JVM ≈ 10.7 GiB RAM, Eureka, Zookeeper, N pipeline) nhưng **không có**
lợi ích của microservice (không thể deploy độc lập, không thể tách team, lỗi lan chuỗi).

Giải pháp: gom về **modular monolith có ranh giới cứng** — module hóa bên trong
(ArchUnit chặn vi phạm ranh giới), chỉ giữ tách process ở chỗ thật sự cần
(nền tảng, thiết bị xét nghiệm, báo cáo nặng).

## Kiến trúc đích (nhánh `clinic`)

| Deployable | Port | Nội dung | Vì sao tách riêng |
|---|---|---|---|
| **his-core** | 8000 | outpatient + payment + pharma + paraclinical + customer + admin | Lõi nghiệp vụ, các module này vốn gọi nhau dày đặc → chung process, chung transaction |
| **platform-service** | 8900 | auth + abac + file + log | Nền tảng dùng chung, nhịp thay đổi khác nghiệp vụ |
| **lis-service** | 8054 | driver máy xét nghiệm | Cô lập rủi ro thiết bị/driver |
| **report-service** | 8542 | báo cáo, in ấn | Truy vấn nặng — chạy trên **read-replica**, không đè DB ghi |

Cộng hạ tầng: gateway (8888), postgres + postgres-replica, kafka, redis, minio → **11 container**.

Nguyên tắc giữ tương thích: gateway giữ nguyên mọi prefix cũ (`/outpatient-service/**`…)
chỉ đổi đích đến → **frontend 0 dòng thay đổi** qua cả 4 phase.

## Kết quả đo được (local, so với baseline P0)

| Chỉ số | Trước | Sau |
|---|---|---|
| Container | 21 | 11 |
| JVM backend | 15 (10.7 GiB) | 5 (~5 GiB) |
| Hạ tầng discovery | Eureka + Zookeeper | **0** (registry tĩnh + Kafka KRaft) |
| payment ↔ outpatient | HTTP qua registry | in-process, chung transaction (`api-internal`) |
| Frontend thay đổi | — | 0 dòng |

## Hồ sơ từng phase (lý do – cách làm – QC – bài học)

Đọc theo thứ tự trong [`docs/consolidation/`](docs/consolidation/):

1. [P0-baseline.md](docs/consolidation/P0-baseline.md) — đo đạc hiện trạng, smoke test E2E, ArchUnit, Kafka KRaft
2. [P1-report.md](docs/consolidation/P1-report.md) — platform-service (auth+abac+file+log), giải thể schedule, ShedLock
3. [P2-report.md](docs/consolidation/P2-report.md) — his-core (outpatient+payment), `api-internal` thay Feign nội bộ
4. [P3-report.md](docs/consolidation/P3-report.md) — gộp nốt 4 module nghiệp vụ, xử lý trùng bean/entity/REST
5. [P4-report.md](docs/consolidation/P4-report.md) — bỏ Eureka, read-replica cho report, compose cuối, KPI + **backlog còn lại**
6. [QC-CRUD-report.md](docs/consolidation/QC-CRUD-report.md) — kiểm thử CRUD toàn hệ thống: quét 695 endpoint đọc + 7 vòng đời CRUD, 14 lỗi có sẵn được phát hiện (script tái chạy: `tools/qc-crud/`)

## Chạy local (Docker Desktop)

```bash
# 1. Build jar (1 lần, có cache volume):
docker run --rm -v "$(pwd):/home/app" -w /home/app \
  -e GRADLE_USER_HOME=/gradle-cache -v vlg-gradle-cache:/gradle-cache \
  gradle:8.5-jdk17 gradle :gateway:bootJar :platform-service:bootJar \
  :his-core:bootJar :lis-service:bootJar :report-service:bootJar --no-daemon

# 2. Lên toàn bộ (postgres restore từ dump — sửa đường dẫn dump trong docker-compose.local.yml):
docker compose -f docker-compose.yml -f docker-compose.local.yml up -d --build

# 3. Smoke test (13 bước, exit code dùng được cho CI):
node tools/smoke-test/smoke.mjs
```

- Volume postgres có sẵn từ trước P4 thì chạy 1 lần để bật replication:
  `docker exec his-postgres psql -U postgres -d vld_smart_his -f /docker-entrypoint-initdb.d/01-replication.sql`
- Kiểm tra ranh giới module: `gradle :architecture-tests:test`

## Việc còn lại (backlog — chi tiết trong P4-report)

- Port dần 6 Feign-to-self trong his-core sang `api-internal`
- lis-service bỏ SQL trực tiếp vào schema `hms`
- **Chuyển secrets hardcode (JWT, DB, MB Bank, PACS) ra env/vault** — repo đang private, phải làm xong việc này trước khi mở quyền truy cập rộng hơn
- Xóa module `eureka-server` + dependency eureka-client khi ổn định
- CI thật: 4 job build + smoke gate (`.gitlab-ci.yml` hiện là stub)
