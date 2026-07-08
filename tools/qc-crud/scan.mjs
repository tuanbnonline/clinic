// QC breadth scan — gọi toàn bộ endpoint GET của 4 app qua gateway, phân loại kết quả.
// Phase A: GET không có path param (list/search) — độ phủ chữ R của CRUD.
// Phase B: GET có path param, thay bằng UUID/giá trị không tồn tại — soi cách xử lý not-found.
// Chạy: node tools/qc-crud/scan.mjs (spec OpenAPI tải trực tiếp từ gateway).
import { writeFileSync } from 'node:fs';

const GW = 'http://localhost:8888';
const DIR = new URL('.', import.meta.url).pathname.replace(/^\//, '');
const APPS = [
  { name: 'his-core', prefix: '/admin-service' },
  { name: 'platform', prefix: '/file-service' },
  { name: 'lis',      prefix: '/lis-service' },
  { name: 'report',   prefix: '/report-service' },
];

// --- auth ---
const login = async () => {
  const j = (r) => r.json();
  const v = await fetch(`${GW}/auth-service/api/v1/auth/validate`, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ username: 'admin', password: 'Vlg@123456' }) }).then(j);
  const l = await fetch(`${GW}/auth-service/api/v1/auth/login`, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ username: 'admin', password: 'Vlg@123456', siteId: v.data.sites[0].id }) }).then(j);
  return l.data.accessToken;
};

const sampleFor = (schema = {}, name = '') => {
  if (schema.enum?.length) return schema.enum[0];
  const t = schema.type, f = schema.format;
  if (f === 'uuid') return '00000000-0000-0000-0000-000000000000';
  if (f === 'date') return '2026-05-01';
  if (f === 'date-time') return '2026-05-01T00:00:00';
  if (t === 'integer' || t === 'number') return name.toLowerCase().includes('size') ? 1 : 0;
  if (t === 'boolean') return 'false';
  if (t === 'array') return sampleFor(schema.items ?? {}, name);
  return 'QC';
};

const buildQuery = (params = []) => {
  const q = new URLSearchParams();
  let pageable = false;
  for (const p of params) {
    if (p.in !== 'query') continue;
    if (p.name === 'pageable' || p.schema?.$ref?.includes('Pageable')) { pageable = true; continue; }
    if (p.required) q.set(p.name, sampleFor(p.schema, p.name));
    if (['page', 'size'].includes(p.name)) q.set(p.name, p.name === 'size' ? '1' : '0');
  }
  if (pageable) { q.set('page', '0'); q.set('size', '1'); }
  return q.toString();
};

const fillPath = (path, params = []) =>
  path.replace(/\{([^}]+)\}/g, (_, name) => {
    const p = params.find((x) => x.in === 'path' && x.name === name) ?? {};
    return encodeURIComponent(String(sampleFor(p.schema ?? {}, name)));
  });

const token = await login();
const results = [];
let done = 0;

const runOne = async (app, path, op) => {
  const params = op.parameters ?? [];
  const hasPathParam = path.includes('{');
  const url = `${GW}${app.prefix}${fillPath(path, params)}${buildQuery(params) ? '?' + buildQuery(params) : ''}`;
  const ctrl = new AbortController();
  const t = setTimeout(() => ctrl.abort(), 45000);
  const t0 = performance.now();
  let status = 'ERR', note = '';
  try {
    const res = await fetch(url, { headers: { Authorization: `Bearer ${token}` }, signal: ctrl.signal });
    status = res.status;
    if (status >= 500) note = (await res.text()).slice(0, 180).replace(/\s+/g, ' ');
    else await res.arrayBuffer(); // drain
  } catch (e) {
    note = e.name === 'AbortError' ? 'TIMEOUT 45s' : e.message;
  } finally { clearTimeout(t); }
  results.push({ app: app.name, phase: hasPathParam ? 'B' : 'A', method: 'GET', path, status, ms: Math.round(performance.now() - t0), note });
  if (++done % 50 === 0) console.log(`...${done} done`);
};

for (const app of APPS) {
  const spec = await fetch(`${GW}${app.prefix}/v1/api-docs`).then((r) => r.json());
  const jobs = [];
  for (const [path, methods] of Object.entries(spec.paths ?? {})) {
    if (methods.get) jobs.push([app, path, methods.get]);
  }
  console.log(`== ${app.name}: ${jobs.length} GET ops ==`);
  for (let i = 0; i < jobs.length; i += 6) {
    await Promise.all(jobs.slice(i, i + 6).map((j) => runOne(...j)));
  }
}

writeFileSync(DIR + 'scan-results.json', JSON.stringify(results, null, 1));
const buckets = {};
for (const r of results) {
  const cls = r.status === 'ERR' ? 'ERR' : r.status < 300 ? '2xx' : r.status < 500 ? String(r.status) : '5xx';
  const key = `${r.app}|${r.phase}|${cls}`;
  buckets[key] = (buckets[key] ?? 0) + 1;
}
console.log('\n== Summary (app|phase|class: count) ==');
for (const k of Object.keys(buckets).sort()) console.log(k.padEnd(24), buckets[k]);
console.log('\n== 5xx endpoints ==');
for (const r of results.filter((x) => typeof x.status === 'number' && x.status >= 500)) {
  console.log(`[${r.app}/${r.phase}] GET ${r.path} -> ${r.status} :: ${r.note.slice(0, 120)}`);
}
console.log('\n== Timeouts/errors ==');
for (const r of results.filter((x) => x.status === 'ERR')) console.log(`[${r.app}] GET ${r.path} :: ${r.note}`);
