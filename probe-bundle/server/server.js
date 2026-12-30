const express = require('express');
const fs = require('fs');
const path = require('path');
const PORT = process.env.PORT || 8080;
const TOKEN = process.env.TOKEN || 'change-me';
const DATA = process.env.DATA || path.join('/tmp', 'events.jsonl');
const app = express();
app.use(express.json({ limit: '20mb' }));
app.use(express.static(path.join(__dirname, 'public')));
const auth = (q, s, n) => {
  const t = (q.headers.authorization || '').replace('Bearer ', '') || q.query.token;
  if (t !== TOKEN) return s.status(401).json({ error: 'bad token' });
  n();
};
app.post('/ingest', auth, (q, s) => {
  const ev = q.body.events || [];
  fs.appendFileSync(DATA, ev.map(e => JSON.stringify(e)).join('\n') + '\n');
  s.json({ ok: true, n: ev.length });
});
app.get('/api/events', auth, (q, s) => {
  if (!fs.existsSync(DATA)) return s.json([]);
  const lim = Math.min(parseInt(q.query.limit) || 300, 1000);
  let out = fs.readFileSync(DATA, 'utf8').trim().split('\n').filter(Boolean).slice(-lim)
    .map(l => { try { return JSON.parse(l); } catch { return null; } }).filter(Boolean);
  if (q.query.device) out = out.filter(e => e.device === q.query.device);
  if (q.query.type) out = out.filter(e => e.type === q.query.type);
  s.json(out.reverse());
});
app.get('/api/devices', auth, (q, s) => {
  if (!fs.existsSync(DATA)) return s.json([]);
  const set = new Set();
  fs.readFileSync(DATA, 'utf8').split('\n').filter(Boolean).forEach(l => { try { set.add(JSON.parse(l).device); } catch {} });
  s.json([...set].filter(Boolean));
});
app.get('/health', (q, s) => s.json({ ok: true }));
app.listen(PORT, () => console.log('up on ' + PORT));
