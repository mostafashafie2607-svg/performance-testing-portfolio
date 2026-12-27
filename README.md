# Performance Testing Portfolio

Demo performance tests written from scratch, running the same user journey with different tools. k6 and Gatling are done; JMeter and LoadRunner are planned.

## User journey

1. `GET /users`
2. `GET /users/1`
3. `POST /posts`

There is a 1 second pause after each request.

## Structure

- `demo-api/server.py`: small local API used as the test target (Python, no extra packages)
- `k6/user-journey.js`: k6 script with checks and thresholds
- `gatling/`: Gatling simulation in Java (Maven) with checks and assertions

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

Or run Gatling:

```
cd gatling
mvn gatling:test
```

## Results (27 December 2026)

Load: 5 virtual users for 1 minute, same journey in both tools.

| Metric | k6 | Gatling |
|---|---|---|
| Requests | 300 | 300 |
| Requests per second | 5.0 | 4.9 |
| Failed requests | 0% | 0% |
| Average response time | 0.50 ms | 1 ms |
| p95 response time | 1.02 ms | 2 ms |
| Maximum response time | 7.08 ms | 13 ms |

Pass rules in both: p95 below 500 ms and failed requests below 1%.

**Limitations:** the load tool and the API ran on the same laptop with no network or database, so these numbers show that the scripts work, not how a real system performs. Each tool was run once, and Gatling reports whole milliseconds, so the small differences do not show that one tool is faster.

## What I learned

My first runs used a public demo site and had intermittent connection errors (22% failed requests in one 5-user run). Single requests sometimes failed too, so I did not treat it as a load problem. The cause was not confirmed, so I moved to a local API to get repeatable runs.
