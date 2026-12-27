import http from 'k6/http';
import { check } from 'k6';
import { BASE_URL } from '../config/settings.js';
import { createOrderBody } from '../bodies/order.js';

const auth = (token) => ({ Authorization: `Bearer ${token}`, 'Content-Type': 'application/json' });

export function createOrder(token, userId) {
  const res = http.post(`${BASE_URL}/orders`, createOrderBody(userId), {
    headers: auth(token),
    tags: { name: 'Create order' },
  });
  return check(res, { 'create order is 201': (r) => r.status === 201 }) ? res.json('id') : null;
}

export function getOrder(token, orderId) {
  const res = http.get(`${BASE_URL}/orders/${orderId}`, { headers: auth(token), tags: { name: 'Get order' } });
  check(res, { 'get order is 200': (r) => r.status === 200 });
}
