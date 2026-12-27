import http from 'k6/http';
import { check } from 'k6';
import { BASE_URL } from '../config/settings.js';
import { loginBody } from '../bodies/auth.js';

export function login(user) {
  const res = http.post(`${BASE_URL}/login`, loginBody(user), {
    headers: { 'Content-Type': 'application/json' },
    tags: { name: 'Login' },
  });
  const ok = check(res, { 'login is 200': (r) => r.status === 200 });
  return ok ? res.json('token') : null; // correlation: used by later requests
}
