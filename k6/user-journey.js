import http from 'k6/http';
import { check, sleep } from 'k6';

const BASE = __ENV.BASE_URL || 'http://127.0.0.1:8000';

// Default target is the local demo API (demo-api/server.py).
export const options = {
  vus: 5,
  duration: '1m',
  thresholds: {
    http_req_duration: ['p(95)<500'], // 95% of requests under 500 ms
    http_req_failed: ['rate<0.01'],   // less than 1% failed requests
  },
};

export default function () {
  const list = http.get(`${BASE}/users`);
  check(list, { 'list users is 200': (r) => r.status === 200 });
  sleep(1);

  const user = http.get(`${BASE}/users/1`);
  check(user, { 'get user is 200': (r) => r.status === 200 });
  sleep(1);

  const post = http.post(
    `${BASE}/posts`,
    JSON.stringify({ title: 'test', body: 'hello', userId: 1 }),
    { headers: { 'Content-Type': 'application/json' } },
  );
  check(post, { 'create post is 201': (r) => r.status === 201 });
  sleep(1);
}
