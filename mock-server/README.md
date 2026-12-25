# PBWA Debug Mock Server

A zero-dependency Python 3 local REST server + live web dashboard so you can test the entire PBWA Android & iOS apps end-to-end with real HTTP requests, persistent state across restarts, and cross-device sync (e.g. publish an event on Android and watch it appear on iOS!).

## Start the Server

```bash
python3 mock-server/server.py
```

Optional flags:
- `--port 8080` (default `8080`)
- `--delay-ms 150` (simulate network latency)

## URLs
- **Live Web Dashboard:** http://127.0.0.1:8080/
- **Android Emulator:** `http://10.0.2.2:8080` (configured automatically)
- **iOS Simulator:** `http://127.0.0.1:8080` (configured automatically)

## How It Works
- On first launch while the server is running, the app pushes `SeedData.initialSnapshot()` to `POST /api/seed`.
- Every mutation (RSVP, publish event/notice/form, day-wise schedule editor, form submission, payment recorded, reminder toggles/blasts, home banners, social links, Contact Us inquiry) updates the UI optimistically and persists over HTTP to `mock-server/data/db.json`.
- If the server is stopped, the app gracefully stays usable in **Local Fallback** mode.
- Click **Reset DB** in the dashboard (or inside the app's **Card** / **Admin Studio** debug card) to restore clean seed data at any time.
