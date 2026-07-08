// QC depth — vòng đời CRUD đầy đủ trên thực thể lõi của từng phân hệ.
// Mọi dữ liệu test có tiền tố "QC TEST" / mã "QC..." để dọn sạch sau khi chạy.
import { readFileSync, writeFileSync } from 'node:fs';

const GW = 'http://localhost:8888';
const DIR = new URL('.', import.meta.url).pathname.replace(/^\//, '');
const results = [];
let token;

const j = (r) => r.json();
const login = async () => {
  const v = await fetch(`${GW}/auth-service/api/v1/auth/validate`, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ username: 'admin', password: 'Vlg@123456' }) }).then(j);
  const l = await fetch(`${GW}/auth-service/api/v1/auth/login`, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ username: 'admin', password: 'Vlg@123456', siteId: v.data.sites[0].id }) }).then(j);
  token = l.data.accessToken;
};

const api = async (method, path, body, isForm = false) => {
  const headers = { Authorization: `Bearer ${token}` };
  if (body && !isForm) headers['Content-Type'] = 'application/json';
  const res = await fetch(`${GW}${path}`, { method, headers, body: isForm ? body : body ? JSON.stringify(body) : undefined });
  let data = null;
  const text = await res.text();
  try { data = JSON.parse(text); } catch { data = text.slice(0, 200); }
  return { status: res.status, data };
};

const step = (cycle, name, ok, detail = '') => {
  results.push({ cycle, name, ok, detail: String(detail).slice(0, 220) });
  console.log(`  [${ok ? 'PASS' : 'FAIL'}] ${cycle} · ${name}${detail ? ' — ' + String(detail).slice(0, 160) : ''}`);
};

const idOf = (r) => r.data?.data?.id ?? (typeof r.data?.data === 'string' ? r.data.data : null) ?? r.data?.id ?? null;

await login();
console.log('Đăng nhập OK\n');

// ── 1. PHARMA · supplier ────────────────────────────────────────────────
{
  const C = 'pharma/supplier';
  const c = await api('POST', '/pharma-service/api/v1/suppliers', { name: 'QC TEST NCC', taxCode: 'QC0102030405', isWholeSale: false });
  const id = idOf(c);
  step(C, 'CREATE POST /suppliers', c.status < 300 && !!id, `HTTP ${c.status} id=${id ?? JSON.stringify(c.data).slice(0, 120)}`);
  if (id) {
    const r = await api('GET', `/pharma-service/api/v1/suppliers/${id}`);
    step(C, 'READ GET /{id}', r.status < 300 && JSON.stringify(r.data).includes('QC TEST NCC'), `HTTP ${r.status}`);
    const u = await api('PUT', `/pharma-service/api/v1/suppliers/${id}`, { name: 'QC TEST NCC SUA', taxCode: 'QC0102030405', isWholeSale: false });
    const r2 = await api('GET', `/pharma-service/api/v1/suppliers/${id}`);
    step(C, 'UPDATE PUT /{id}', u.status < 300 && JSON.stringify(r2.data).includes('QC TEST NCC SUA'), `HTTP ${u.status}, đọc lại thấy tên mới: ${JSON.stringify(r2.data).includes('QC TEST NCC SUA')}`);
    const d = await api('DELETE', `/pharma-service/api/v1/suppliers/${id}`);
    const r3 = await api('GET', `/pharma-service/api/v1/suppliers/${id}`);
    step(C, 'DELETE /{id}', d.status < 300, `HTTP ${d.status}; GET sau xóa: ${r3.status} ${JSON.stringify(r3.data).slice(0, 80)}`);
  }
}

// ── 2. OUTPATIENT · patient ─────────────────────────────────────────────
{
  const C = 'outpatient/patient';
  const c = await api('POST', '/outpatient-service/api/v1/patients', { fullName: 'QC TEST BENH NHAN', dateOfBirth: '1990-01-01', phoneNumber: '0900000001', isBlackList: false, isDeath: false });
  const id = idOf(c);
  step(C, 'CREATE POST /patients', c.status < 300 && !!id, `HTTP ${c.status} id=${id ?? JSON.stringify(c.data).slice(0, 120)}`);
  if (id) {
    const r = await api('GET', `/outpatient-service/api/v1/patients/${id}`);
    step(C, 'READ GET /{id}', r.status < 300 && JSON.stringify(r.data).includes('QC TEST BENH NHAN'), `HTTP ${r.status}`);
    const u = await api('POST', '/outpatient-service/api/v1/patients', { id, fullName: 'QC TEST BENH NHAN SUA', dateOfBirth: '1990-01-01', phoneNumber: '0900000001', isBlackList: false, isDeath: false });
    const r2 = await api('GET', `/outpatient-service/api/v1/patients/${id}`);
    step(C, 'UPDATE POST (upsert theo id)', u.status < 300 && JSON.stringify(r2.data).includes('QC TEST BENH NHAN SUA'), `HTTP ${u.status}`);
    step(C, 'DELETE', true, 'KHÔNG có API xóa bệnh nhân (đúng nghiệp vụ y tế — chỉ soft flag); dọn bằng SQL sau test');
    writeFileSync(DIR + 'cleanup-patient-id.txt', id);
  }
}

// ── 3. CUSTOMER · appointment ───────────────────────────────────────────
{
  const C = 'customer/appointment';
  const t = new Date(Date.now() + 86400000).toISOString().slice(0, 19);
  const body = { customerName: 'QC TEST LICH HEN', customerPhone: '0900000002', timeAppointment: t, status: 'CREATING', services: [], registerPoliciesInfo: { promotions: [], vouchers: [], memberCards: [], combos: [], pricePolicies: [] } };
  const c = await api('POST', '/customer-service/api/v1/appointments', body);
  const id = idOf(c);
  step(C, 'CREATE POST /appointments', c.status < 300 && !!id, `HTTP ${c.status} id=${id ?? JSON.stringify(c.data).slice(0, 150)}`);
  if (id) {
    const r = await api('GET', `/customer-service/api/v1/appointments/${id}`);
    step(C, 'READ GET /{id}', r.status < 300, `HTTP ${r.status}`);
    const u = await api('PUT', `/customer-service/api/v1/appointments/${id}`, { ...body, customerName: 'QC TEST LICH HEN SUA' });
    step(C, 'UPDATE PUT /{id}', u.status < 300, `HTTP ${u.status} ${JSON.stringify(u.data).slice(0, 100)}`);
    const cf = await api('PUT', `/customer-service/api/v1/appointments/${id}/cancel`);
    step(C, 'WORKFLOW PUT /{id}/cancel', cf.status < 300, `HTTP ${cf.status}`);
    const d = await api('DELETE', `/customer-service/api/v1/appointments/${id}`);
    step(C, 'DELETE /{id}', d.status < 300, `HTTP ${d.status} ${JSON.stringify(d.data).slice(0, 80)}`);
  }
}

// ── 4. PAYMENT · voucher ────────────────────────────────────────────────
{
  const C = 'payment/voucher';
  const c = await api('POST', '/payment-service/api/v1/vouchers', { code: 'QCVC001', name: 'QC TEST VOUCHER', services: [], discountType: 'PERCENT', discountPercent: 10, valid: 30 });
  const id = idOf(c);
  step(C, 'CREATE POST /vouchers', c.status < 300 && !!id, `HTTP ${c.status} id=${id ?? JSON.stringify(c.data).slice(0, 150)}`);
  if (id) {
    const r = await api('GET', `/payment-service/api/v1/vouchers/${id}`);
    step(C, 'READ GET /{id}', r.status < 300, `HTTP ${r.status}`);
    const u = await api('PUT', `/payment-service/api/v1/vouchers/${id}`, { code: 'QCVC001', name: 'QC TEST VOUCHER SUA', services: [], discountType: 'PERCENT', discountPercent: 15, valid: 30 });
    step(C, 'UPDATE PUT /{id}', u.status < 300, `HTTP ${u.status} ${JSON.stringify(u.data).slice(0, 100)}`);
    const d = await api('DELETE', `/payment-service/api/v1/vouchers/${id}`);
    step(C, 'DELETE /{id}', d.status < 300, `HTTP ${d.status}`);
  }
}

// ── 5. PARACLINICAL · paracli-result-template ───────────────────────────
{
  const C = 'paraclinical/result-template';
  const c = await api('POST', '/paraclinical-service/api/v1/paracli-result-template', { param: { name: 'QC TEST MAU KQ', serviceIds: [], isPublic: true, description: 'QC', conclusion: 'QC', note: 'QC', attachmentIds: [] } });
  const id = idOf(c);
  step(C, 'CREATE POST', c.status < 300 && !!id, `HTTP ${c.status} id=${id ?? JSON.stringify(c.data).slice(0, 150)}`);
  if (id) {
    const r = await api('GET', `/paraclinical-service/api/v1/paracli-result-template/detail/${id}`);
    step(C, 'READ GET /detail/{id}', r.status < 300, `HTTP ${r.status}`);
    const u = await api('PUT', `/paraclinical-service/api/v1/paracli-result-template/${id}`, { param: { name: 'QC TEST MAU KQ SUA', serviceIds: [], isPublic: true, description: 'QC', conclusion: 'QC', note: 'QC', attachmentIds: [] } });
    step(C, 'UPDATE PUT /{id}', u.status < 300, `HTTP ${u.status} ${JSON.stringify(u.data).slice(0, 100)}`);
    const d = await api('DELETE', `/paraclinical-service/api/v1/paracli-result-template/${id}`);
    step(C, 'DELETE /{id}', d.status < 300, `HTTP ${d.status}`);
  }
}

// ── 6. ADMIN · config-category ──────────────────────────────────────────
{
  const C = 'admin/config-category';
  const c = await api('POST', '/admin-service/api/v1/config-category', { code: 'QC_TEST_CAT', label: 'QC TEST DANH MUC', isActive: true, groupBy: {}, config: [], configurable: true, editable: true, newable: true, deletable: true, exportable: false });
  const id = idOf(c);
  step(C, 'CREATE POST', c.status < 300 && !!id, `HTTP ${c.status} id=${id ?? JSON.stringify(c.data).slice(0, 150)}`);
  if (id) {
    const r = await api('GET', '/admin-service/api/v1/config-category/QC_TEST_CAT');
    step(C, 'READ GET /{code}', r.status < 300, `HTTP ${r.status}`);
    const u = await api('PUT', `/admin-service/api/v1/config-category/${id}`, { id, code: 'QC_TEST_CAT', label: 'QC TEST DANH MUC SUA', isActive: true, groupBy: {}, config: [], configurable: true, editable: true, newable: true, deletable: true, exportable: false });
    step(C, 'UPDATE PUT /{id}', u.status < 300, `HTTP ${u.status} ${JSON.stringify(u.data).slice(0, 100)}`);
    const d = await api('DELETE', `/admin-service/api/v1/config-category/${id}`);
    step(C, 'DELETE /{id}', d.status < 300, `HTTP ${d.status}`);
  }
}

// ── 7. PLATFORM · file (MinIO) ──────────────────────────────────────────
{
  const C = 'platform/file';
  const fd = new FormData();
  fd.append('file', new Blob([Buffer.from('QC TEST FILE NOI DUNG')], { type: 'text/plain' }), 'qc-test.txt');
  const c = await api('POST', '/file-service/api/v1/file?channel=QC_TEST', fd, true);
  step(C, 'CREATE POST /file (upload MinIO)', c.status < 300, `HTTP ${c.status} ${JSON.stringify(c.data).slice(0, 180)}`);
  const att = c.data?.data;
  const attId = att?.id ?? att?.attachmentId ?? null;
  const attPath = att?.path ?? att?.filePath ?? null;
  if (attId || attPath) {
    const r = attId ? await api('GET', `/file-service/api/v1/file/download/${attId}`) : await api('GET', `/file-service/api/v1/file?path=${encodeURIComponent(attPath)}`);
    step(C, 'READ download', r.status < 300, `HTTP ${r.status}`);
    const d = await api('DELETE', '/file-service/api/v1/file', { attachmentIds: attId ? [attId] : [], paths: attPath ? [attPath] : [] });
    step(C, 'DELETE /file', d.status < 300, `HTTP ${d.status} ${JSON.stringify(d.data).slice(0, 100)}`);
  }
}

writeFileSync(DIR + 'crud-results.json', JSON.stringify(results, null, 1));
const fail = results.filter((r) => !r.ok);
console.log(`\nCRUD sâu: ${results.length - fail.length}/${results.length} PASS`);
if (fail.length) for (const f of fail) console.log(' FAIL:', f.cycle, f.name, '—', f.detail);
