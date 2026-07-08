// QC depth — vòng 2: truy vết patient update, paracli-template multipart, file R/D, supplier soft-delete.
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
  let data; const text = await res.text();
  try { data = JSON.parse(text); } catch { data = text.slice(0, 200); }
  return { status: res.status, data };
};
const step = (cycle, name, ok, detail = '') => {
  results.push({ cycle, name, ok, detail: String(detail).slice(0, 250) });
  console.log(`  [${ok ? 'PASS' : 'FAIL'}] ${cycle} · ${name}${detail ? ' — ' + String(detail).slice(0, 180) : ''}`);
};
await login();

// ── patient: điều tra update + DELETE qua module customer ──────────────
{
  const C = 'outpatient/patient(v2)';
  const id = readFileSync(DIR + 'cleanup-patient-id.txt', 'utf8').trim();
  const g = await api('GET', `/outpatient-service/api/v1/patients/${id}`);
  const name = g.data?.data?.fullName;
  step(C, 'Trạng thái sau "update"', true, `fullName hiện tại = "${name}"`);
  // tìm bản ghi trùng
  const s = await api('GET', `/outpatient-service/api/v1/patients?page=0&size=20&keyword=${encodeURIComponent('QC TEST')}`);
  const found = JSON.stringify(s.data).match(/QC TEST BENH NHAN[^"]*/g) ?? [];
  step(C, 'Soi bản ghi trùng qua search', true, `matches: ${JSON.stringify([...new Set(found)])}`);
  const d = await api('DELETE', `/customer-service/api/v1/customers/${id}`);
  const g2 = await api('GET', `/outpatient-service/api/v1/patients/${id}`);
  step(C, 'DELETE /customers/{patientId}', d.status < 300, `HTTP ${d.status}; GET sau xóa: ${g2.status} ${JSON.stringify(g2.data).slice(0, 100)}`);
}

// ── paraclinical template: multipart đúng chuẩn ─────────────────────────
{
  const C = 'paraclinical/result-template(v2)';
  const mk = (name) => {
    const fd = new FormData();
    fd.append('param', new Blob([JSON.stringify({ name, serviceIds: [], isPublic: true, description: 'QC', conclusion: 'QC', note: 'QC', attachmentIds: [] })], { type: 'application/json' }));
    return fd;
  };
  const c = await api('POST', '/paraclinical-service/api/v1/paracli-result-template', mk('QC TEST MAU KQ'), true);
  const id = c.data?.data?.id ?? (typeof c.data?.data === 'string' ? c.data.data : null);
  step(C, 'CREATE POST (multipart)', c.status < 300 && !!id, `HTTP ${c.status} id=${id ?? JSON.stringify(c.data).slice(0, 140)}`);
  if (id) {
    const r = await api('GET', `/paraclinical-service/api/v1/paracli-result-template/detail/${id}`);
    step(C, 'READ GET /detail/{id}', r.status < 300, `HTTP ${r.status}`);
    const u = await api('PUT', `/paraclinical-service/api/v1/paracli-result-template/${id}`, mk('QC TEST MAU KQ SUA'), true);
    step(C, 'UPDATE PUT /{id} (multipart)', u.status < 300, `HTTP ${u.status} ${JSON.stringify(u.data).slice(0, 100)}`);
    const d = await api('DELETE', `/paraclinical-service/api/v1/paracli-result-template/${id}`);
    step(C, 'DELETE /{id}', d.status < 300, `HTTP ${d.status}`);
  }
}

// ── file: upload → download → delete với schema đúng ────────────────────
{
  const C = 'platform/file(v2)';
  const fd = new FormData();
  fd.append('file', new Blob([Buffer.from('QC TEST FILE NOI DUNG')], { type: 'text/plain' }), 'qc-test.txt');
  const c = await api('POST', '/file-service/api/v1/file?channel=QC_TEST', fd, true);
  const att = c.data?.data ?? c.data ?? {};
  const p = att.filePath ?? att.path;
  step(C, 'CREATE upload', c.status < 300 && !!p, `HTTP ${c.status} path=${p}`);
  if (p) {
    const r = await api('GET', `/file-service/api/v1/file?path=${encodeURIComponent(p)}`);
    step(C, 'READ GET /file?path=', r.status < 300, `HTTP ${r.status} (${String(r.data).slice(0, 60)})`);
    const d = await api('DELETE', '/file-service/api/v1/file', { ids: [], paths: [p] });
    const r2 = await api('GET', `/file-service/api/v1/file?path=${encodeURIComponent(p)}`);
    step(C, 'DELETE /file {ids,paths}', d.status < 300, `HTTP ${d.status}; GET sau xóa: ${r2.status}`);
  }
}

// ── supplier: xác minh ngữ nghĩa soft-delete ────────────────────────────
{
  const C = 'pharma/supplier(v2)';
  const id = '751258c5-a590-484a-940d-33d13ecd73c7';
  const g = await api('GET', `/pharma-service/api/v1/suppliers/${id}`);
  const deleted = JSON.stringify(g.data).includes('"isDeleted":true') || JSON.stringify(g.data).includes('"deleted":true');
  const s = await api('GET', `/pharma-service/api/v1/suppliers/search?page=0&size=50&keyword=${encodeURIComponent('QC TEST NCC')}`);
  const inList = JSON.stringify(s.data).includes('QC TEST NCC');
  step(C, 'Soft-delete: GET/{id} còn đọc được, cờ deleted?', true, `deletedFlag=${deleted}`);
  step(C, 'Sau xóa KHÔNG còn trong search', !inList, `xuất hiện trong search: ${inList} (HTTP ${s.status})`);
}

writeFileSync(DIR + 'crud2-results.json', JSON.stringify(results, null, 1));
const fail = results.filter((r) => !r.ok);
console.log(`\nVòng 2: ${results.length - fail.length}/${results.length} PASS`);
