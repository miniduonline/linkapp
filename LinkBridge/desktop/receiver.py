#!/usr/bin/env python3
import http.server
import socket
import threading
import webbrowser
from datetime import datetime

HOST = '0.0.0.0'
PORT = 8765

HTML = '''<!doctype html>
<html>
<head>
<meta charset="utf-8">
<title>LinkBridge Receiver</title>
<style>
body { font-family: Arial, sans-serif; margin: 30px; }
.card { border: 1px solid #ddd; border-radius: 12px; padding: 18px; margin-bottom: 14px; }
.link { word-break: break-all; font-size: 18px; }
.time { color: #666; margin-bottom: 8px; }
</style>
</head>
<body>
<h1>LinkBridge Receiver</h1>
<p>Phone එකෙන් එවන links මෙතන දිස්වෙනවා.</p>
<div id="items"></div>
<script>
async function load() {
  const res = await fetch('/items');
  const data = await res.json();
  const root = document.getElementById('items');
  root.innerHTML = data.reverse().map(item => `
    <div class="card">
      <div class="time">${item.time}</div>
      <div class="link"><a href="${item.url}" target="_blank">${item.url}</a></div>
    </div>
  `).join('');
}
load();
setInterval(load, 2000);
</script>
</body>
</html>'''

items = []


def local_ip():
    s = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
    try:
        s.connect(('8.8.8.8', 80))
        return s.getsockname()[0]
    except Exception:
        return '127.0.0.1'
    finally:
        s.close()


class Handler(http.server.BaseHTTPRequestHandler):
    def do_GET(self):
        if self.path == '/' or self.path == '/index.html':
            self.send_response(200)
            self.send_header('Content-Type', 'text/html; charset=utf-8')
            self.end_headers()
            self.wfile.write(HTML.encode('utf-8'))
        elif self.path == '/items':
            import json
            self.send_response(200)
            self.send_header('Content-Type', 'application/json; charset=utf-8')
            self.end_headers()
            self.wfile.write(json.dumps(items).encode('utf-8'))
        else:
            self.send_response(404)
            self.end_headers()

    def do_POST(self):
        if self.path != '/share':
            self.send_response(404)
            self.end_headers()
            return
        length = int(self.headers.get('Content-Length', '0'))
        body = self.rfile.read(length).decode('utf-8', errors='replace').strip()
        if body:
            items.append({'url': body, 'time': datetime.now().strftime('%Y-%m-%d %H:%M:%S')})
            print('Received:', body)
        self.send_response(204)
        self.end_headers()

    def log_message(self, fmt, *args):
        pass


def main():
    ip = local_ip()
    print(f'LinkBridge Receiver running on http://{ip}:{PORT}')
    print('Use this IP inside the Android app.')
    server = http.server.ThreadingHTTPServer((HOST, PORT), Handler)
    threading.Timer(1.0, lambda: webbrowser.open(f'http://127.0.0.1:{PORT}')).start()
    server.serve_forever()


if __name__ == '__main__':
    main()
