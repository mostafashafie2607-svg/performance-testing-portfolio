"""Small demo API for performance testing practice. Runs only on this laptop."""
import json
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer

USERS = [{"id": i, "name": f"Demo User {i}"} for i in range(1, 11)]


class Handler(BaseHTTPRequestHandler):
    protocol_version = "HTTP/1.1"

    def reply(self, status, body):
        data = json.dumps(body).encode()
        self.send_response(status)
        self.send_header("Content-Type", "application/json")
        self.send_header("Content-Length", str(len(data)))
        self.end_headers()
        self.wfile.write(data)

    def do_GET(self):
        if self.path == "/users":
            return self.reply(200, USERS)
        for user in USERS:
            if self.path == f"/users/{user['id']}":
                return self.reply(200, user)
        self.reply(404, {"error": "not found"})

    def do_POST(self):
        body = self.rfile.read(int(self.headers.get("Content-Length", 0)))
        if self.path != "/posts":
            return self.reply(404, {"error": "not found"})
        try:
            post = json.loads(body)
        except ValueError:
            return self.reply(400, {"error": "invalid JSON"})
        self.reply(201, {"id": 101, "received": post})

    def log_message(self, *args):
        pass  # keep the window quiet during tests


if __name__ == "__main__":
    print("Demo API running on http://127.0.0.1:8000 (Ctrl+C to stop)")
    ThreadingHTTPServer(("127.0.0.1", 8000), Handler).serve_forever()
