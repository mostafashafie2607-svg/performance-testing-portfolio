import http from 'k6/http';
import { check } from 'k6';
import { BASE_URL } from '../config/settings.js';

export function listUsers() {
  const res = http.get(`${BASE_URL}/users`, { tags: { name: 'List users' } });
  return check(res, { 'list users is 200': (r) => r.status === 200 }) ? res.json() : [];
}

export function getUser(id) {
  const res = http.get(`${BASE_URL}/users/${id}`, { tags: { name: 'Get user' } });
  check(res, { 'get user is 200': (r) => r.status === 200 });
}
