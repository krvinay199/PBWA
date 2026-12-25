#!/usr/bin/env python3
"""
PBWA Debug Mock Server (Zero-dependency Python 3 HTTP REST API + Live Web Dashboard)

Usage:
    python3 mock-server/server.py
    python3 mock-server/server.py --port 8080 --delay-ms 120

Endpoints:
    GET  /                          Live web inspector dashboard (auto-refresh)
    GET  /api/health                Health, seed status, counts, uptime
    GET  /api/logs                  Recent HTTP request log
    GET  /api/snapshot              Full PbwaSnapshot JSON (204 if not yet seeded)
    POST /api/seed                  Seed initial PbwaSnapshot JSON from app
    POST /api/reset                 Reset DB back to initial snapshot (204 if no seed)
    POST /api/events                Publish a new event
    POST /api/events/{id}/rsvp      Toggle RSVP count for an event
    PUT  /api/events/{id}/schedules Save day-wise schedules for an event
    POST /api/notices               Publish a new notice
    POST /api/notices/{id}/read     Mark a notice as read
    POST /api/forms                 Create a new dynamic form
    POST /api/forms/{id}/submissions Submit a response to a dynamic form
    POST /api/members               Add a member record
    POST /api/members/{id}/payments Record a payment & auto-update member status
    POST /api/reminders/{id}/toggle Toggle an automated reminder rule
    PUT  /api/reminders/{id}/template Update reminder message template
    POST /api/reminders/logs        Prepend reminder delivery logs
    PUT  /api/home/banner           Update hero banner text
    PUT  /api/home/banners          Replace home banner carousel slides
    PUT  /api/home/social           Update social media links
    POST /api/inquiries             Submit a Contact Us inquiry
"""

import argparse
import collections
import datetime
import json
import os
import random
import threading
import time
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from urllib.parse import parse_qs, unquote, urlparse

BASE_DIR = Path(__file__).resolve().parent
DATA_DIR = BASE_DIR / "data"
DB_PATH = DATA_DIR / "db.json"
SEED_BACKUP_PATH = DATA_DIR / "seed_backup.json"

STATE_LOCK = threading.Lock()
REQUEST_LOGS = collections.deque(maxlen=80)
STARTED_AT = time.time()
SIMULATED_DELAY_MS = 0

DB = None


def now_iso() -> str:
    return datetime.datetime.now().strftime("%Y-%m-%d %H:%M:%S")


def today_display() -> str:
    return datetime.datetime.now().strftime("%d %b %Y")


def save_json_atomic(path: Path, payload: dict) -> None:
    DATA_DIR.mkdir(parents=True, exist_ok=True)
    tmp = path.with_suffix(".tmp")
    tmp.write_text(json.dumps(payload, ensure_ascii=False, indent=2), encoding="utf-8")
    tmp.replace(path)


def load_db() -> None:
    global DB
    if DB_PATH.exists():
        try:
            DB = json.loads(DB_PATH.read_text(encoding="utf-8"))
            print(f"[PBWA Mock] Loaded existing DB from {DB_PATH}")
            return
        except Exception as exc:
            print(f"[PBWA Mock] Failed reading {DB_PATH}: {exc}")
    DB = None


def compute_counts(snap: dict | None) -> dict:
    if not snap:
        return {
            "members": 0,
            "activeMembers": 0,
            "expiringMembers": 0,
            "inactiveMembers": 0,
            "collectedInr": 0,
            "pendingInr": 0,
            "events": 0,
            "notices": 0,
            "forms": 0,
            "submissions": 0,
            "inquiries": 0,
            "souvenirs": 0,
            "reminderLogs": 0,
        }
    members = snap.get("members", [])
    forms = snap.get("forms", [])
    collected = sum(
        p.get("amountInr", 0)
        for m in members
        for p in m.get("payments", [])
    )
    pending = sum(m.get("amountDueInr", 0) for m in members)
    return {
        "members": len(members),
        "activeMembers": sum(1 for m in members if m.get("status") == "ACTIVE"),
        "expiringMembers": sum(1 for m in members if m.get("status") == "EXPIRING_SOON"),
        "inactiveMembers": sum(1 for m in members if m.get("status") == "INACTIVE"),
        "collectedInr": collected,
        "pendingInr": pending,
        "events": len(snap.get("events", [])),
        "notices": len(snap.get("notices", [])),
        "forms": len(forms),
        "submissions": sum(len(f.get("submissions", [])) for f in forms),
        "inquiries": len(snap.get("inquiries", [])),
        "souvenirs": len(snap.get("souvenirs", [])),
        "reminderLogs": len(snap.get("reminderLogs", [])),
    }


DASHBOARD_HTML = """<!doctype html>
<html lang="en">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>PBWA Debug Mock Server</title>
<style>
  :root {
    --maroon: #4A1420;
    --velvet: #2F0B13;
    --crimson: #7A2433;
    --gold: #B8893D;
    --soft-gold: #E4C78D;
    --ivory: #FBF7F7;
    --card: #FFFFFF;
    --border: #E8DADA;
    --ink: #2A161A;
    --muted: #6F5158;
    --green: #1E7D4F;
    --amber: #C47A0A;
    --red: #B22832;
  }
  * { box-sizing: border-box; }
  body {
    margin: 0;
    font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
    background: var(--ivory);
    color: var(--ink);
  }
  header {
    background: linear-gradient(180deg, var(--velvet), var(--maroon));
    color: #fff;
    padding: 20px 24px;
    border-bottom: 4px solid var(--gold);
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    justify-content: space-between;
    gap: 12px;
  }
  header h1 { margin: 0; font-size: 20px; letter-spacing: 0.3px; }
  header p { margin: 4px 0 0; color: var(--soft-gold); font-size: 13px; }
  .pill {
    display: inline-flex; align-items: center; gap: 6px;
    background: rgba(255,255,255,0.12);
    border: 1px solid rgba(228,199,141,0.4);
    color: #fff; padding: 5px 12px; border-radius: 999px; font-size: 12px;
  }
  .dot { width: 8px; height: 8px; border-radius: 50%; background: #4ade80; }
  .dot.wait { background: #fbbf24; }
  .actions { display: flex; gap: 8px; flex-wrap: wrap; }
  button, a.btn {
    border: none; cursor: pointer; text-decoration: none;
    padding: 8px 14px; border-radius: 999px; font-weight: 600; font-size: 12px;
    background: var(--gold); color: var(--velvet);
  }
  button.secondary, a.btn.secondary {
    background: rgba(255,255,255,0.15); color: #fff;
    border: 1px solid rgba(255,255,255,0.28);
  }
  button.danger { background: var(--red); color: #fff; }
  main { max-width: 1180px; margin: 0 auto; padding: 20px 24px 48px; }
  .grid {
    display: grid; gap: 12px;
    grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
    margin-bottom: 20px;
  }
  .stat {
    background: var(--card); border: 1px solid var(--border);
    border-radius: 16px; padding: 14px 16px;
  }
  .stat .label { font-size: 11px; text-transform: uppercase; color: var(--gold); font-weight: 700; letter-spacing: 0.6px; }
  .stat .val { font-size: 24px; font-weight: 700; margin-top: 4px; color: var(--maroon); }
  .stat .sub { font-size: 11px; color: var(--muted); margin-top: 2px; }
  .tabs { display: flex; gap: 8px; flex-wrap: wrap; margin-bottom: 14px; }
  .tab {
    background: #fff; border: 1px solid var(--border); color: var(--maroon);
    padding: 7px 14px; border-radius: 999px; font-size: 13px; cursor: pointer; font-weight: 600;
  }
  .tab.active { background: var(--maroon); color: #fff; border-color: var(--maroon); }
  .panel {
    background: var(--card); border: 1px solid var(--border);
    border-radius: 18px; padding: 16px; overflow-x: auto;
  }
  table { width: 100%; border-collapse: collapse; font-size: 13px; }
  th, td { padding: 9px 10px; border-bottom: 1px solid var(--border); text-align: left; vertical-align: top; }
  th { font-size: 11px; text-transform: uppercase; color: var(--muted); letter-spacing: 0.5px; }
  tr:last-child td { border-bottom: none; }
  .badge {
    display: inline-block; padding: 2px 8px; border-radius: 999px; font-size: 11px; font-weight: 700;
  }
  .b-green { background: #E6F6EE; color: var(--green); }
  .b-amber { background: #FEF3DC; color: var(--amber); }
  .b-red { background: #FCE8EA; color: var(--red); }
  .b-maroon { background: #F5E8EC; color: var(--maroon); }
  .mono { font-family: ui-monospace, SFMono-Regular, Menlo, monospace; font-size: 12px; }
  .muted { color: var(--muted); font-size: 13px; }
  .empty { padding: 28px; text-align: center; color: var(--muted); }
  footer { text-align: center; color: var(--muted); font-size: 12px; padding: 16px; }
</style>
</head>
<body>
<header>
  <div>
    <h1>PBWA Debug Mock Server</h1>
    <p>Android: <span class="mono">http://10.0.2.2:8080</span> &nbsp;·&nbsp; iOS: <span class="mono">http://127.0.0.1:8080</span></p>
  </div>
  <div class="actions">
    <span class="pill"><span id="statusDot" class="dot wait"></span><span id="statusText">Checking…</span></span>
    <a class="btn secondary" href="/api/snapshot" target="_blank">Raw JSON</a>
    <button class="secondary" onclick="refreshAll()">Refresh</button>
    <button class="danger" onclick="resetDb()">Reset DB</button>
  </div>
</header>
<main>
  <div class="grid" id="stats"></div>
  <div class="tabs">
    <button class="tab active" onclick="showTab('logs', this)">API Logs</button>
    <button class="tab" onclick="showTab('members', this)">Members</button>
    <button class="tab" onclick="showTab('events', this)">Events</button>
    <button class="tab" onclick="showTab('notices', this)">Notices</button>
    <button class="tab" onclick="showTab('forms', this)">Forms & Responses</button>
    <button class="tab" onclick="showTab('inquiries', this)">Inquiries</button>
  </div>
  <div class="panel" id="panel"><div class="empty">Loading…</div></div>
</main>
<footer>Auto-refreshing every 3 seconds · Persisted to <span class="mono">mock-server/data/db.json</span></footer>
<script>
let currentTab = 'logs';
let latestSnap = null;
let latestLogs = [];

function esc(s) {
  return String(s ?? '').replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
}

function showTab(tab, btn) {
  currentTab = tab;
  document.querySelectorAll('.tab').forEach(t => t.classList.remove('active'));
  btn.classList.add('active');
  renderPanel();
}

function statusBadge(st) {
  if (st === 'ACTIVE') return '<span class="badge b-green">Active</span>';
  if (st === 'EXPIRING_SOON') return '<span class="badge b-amber">Expiring</span>';
  return '<span class="badge b-red">Inactive</span>';
}

function renderStats(c) {
  const cards = [
    ['Members', c.members, `${c.activeMembers} active · ${c.expiringMembers} exp · ${c.inactiveMembers} inactive`],
    ['Collected', '₹' + Number(c.collectedInr).toLocaleString('en-IN'), 'Pending ₹' + Number(c.pendingInr).toLocaleString('en-IN')],
    ['Events', c.events, 'Incl. day-wise schedules'],
    ['Notices', c.notices, 'Live community desk'],
    ['Forms', c.forms, `${c.submissions} submissions`],
    ['Inquiries', c.inquiries, `${c.reminderLogs} reminder logs`],
  ];
  document.getElementById('stats').innerHTML = cards.map(([l,v,s]) =>
    `<div class="stat"><div class="label">${esc(l)}</div><div class="val">${esc(v)}</div><div class="sub">${esc(s)}</div></div>`
  ).join('');
}

function renderPanel() {
  const el = document.getElementById('panel');
  if (currentTab === 'logs') {
    if (!latestLogs.length) { el.innerHTML = '<div class="empty">No API requests yet. Open the Android or iOS app to see live traffic.</div>'; return; }
    el.innerHTML = `<table><thead><tr><th>Time</th><th>Method</th><th>Path</th><th>Status</th><th>Latency</th><th>Note</th></tr></thead><tbody>` +
      latestLogs.map(l => {
        const cls = l.status < 300 ? 'b-green' : (l.status < 400 ? 'b-amber' : 'b-red');
        return `<tr><td class="mono">${esc(l.time)}</td><td><span class="badge b-maroon">${esc(l.method)}</span></td><td class="mono">${esc(l.path)}</td><td><span class="badge ${cls}">${esc(l.status)}</span></td><td class="mono">${esc(l.ms)} ms</td><td class="muted">${esc(l.note||'')}</td></tr>`;
      }).join('') + `</tbody></table>`;
    return;
  }
  if (!latestSnap) {
    el.innerHTML = '<div class="empty">Waiting for the PBWA app to connect and auto-seed the mock database via <span class="mono">POST /api/seed</span>…</div>';
    return;
  }
  if (currentTab === 'members') {
    el.innerHTML = `<table><thead><tr><th>ID</th><th>Member</th><th>Status</th><th>Due</th><th>Next Due</th><th>Payments</th></tr></thead><tbody>` +
      (latestSnap.members || []).map(m =>
        `<tr><td class="mono">${esc(m.id)}</td><td><b>${esc(m.fullName)}</b><br><span class="muted">${esc(m.phone)}</span></td><td>${statusBadge(m.status)}</td><td>₹${esc(m.amountDueInr)}</td><td>${esc(m.nextDueDate)}</td><td>${(m.payments||[]).length}</td></tr>`
      ).join('') + `</tbody></table>`;
  } else if (currentTab === 'events') {
    el.innerHTML = `<table><thead><tr><th>Title</th><th>Category</th><th>Date</th><th>RSVPs</th><th>Day Schedules</th></tr></thead><tbody>` +
      (latestSnap.events || []).map(e =>
        `<tr><td><b>${esc(e.title)}</b><br><span class="muted">${esc(e.venue)}</span></td><td><span class="badge b-maroon">${esc(e.customTypeLabel || e.category)}</span></td><td>${esc(e.dateDisplay)}</td><td>${esc(e.rsvpCount)}</td><td>${(e.daySchedules||[]).length} days</td></tr>`
      ).join('') + `</tbody></table>`;
  } else if (currentTab === 'notices') {
    el.innerHTML = `<table><thead><tr><th>Title</th><th>Type</th><th>Audience</th><th>Pinned</th><th>Read</th></tr></thead><tbody>` +
      (latestSnap.notices || []).map(n =>
        `<tr><td><b>${esc(n.title)}</b><br><span class="muted">${esc(n.postedDate)}</span></td><td><span class="badge b-maroon">${esc(n.type)}</span></td><td>${esc(n.audience)}</td><td>${n.pinned ? '📌' : '—'}</td><td>${n.isRead ? '✅' : 'Unread'}</td></tr>`
      ).join('') + `</tbody></table>`;
  } else if (currentTab === 'forms') {
    el.innerHTML = `<table><thead><tr><th>Form</th><th>Deadline</th><th>Audience</th><th>Fields</th><th>Submissions</th></tr></thead><tbody>` +
      (latestSnap.forms || []).map(f =>
        `<tr><td><b>${esc(f.title)}</b></td><td>${esc(f.deadline)}</td><td>${esc(f.audience)}</td><td>${(f.fields||[]).length}</td><td><b>${(f.submissions||[]).length}</b></td></tr>`
      ).join('') + `</tbody></table>`;
  } else if (currentTab === 'inquiries') {
    const items = latestSnap.inquiries || [];
    if (!items.length) { el.innerHTML = '<div class="empty">No Contact Us inquiries yet. Submit one from the Home footer or Card tab.</div>'; return; }
    el.innerHTML = `<table><thead><tr><th>Date</th><th>Name</th><th>Topic</th><th>Message</th></tr></thead><tbody>` +
      items.map(i =>
        `<tr><td>${esc(i.submittedDate)}</td><td><b>${esc(i.name)}</b><br><span class="muted">${esc(i.phone)}</span></td><td><span class="badge b-maroon">${esc(i.topic)}</span></td><td>${esc(i.message)}</td></tr>`
      ).join('') + `</tbody></table>`;
  }
}

async function refreshAll() {
  try {
    const [healthRes, logsRes, snapRes] = await Promise.all([
      fetch('/api/health'),
      fetch('/api/logs'),
      fetch('/api/snapshot')
    ]);
    const health = await healthRes.json();
    latestLogs = await logsRes.json();
    latestSnap = snapRes.status === 200 ? await snapRes.json() : null;
    renderStats(health.counts);
    const dot = document.getElementById('statusDot');
    const txt = document.getElementById('statusText');
    if (health.seeded) {
      dot.className = 'dot';
      txt.textContent = `Live · Up ${health.uptimeSeconds}s`;
    } else {
      dot.className = 'dot wait';
      txt.textContent = 'Awaiting App Seed';
    }
    renderPanel();
  } catch (e) {
    document.getElementById('statusText').textContent = 'Disconnected';
  }
}

async function resetDb() {
  if (!confirm('Reset the mock database back to the initial PBWA seed snapshot?')) return;
  await fetch('/api/reset', { method: 'POST' });
  await refreshAll();
}

refreshAll();
setInterval(refreshAll, 3000);
</script>
</body>
</html>
"""


class PbwaMockHandler(BaseHTTPRequestHandler):
    def log_message(self, format, *args):
        # Suppress default verbose HTTP server log; we emit clean structured logs.
        return

    def _cors(self):
        self.send_header("Access-Control-Allow-Origin", "*")
        self.send_header("Access-Control-Allow-Methods", "GET, POST, PUT, PATCH, DELETE, OPTIONS")
        self.send_header("Access-Control-Allow-Headers", "Content-Type, Accept")

    def _send_json(self, code: int, payload, start_t: float, note: str = ""):
        raw = json.dumps(payload, ensure_ascii=False).encode("utf-8")
        self.send_response(code)
        self.send_header("Content-Type", "application/json; charset=UTF-8")
        self.send_header("Content-Length", str(len(raw)))
        self._cors()
        self.end_headers()
        self.wfile.write(raw)
        self._record(code, start_t, note)

    def _send_empty(self, code: int, start_t: float, note: str = ""):
        self.send_response(code)
        self.send_header("Content-Length", "0")
        self._cors()
        self.end_headers()
        self._record(code, start_t, note)

    def _record(self, code: int, start_t: float, note: str = ""):
        ms = int((time.time() - start_t) * 1000)
        ts = datetime.datetime.now().strftime("%H:%M:%S")
        # Avoid flooding logs with dashboard polling
        if self.path not in ("/api/logs", "/api/health") and not self.path.startswith("/favicon"):
            REQUEST_LOGS.appendleft({
                "time": ts,
                "method": self.command,
                "path": self.path,
                "status": code,
                "ms": ms,
                "note": note,
            })
            print(f"[{ts}] {self.command:6s} {self.path} -> {code} ({ms}ms) {note}")

    def _read_json(self) -> dict:
        length = int(self.headers.get("Content-Length", "0") or "0")
        if length <= 0:
            return {}
        body = self.rfile.read(length).decode("utf-8")
        return json.loads(body) if body.strip() else {}

    def _maybe_delay(self):
        if SIMULATED_DELAY_MS > 0:
            time.sleep(SIMULATED_DELAY_MS / 1000.0)

    def do_OPTIONS(self):
        start_t = time.time()
        self.send_response(204)
        self._cors()
        self.end_headers()
        self._record(204, start_t)

    def do_GET(self):
        start_t = time.time()
        parsed = urlparse(self.path)
        p = parsed.path

        if p == "/" or p == "/dashboard":
            html = DASHBOARD_HTML.encode("utf-8")
            self.send_response(200)
            self.send_header("Content-Type", "text/html; charset=UTF-8")
            self.send_header("Content-Length", str(len(html)))
            self.end_headers()
            self.wfile.write(html)
            return

        if p == "/api/health":
            with STATE_LOCK:
                payload = {
                    "status": "ok",
                    "mode": "debug-mock",
                    "seeded": DB is not None,
                    "uptimeSeconds": int(time.time() - STARTED_AT),
                    "serverTime": now_iso(),
                    "counts": compute_counts(DB),
                }
            self._send_json(200, payload, start_t)
            return

        if p == "/api/logs":
            self._send_json(200, list(REQUEST_LOGS), start_t)
            return

        if p == "/api/snapshot":
            self._maybe_delay()
            with STATE_LOCK:
                if DB is None:
                    self._send_empty(204, start_t, "not seeded yet")
                else:
                    self._send_json(200, DB, start_t, "snapshot synced")
            return

        self._send_json(404, {"error": f"Unknown endpoint: {p}"}, start_t)

    def do_POST(self):
        global DB
        start_t = time.time()
        self._maybe_delay()
        parsed = urlparse(self.path)
        p = parsed.path
        qs = parse_qs(parsed.query)

        try:
            body = self._read_json()
        except Exception as exc:
            self._send_json(400, {"error": f"Invalid JSON: {exc}"}, start_t)
            return

        with STATE_LOCK:
            if p == "/api/seed":
                force = qs.get("force", ["false"])[0].lower() == "true"
                if DB is None or force:
                    DB = body
                    save_json_atomic(DB_PATH, DB)
                    save_json_atomic(SEED_BACKUP_PATH, DB)
                    self._send_json(201, {"status": "seeded", "counts": compute_counts(DB)}, start_t, "initial seed saved")
                else:
                    self._send_json(200, DB, start_t, "already seeded")
                return

            if p == "/api/reset":
                if SEED_BACKUP_PATH.exists():
                    DB = json.loads(SEED_BACKUP_PATH.read_text(encoding="utf-8"))
                    save_json_atomic(DB_PATH, DB)
                    self._send_json(200, DB, start_t, "database reset to seed")
                else:
                    DB = None
                    if DB_PATH.exists():
                        DB_PATH.unlink()
                    self._send_empty(204, start_t, "database cleared")
                return

            if DB is None:
                self._send_json(409, {"error": "Server not seeded yet. Call POST /api/seed first."}, start_t)
                return

            if p == "/api/events":
                DB.setdefault("events", []).insert(0, body)
                save_json_atomic(DB_PATH, DB)
                self._send_json(201, DB, start_t, f"published event: {body.get('title','')}")
                return

            parts = [unquote(x) for x in p.strip("/").split("/")]
            if len(parts) == 4 and parts[0] == "api" and parts[1] == "events" and parts[3] == "rsvp":
                ev_id = parts[2]
                for ev in DB.get("events", []):
                    if ev.get("id") == ev_id:
                        next_state = not ev.get("isRsvpedByUser", False)
                        ev["isRsvpedByUser"] = next_state
                        ev["rsvpCount"] = max(0, ev.get("rsvpCount", 0) + (1 if next_state else -1))
                        save_json_atomic(DB_PATH, DB)
                        self._send_json(200, DB, start_t, f"rsvp={next_state}")
                        return
                self._send_json(404, {"error": "Event not found"}, start_t)
                return

            if p == "/api/notices":
                DB.setdefault("notices", []).insert(0, body)
                save_json_atomic(DB_PATH, DB)
                self._send_json(201, DB, start_t, f"notice: {body.get('title','')}")
                return

            if len(parts) == 4 and parts[0] == "api" and parts[1] == "notices" and parts[3] == "read":
                nid = parts[2]
                for n in DB.get("notices", []):
                    if n.get("id") == nid:
                        n["isRead"] = True
                        save_json_atomic(DB_PATH, DB)
                        self._send_json(200, DB, start_t, "marked read")
                        return
                self._send_json(404, {"error": "Notice not found"}, start_t)
                return

            if p == "/api/forms":
                DB.setdefault("forms", []).insert(0, body)
                save_json_atomic(DB_PATH, DB)
                self._send_json(201, DB, start_t, f"form: {body.get('title','')}")
                return

            if len(parts) == 4 and parts[0] == "api" and parts[1] == "forms" and parts[3] == "submissions":
                fid = parts[2]
                for f in DB.get("forms", []):
                    if f.get("id") == fid:
                        f.setdefault("submissions", []).insert(0, body)
                        save_json_atomic(DB_PATH, DB)
                        self._send_json(201, DB, start_t, f"submission by {body.get('memberName','')}")
                        return
                self._send_json(404, {"error": "Form not found"}, start_t)
                return

            if p == "/api/members":
                DB.setdefault("members", []).insert(0, body)
                save_json_atomic(DB_PATH, DB)
                self._send_json(201, DB, start_t, f"member: {body.get('fullName','')}")
                return

            if len(parts) == 4 and parts[0] == "api" and parts[1] == "members" and parts[3] == "payments":
                mid = parts[2]
                amount = int(body.get("amountInr", 0))
                method = body.get("method", "UPI")
                ref = body.get("referenceNo", "") or f"PBWA-{random.randint(100000, 999999)}"
                pay_date = body.get("paidDate") or today_display()
                for m in DB.get("members", []):
                    if m.get("id") == mid:
                        remaining = max(0, m.get("amountDueInr", 0) - amount)
                        payment = {
                            "id": body.get("id") or f"PAY-{random.randint(1000, 9999)}",
                            "memberId": mid,
                            "cycleYear": "2026–27",
                            "amountInr": amount,
                            "method": method,
                            "referenceNo": ref,
                            "paidDate": pay_date,
                        }
                        m.setdefault("payments", []).insert(0, payment)
                        m["amountDueInr"] = remaining
                        m["lastPaidDate"] = pay_date
                        if remaining == 0:
                            m["status"] = "ACTIVE"
                            m["nextDueDate"] = "31 Dec 2027"
                            m["daysUntilDue"] = 376
                        elif m.get("daysUntilDue", 99) <= 30:
                            m["status"] = "EXPIRING_SOON"
                        save_json_atomic(DB_PATH, DB)
                        self._send_json(201, DB, start_t, f"₹{amount} via {method}")
                        return
                self._send_json(404, {"error": "Member not found"}, start_t)
                return

            if len(parts) == 4 and parts[0] == "api" and parts[1] == "reminders" and parts[3] == "toggle":
                rid = parts[2]
                for r in DB.get("reminderRules", []):
                    if r.get("id") == rid:
                        r["enabled"] = not r.get("enabled", False)
                        save_json_atomic(DB_PATH, DB)
                        self._send_json(200, DB, start_t, f"enabled={r['enabled']}")
                        return
                self._send_json(404, {"error": "Reminder rule not found"}, start_t)
                return

            if p == "/api/reminders/logs":
                logs = body if isinstance(body, list) else body.get("logs", [])
                DB["reminderLogs"] = list(logs) + DB.get("reminderLogs", [])
                save_json_atomic(DB_PATH, DB)
                self._send_json(201, DB, start_t, f"+{len(logs)} logs")
                return

            if p == "/api/inquiries":
                DB.setdefault("inquiries", []).insert(0, body)
                save_json_atomic(DB_PATH, DB)
                self._send_json(201, DB, start_t, f"inquiry: {body.get('topic','')}")
                return

            if p == "/api/souvenirs":
                year = int(body.get("year", 0))
                is_latest = bool(body.get("isLatest", False))
                existing = [s for s in DB.get("souvenirs", []) if int(s.get("year", -1)) != year]
                if is_latest:
                    for s in existing:
                        s["isLatest"] = False
                next_list = sorted([body] + existing, key=lambda x: int(x.get("year", 0)), reverse=True)
                DB["souvenirs"] = next_list
                save_json_atomic(DB_PATH, DB)
                self._send_json(201, DB, start_t, f"souvenir: {body.get('title','')}")
                return

        self._send_json(404, {"error": f"Unknown POST endpoint: {p}"}, start_t)

    def do_PUT(self):
        global DB
        start_t = time.time()
        self._maybe_delay()
        p = urlparse(self.path).path

        try:
            body = self._read_json()
        except Exception as exc:
            self._send_json(400, {"error": f"Invalid JSON: {exc}"}, start_t)
            return

        with STATE_LOCK:
            if DB is None:
                self._send_json(409, {"error": "Server not seeded yet."}, start_t)
                return

            parts = [unquote(x) for x in p.strip("/").split("/")]

            if len(parts) == 4 and parts[0] == "api" and parts[1] == "events" and parts[3] == "schedules":
                ev_id = parts[2]
                schedules = body if isinstance(body, list) else body.get("daySchedules", [])
                for ev in DB.get("events", []):
                    if ev.get("id") == ev_id:
                        ev["daySchedules"] = schedules
                        save_json_atomic(DB_PATH, DB)
                        self._send_json(200, DB, start_t, f"{len(schedules)} days saved")
                        return
                self._send_json(404, {"error": "Event not found"}, start_t)
                return

            if len(parts) == 4 and parts[0] == "api" and parts[1] == "reminders" and parts[3] == "template":
                rid = parts[2]
                for r in DB.get("reminderRules", []):
                    if r.get("id") == rid:
                        r["messageTemplate"] = body.get("messageTemplate", "")
                        save_json_atomic(DB_PATH, DB)
                        self._send_json(200, DB, start_t, "template updated")
                        return
                self._send_json(404, {"error": "Reminder rule not found"}, start_t)
                return

            if p == "/api/home/banner":
                hc = DB.setdefault("homeConfig", {})
                if "title" in body:
                    hc["heroTitle"] = body["title"]
                if "subtitle" in body:
                    hc["heroSubtitle"] = body["subtitle"]
                if "nextEvent" in body:
                    hc["nextMajorEventName"] = body["nextEvent"]
                save_json_atomic(DB_PATH, DB)
                self._send_json(200, DB, start_t, "hero banner updated")
                return

            if p == "/api/home/banners":
                slides = body if isinstance(body, list) else body.get("slides", [])
                DB.setdefault("homeConfig", {})["bannerSlides"] = slides
                save_json_atomic(DB_PATH, DB)
                self._send_json(200, DB, start_t, f"{len(slides)} banner slides")
                return

            if p == "/api/home/social":
                DB.setdefault("homeConfig", {})["socialLinks"] = body
                save_json_atomic(DB_PATH, DB)
                self._send_json(200, DB, start_t, "social links updated")
                return

        self._send_json(404, {"error": f"Unknown PUT endpoint: {p}"}, start_t)

    def do_DELETE(self):
        global DB
        start_t = time.time()
        self._maybe_delay()
        p = urlparse(self.path).path

        with STATE_LOCK:
            if DB is None:
                self._send_json(409, {"error": "Server not seeded yet."}, start_t)
                return

            parts = [unquote(x) for x in p.strip("/").split("/")]
            if len(parts) == 3 and parts[0] == "api" and parts[1] == "souvenirs":
                sid = parts[2]
                souvenirs = DB.get("souvenirs", [])
                target = next((s for s in souvenirs if s.get("id") == sid), None)
                if not target:
                    self._send_json(404, {"error": "Souvenir not found"}, start_t)
                    return
                remaining = sorted(
                    [s for s in souvenirs if s.get("id") != sid],
                    key=lambda x: int(x.get("year", 0)),
                    reverse=True,
                )
                if target.get("isLatest") and remaining:
                    for idx, s in enumerate(remaining):
                        s["isLatest"] = (idx == 0)
                DB["souvenirs"] = remaining
                save_json_atomic(DB_PATH, DB)
                self._send_json(200, DB, start_t, f"deleted souvenir: {target.get('title', sid)}")
                return

        self._send_json(404, {"error": f"Unknown DELETE endpoint: {p}"}, start_t)


def main():
    global SIMULATED_DELAY_MS
    parser = argparse.ArgumentParser(description="PBWA Debug Mock Server")
    parser.add_argument("--host", default="0.0.0.0", help="Bind address (default: 0.0.0.0)")
    parser.add_argument("--port", type=int, default=8080, help="Port (default: 8080)")
    parser.add_argument("--delay-ms", type=int, default=0, help="Optional artificial latency in ms")
    args = parser.parse_args()

    SIMULATED_DELAY_MS = max(0, args.delay_ms)
    load_db()

    server = ThreadingHTTPServer((args.host, args.port), PbwaMockHandler)
    print("=" * 60)
    print("  PBWA Debug Mock Server is running!")
    print(f"  Dashboard : http://127.0.0.1:{args.port}/")
    print(f"  iOS Sim   : http://127.0.0.1:{args.port}/api/snapshot")
    print(f"  Android   : http://10.0.2.2:{args.port}/api/snapshot")
    print(f"  DB File   : {DB_PATH}")
    if SIMULATED_DELAY_MS:
        print(f"  Latency   : {SIMULATED_DELAY_MS}ms per API call")
    print("=" * 60)
    try:
        server.serve_forever()
    except KeyboardInterrupt:
        print("\n[PBWA Mock] Shutting down.")
        server.server_close()


if __name__ == "__main__":
    main()
