"""Small demo API for performance testing practice. Runs only on this laptop."""
import itertools
import json
import os
import secrets
import threading
import time
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer

USERS = [{"id": i, "name": f"Demo User {i}"} for i in range(1, 11)]
PASSWORD = "demo-pass"  # fake value, only for this local demo

# Orders go through a small simulated database connection pool.
# It is a deliberate bottleneck, so the stress test has something to find.
POOL_SIZE = int(os.environ.get("POOL_SIZE", "2"))
QUERY_SECONDS = float(os.environ.get("QUERY_SECONDS", "0.1"))
pool = threading.BoundedSemaphore(POOL_SIZE)
tokens, orders, order_ids = set(), {}, itertools.count(1)


def query():
    with pool:
        time.sleep(QUERY_SECONDS)


class Server(ThreadingHTTPServer):
    request_queue_size = 512


class Handler(BaseHTTPRequestHandler):
    protocol_version = "HTTP/1.1"

    def reply(self, status, body):
        data = json.dumps(body).encode()
        self.send_response(status)
        self.send_header("Content-Type", "application/json")
        self.send_header("Content-Length", str(len(data)))
        self.end_headers()
        self.wfile.write(data)

    def authorized(self):
        return self.headers.get("Authorization", "")[len("Bearer "):] in tokens

    def do_GET(self):
        if self.path.startswith("/orders/"):
            if not self.authorized():
                return self.reply(401, {"error": "unauthorized"})
            order = orders.get(self.path.rsplit("/", 1)[1])
            return self.reply(200, order) if order else self.reply(404, {"error": "not found"})
        if self.path == "/users":
            return self.reply(200, USERS)
        for user in USERS:
            if self.path == f"/users/{user['id']}":
                return self.reply(200, user)
        self.reply(404, {"error": "not found"})

    def do_POST(self):
        body = self.rfile.read(int(self.headers.get("Content-Length", 0)))
        if self.path not in ("/posts", "/login", "/orders"):
            return self.reply(404, {"error": "not found"})
        try:
            post = json.loads(body)
        except ValueError:
            return self.reply(400, {"error": "invalid JSON"})
        if self.path == "/login":
            names = {f"user{i}" for i in range(1, 11)}
            if post.get("username") not in names or post.get("password") != PASSWORD:
                return self.reply(401, {"error": "wrong username or password"})
            token = secrets.token_hex(16)
            tokens.add(token)
            return self.reply(200, {"token": token})
        if self.path == "/orders":
            if not self.authorized():
                return self.reply(401, {"error": "unauthorized"})
            query()
            order_id = str(next(order_ids))
            orders[order_id] = {"id": order_id, **post}
            return self.reply(201, orders[order_id])
        self.reply(201, {"id": 101, "received": post})

    def log_message(self, *args):
        pass  # keep the window quiet during tests


if __name__ == "__main__":
    print("Demo API running on http://127.0.0.1:8000 (Ctrl+C to stop), pool size", POOL_SIZE)
    Server(("127.0.0.1", 8000), Handler).serve_forever()
