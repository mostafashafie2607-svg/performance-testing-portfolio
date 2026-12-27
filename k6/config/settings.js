export const BASE_URL = __ENV.BASE_URL || 'http://127.0.0.1:8000';
export const THINK_TIME = 1; // seconds between steps
export const THRESHOLDS = {
  http_req_duration: ['p(95)<500'],
  'http_req_duration{name:Create order}': ['p(95)<500'],
  http_req_failed: ['rate<0.01'],
  checks: ['rate>0.99'],
};
