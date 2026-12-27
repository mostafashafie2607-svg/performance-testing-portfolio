import { sleep } from 'k6';
import { THINK_TIME } from '../config/settings.js';
import { login } from '../requests/auth.js';
import { listUsers, getUser } from '../requests/users.js';
import { createOrder, getOrder } from '../requests/orders.js';

export function userJourney(user) {
  const token = login(user);
  sleep(THINK_TIME);
  if (!token) return;

  const users = listUsers();
  sleep(THINK_TIME);
  if (!users.length) return;

  const userId = users[Math.floor(Math.random() * users.length)].id;
  getUser(userId);
  sleep(THINK_TIME);

  const orderId = createOrder(token, userId);
  sleep(THINK_TIME);
  if (!orderId) return;

  getOrder(token, orderId);
  sleep(THINK_TIME);
}
