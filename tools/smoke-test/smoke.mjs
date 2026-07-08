#!/usr/bin/env node
/**
 * VLG SmartHIS — Smoke test E2E (Phase 0 của kế hoạch hợp nhất kiến trúc)
 *
 * Chạy:   node tools/smoke-test/smoke.mjs
 * Yêu cầu: Node >= 18 (dùng fetch built-in), không cần cài dependency.
 *
 * Cấu hình qua biến môi trường (mặc định trỏ môi trường local docker):
 *   HIS_GATEWAY  http://localhost:8888
 *   HIS_USER     admin
 *   HIS_PASS     (bắt buộc set nếu khác mặc định local)
 *   HIS_WRITE=1  bật thêm các bước E2E có ghi dữ liệu (tạo BN test...) — chỉ chạy trên staging
 *
 * Exit code: 0 = tất cả PASS, 1 = có FAIL (dùng được trong CI).
 */

const GATEWAY = process.env.HIS_GATEWAY ?? 'http://localhost:8888';
const USER = process.env.HIS_USER ?? 'admin';
const PASS = process.env.HIS_PASS ?? 'Vlg@123456';
const WRITE_MODE = process.env.HIS_WRITE === '1';

const results = [];
let token = null;
let siteId = null;

function record(name, ok, ms, detail = '') {
  results.push({ name, ok, ms, detail });
  const status = ok ? 'PASS' : 'FAIL';
  const pad = String(Math.round(ms)).padStart(5);
  console.log(`  [${status}] ${pad}ms  ${name}${detail ? '  — ' + detail : ''}`);
}

async function step(name, fn) {
  const t0 = performance.now();
  try {
    const detail = await fn();
    record(name, true, performance.now() - t0, detail ?? '');
  } catch (e) {
    record(name, false, performance.now() - t0, e.message);
  }
}

async function api(method, path, body, expectStatus = 200) {
  const res = await fetch(`${GATEWAY}${path}`, {
    method,
    headers: {
      'Content-Type': 'application/json',
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
    },
    body: body ? JSON.stringify(body) : undefined,
  });
  if (res.status !== expectStatus) {
    const text = (await res.text()).slice(0, 160);
    throw new Error(`HTTP ${res.status} (mong đợi ${expectStatus}): ${text}`);
  }
  const ct = res.headers.get('content-type') ?? '';
  return ct.includes('json') ? res.json() : res.text();
}

// ---------------------------------------------------------------- steps ---

async function main() {
  console.log(`\nVLG SmartHIS smoke test — gateway=${GATEWAY} user=${USER} write=${WRITE_MODE}\n`);

  // ── Chặng 0: hạ tầng ────────────────────────────────────────────────────
  // P4: đã bỏ Eureka — chỉ cần gateway sống; định tuyến tĩnh tới từng deployable
  // được kiểm ở chặng "Định tuyến tĩnh" phía dưới.
  console.log('· Hạ tầng & định tuyến');
  await step('Gateway: tiếp nhận request', async () => {
    const res = await fetch(GATEWAY);
    return `HTTP ${res.status}`;
  });

  // ── Chặng 1: xác thực (auth-service + Redis + DB system) ───────────────
  console.log('· Xác thực');
  await step('POST /auth/validate — lấy danh sách cơ sở', async () => {
    const r = await api('POST', '/auth-service/api/v1/auth/validate', { username: USER, password: PASS });
    const sites = r.data?.sites ?? [];
    if (!sites.length) throw new Error('không có site nào');
    siteId = sites[0].id;
    return `${sites.length} cơ sở`;
  });
  await step('POST /auth/login — nhận JWT theo site', async () => {
    const r = await api('POST', '/auth-service/api/v1/auth/login', { username: USER, password: PASS, siteId });
    token = r.data?.accessToken;
    if (!token) throw new Error('không có accessToken');
    const menus = r.data?.menus?.length ?? 0;
    return `token ok, ${menus} menu`;
  });

  // ── Chặng 2..8: mỗi phân hệ một endpoint chạm DB thật ──────────────────
  console.log('· Nghiệp vụ — đọc dữ liệu thật qua gateway');
  const reads = [
    ['admin: danh mục vai trò',            '/admin-service/api/v1/roles'],
    ['outpatient: tra cứu bệnh nhân',       '/outpatient-service/api/v1/patients?page=0&size=1'],
    ['payment: danh sách phiếu thu',        '/payment-service/api/v1/fee?page=0&size=1'],
    ['pharma: phiếu thu thuốc',             '/pharma-service/api/v1/fee-pharma?page=0&size=1'],
    ['customer: lịch hẹn',                  '/customer-service/api/v1/appointments?page=0&size=1'],
    ['paraclinical: mẫu kết quả CLS',       '/paraclinical-service/api/v1/paracli-result-template/search?page=0&size=1'],
  ];
  for (const [name, path] of reads) {
    await step(name, async () => {
      await api('GET', path);
    });
  }

  // ── Định tuyến tĩnh (P4, không còn Eureka): 4 deployable qua api-docs ──
  console.log('· Định tuyến tĩnh — 4 deployable sống & route đúng');
  const topology = [
    ['platform-service (route /file-service)', '/file-service/v1/api-docs'],
    ['his-core (route /admin-service)',        '/admin-service/v1/api-docs'],
    ['lis-service',                            '/lis-service/v1/api-docs'],
    ['report-service',                         '/report-service/v1/api-docs'],
  ];
  for (const [name, path] of topology) {
    await step(`${name}: OpenAPI docs`, async () => {
      await api('GET', path);
    });
  }
  // Ghi chú: log-service /v1/api-docs đang trả 500 (bug springdoc có sẵn, không do hợp nhất).

  // ── E2E ghi dữ liệu (chỉ chạy khi HIS_WRITE=1, dùng trên staging) ──────
  if (WRITE_MODE) {
    console.log('· E2E ghi dữ liệu (WRITE mode)');
    // TODO(P0→P1): bổ sung payload thật cho các bước sau, phối hợp team nghiệp vụ:
    //   1. POST /outpatient-service/api/v1/patients          — tạo BN test (mã SMOKE_xxx)
    //   2. POST /outpatient-service/api/v1/registers          — tạo phiếu đăng ký + 1 dịch vụ khám
    //   3. POST /payment-service/api/v1/fee                   — thu phí → kỳ vọng RS sang PENDING_EXECUTION
    //   4. GET  /outpatient-service/api/v1/exam/by-register-code — kiểm tra exam đã sinh sau thanh toán
    //   5. Dọn dữ liệu test (đánh dấu is_deleted)
    record('E2E write-flow (đăng ký → thu phí → sinh exam)', false, 0, 'CHƯA CÀI ĐẶT — cần payload nghiệp vụ');
  }

  // ── Tổng kết ────────────────────────────────────────────────────────────
  const fail = results.filter((r) => !r.ok);
  const totalMs = results.reduce((s, r) => s + r.ms, 0);
  console.log(`\nKết quả: ${results.length - fail.length}/${results.length} PASS · tổng ${Math.round(totalMs)}ms`);
  if (fail.length) {
    console.log('Các bước FAIL:');
    for (const f of fail) console.log(`  - ${f.name}: ${f.detail}`);
    process.exit(1);
  }
}

main().catch((e) => {
  console.error('Smoke test lỗi không mong đợi:', e);
  process.exit(1);
});
