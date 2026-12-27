# Performance Testing Portfolio

Demo performance tests written from scratch, running the same user journey with different tools. k6 is done; Gatling, JMeter and LoadRunner are planned.

## User journey

1. `GET /users`
2. `GET /users/1`
3. `POST /posts`

There is a 1 second pause after each request.

## Structure

- `demo-api/server.py`: small local API used as the test target (Python, no extra packages)
- `k6/user-journey.js`: k6 script with checks and thresholds

## How to run

Start the API:

```
cd demo-api
python server.py
```

In a second terminal:

```
cd k6
k6 run user-journey.js
```

## k6 results (27 December 2026)

Load: 5 virtual users for 1 minute.

| Metric | Result | Threshold |
|---|---|---|
| Requests | 300 (about 5 per second) | |
| Failed requests | 0% | below 1% |
| Average response time | 0.50 ms | |
| p95 response time | 1.02 ms | below 500 ms |
| Checks passed | 300 of 300 | |

**Limitation:** k6 and the API ran on the same laptop with no network or database. These numbers show that the script works; they do not represent a real system's performance.

## What I learned

My first runs used a public demo site and had intermittent connection errors (22% failed requests in one 5-user run). Single requests sometimes failed too, so I did not treat it as a load problem. The cause was not confirmed, so I moved to a local API to get repeatable runs.
