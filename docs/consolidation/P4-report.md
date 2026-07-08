# P4 — Báo cáo phase cuối: bỏ Eureka, compose cuối, read-replica cho report

> Thực hiện 08/07/2026 local Docker. Trạng thái: **HOÀN THÀNH, QC PASS**.
> Kế hoạch hợp nhất 14 service → 4 deployable **kết thúc tại đây**.

## Việc đã làm

### 1. Bỏ Eureka — registry tĩnh (SimpleDiscoveryClient)

Không sửa code: mọi `@FeignClient(name=…)` và route `lb://` của gateway giữ nguyên,
chỉ thay nguồn resolve từ Eureka sang danh sách tĩnh trong config:

```yaml
eureka.client.enabled: false
spring.cloud.discovery.client.simple.instances:
  platform-service: [{ uri: ${PLATFORM_SERVICE_URI:http://localhost:8900} }]
  his-core:         [{ uri: ${HIS_CORE_URI:http://localhost:8000} }]
  lis-service:      [{ uri: ${LIS_SERVICE_URI:http://localhost:8054} }]
  report-service:   [{ uri: ${REPORT_SERVICE_URI:http://localhost:8542} }]
```

- Compose set `*_URI` = tên container; bare-metal dev mặc định localhost.
- Gateway tắt thêm `discovery.locator` (route đã khai báo tường minh đủ).
- `@EnableDiscoveryClient` + dependency eureka-client giữ nguyên trong code (vô hại,
  dễ rollback); module `eureka-server` không còn được deploy — có thể xóa khỏi repo sau.
- Với 4 deployable cố định, Eureka không còn giá trị: thêm 1 điểm chết, chậm boot,
  tốn ~235MiB. Khi nào cần scale ngang / k8s thì dùng DNS của platform đó thay vì Eureka.

### 2. Compose cuối

- Xóa service `eureka-server` (base + local), xóa mọi `depends_on`/env liên quan.
- 11 container: gateway, platform-service, his-core, lis-service, report-service,
  postgres, **postgres-replica (mới)**, kafka (KRaft), redis, minio, angular-frontend.
- zookeeper vẫn ở profile `legacy` (chỉ dành cho môi trường cũ).

### 3. Read-replica cho report-service

Hạ tầng (docker-compose.local.yml):
- `postgres-replica`: hot-standby, clone bằng `pg_basebackup -R` lần đầu, streaming
  qua slot `report_replica`. QC đo lag ~8ms, `in_sync = true`.
- Primary: `wal_level=replica`, mount `docker/postgres/pg_hba.conf` (thêm dòng
  `host replication replicator all scram-sha-256`).
- **Volume có sẵn phải chạy 1 lần**: `docker exec his-postgres psql -U postgres -d vld_smart_his -f /docker-entrypoint-initdb.d/01-replication.sql`
  (volume mới thì init script tự chạy).

Ứng dụng (report-service):
- `ReadReplicaDataSourceConfig`: `AbstractRoutingDataSource` — transaction
  `readOnly=true` → replica, còn lại → primary; bọc `LazyConnectionDataSourceProxy`
  (bắt buộc: JPA lấy connection trước khi cờ readOnly được set, không lazy thì
  100% rơi vào primary). Không set `REPORT_REPLICA_DB_URL` → chạy nguyên primary như cũ.
- 20 service báo cáo gắn `@Transactional(readOnly = true)`.
- `PrintCountService.increasePrintCount` (điểm GHI duy nhất của report-service)
  → `REQUIRES_NEW`: tách transaction riêng để luôn ghi primary kể cả khi được gọi
  từ trong luồng in đang readOnly.

### 4. Smoke test & CI

- `smoke.mjs`: bỏ bước Eureka, thêm bước "gateway sống" + chặng "định tuyến tĩnh"
  kiểm 4 deployable qua api-docs → 13 bước.
- `.gitlab-ci.yml` hiện là stub (chỉ `pwd/ls`) — không có 14 pipeline thật để gộp.
  Khi dựng CI thật chỉ cần 4 job build (gateway, platform-service, his-core còn
  lis/report dùng chung template) + 1 job smoke.

## Kết quả QC

| # | Kiểm tra | Kết quả |
|---|---|---|
| 1 | Smoke 13/13 — không còn Eureka, 6 prefix cũ vẫn phục vụ từ his-core | ✅ |
| 2 | Login xuyên app (platform →Feign static→ his-core, 448 menu) | ✅ |
| 3 | Replication: streaming, replay_lag ≈ 8ms, sent=replay LSN | ✅ |
| 4 | readOnly → replica: pool `report-replica` khởi động đúng lúc request báo cáo đầu tiên; `tup_returned` replica tăng theo call; 6 connection từ report-service | ✅ |
| 5 | Replica từ chối ghi (`cannot execute INSERT in a read-only transaction`) | ✅ |
| 6 | Print-count REQUIRES_NEW → ghi primary OK (print_sequence +3 khi in thử, 0 lỗi "Failed to increase print count"; đã dọn dữ liệu test) | ✅ |
| 7 | Kafka pipeline: login → log.audit_log +1 | ✅ |
| 8 | ShedLock: khóa `abacStartupSync` thuộc container his-core | ✅ |
| 9 | FeignException = 0 trên cả 4 app | ✅ |
| 10 | Log không có kết nối Eureka/8761 nào (chỉ 1 dòng autoconfig vô hại) | ✅ |
| 11 | Frontend proxy :4200 validate + page 200/200 — FE 0 thay đổi | ✅ |
| 12 | ArchUnit 4 rule ranh giới module | ✅ |

Ghi chú QC: endpoint in trả 500 khi test bằng user `admin` là lỗi CÓ SẴN
(`CategoryReportService.findEmployeeById` dùng `getEmployeeId()!!` — admin không gắn
hồ sơ nhân viên; và dữ liệu exam_number trùng 17 bản ghi gây NonUniqueResult).
Không liên quan P4 — print-count vẫn ghi thành công trước điểm lỗi.

## KPI cuối cùng vs baseline P0

| Chỉ số | P0 (14 service) | P4 (4 deployable) |
|---|---|---|
| Container | 21 | 11 (trong đó 1 là replica mới thêm) |
| JVM backend | 15 (10.7 GiB) | 5 (~4.4 GiB lúc mới boot; his-core nở ~2.4 GiB khi warm → ~5.0 GiB) |
| App đăng ký discovery | 14 + Eureka server | 0 — không còn discovery runtime |
| Điểm chết hạ tầng | Eureka, Zookeeper | đã bỏ cả hai (Kafka KRaft từ P0) |
| Frontend thay đổi | — | **0 dòng** qua cả 4 phase |
| Hop nội bộ payment↔outpatient | HTTP qua Eureka | in-process, chung transaction (api-internal) |
| Báo cáo nặng | cùng DB ghi | replica riêng, lag ms |

## Bài học P4

1. **Bỏ Eureka không cần đổi code**: `SimpleDiscoveryClient` nhận cùng contract
   `lb://` + `@FeignClient(name)`. Chỉ config + env. Rollback = bật lại 1 property.
2. **Routing datasource phải Lazy**: không có `LazyConnectionDataSourceProxy` thì cờ
   readOnly đến sau khi connection đã lấy → replica không bao giờ được dùng.
3. **Điểm ghi trong luồng đọc phải REQUIRES_NEW** (print-count) — nếu không sẽ chết
   im lặng trên replica read-only (ở đây còn bị catch nuốt lỗi → mất số đếm).
4. Kotlin: 3 file dùng `jakarta.transaction.Transactional` — thêm import Spring gây
   "Conflicting import". Đổi hẳn sang Spring annotation (mới có `readOnly`).

## Backlog sau dự án (không thuộc phase nào)

- Port dần 6 Feign-to-self trong his-core sang `api-internal` (mỗi sprint 1 client).
- lis-service: bỏ `HisJDBCTemplate` query thẳng `hms.*` → gọi API his-core; sau đó
  cân nhắc đổi tên lis-connector (đổi tên app = migration `sys_resource.owner_service`).
- Hợp nhất 2 cặp entity đôi cùng bảng về 1 chủ sở hữu.
- Xóa module `eureka-server` + dependency eureka-client khỏi build khi đã tin tưởng.
- Secrets đang hardcode trong repo (JWT, DB, MB Bank, PACS) → chuyển env/vault.
- CI thật: 4 job build + smoke gate.
