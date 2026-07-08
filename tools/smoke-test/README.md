# Smoke test E2E — VLG SmartHIS

Trọng tài nghiệm thu cho kế hoạch hợp nhất kiến trúc (P0→P4): sau **mỗi lần gộp service,
mọi bước phải PASS** trước khi release.

## Chạy

```bash
node tools/smoke-test/smoke.mjs                 # local (mặc định localhost:8888)

# Staging:
HIS_GATEWAY=https://staging-gw.example.vn \
HIS_EUREKA=http://staging-eureka:8761 \
HIS_USER=admin HIS_PASS=*** \
node tools/smoke-test/smoke.mjs
```

Yêu cầu Node ≥ 18, không cần cài dependency. Exit code ≠ 0 khi có bước FAIL → dùng trực tiếp
làm stage trong `.gitlab-ci.yml`.

## Phạm vi hiện tại (12 bước)

1. **Hạ tầng**: đủ 14 service đăng ký Eureka *(sau P1 sửa danh sách còn 11, sau P4 bỏ bước này)*
2. **Xác thực**: validate (danh sách cơ sở) → login theo site (JWT + menu)
3. **6 phân hệ lõi**: mỗi service một endpoint đọc DB thật qua gateway
   (admin/roles, outpatient/patients, payment/fee, pharma/fee-pharma,
   customer/appointments, paraclinical/paracli-result-template)
4. **3 service phụ trợ**: lis, report, file — kiểm tra sống + route đúng qua OpenAPI docs

Ghi chú hiện trạng: `log-service /v1/api-docs` trả 500 (bug springdoc có sẵn — sửa khi gộp
vào platform-service ở P1); `schedule-service` và `abac-service` không có REST public nên chỉ
kiểm qua Eureka.

## Mở rộng (TODO P0→P1, cần payload nghiệp vụ)

Chế độ ghi dữ liệu `HIS_WRITE=1` — kịch bản khép kín chặng 2→4 của hành trình bệnh nhân:
tạo BN test → tạo phiếu đăng ký + dịch vụ → thu phí → xác nhận dịch vụ sang
`PENDING_EXECUTION` và `exam` được sinh tự động. Khung đã có sẵn trong `smoke.mjs`
(tìm `TODO(P0→P1)`), cần team nghiệp vụ cung cấp payload chuẩn cho 3 endpoint POST.

## Khi hợp nhất service (P1–P3)

**Không sửa** các URL trong file này khi gộp service — đó chính là phép thử:
gateway phải giữ nguyên prefix cũ (`/auth-service/**`, `/payment-service/**`…)
trỏ về app mới, và smoke test phải PASS mà không đổi một dòng.
