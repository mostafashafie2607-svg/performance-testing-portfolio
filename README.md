# Performance Testing Portfolio

Demo performance tests written from scratch, running the same user journey with different tools. It covers k6, Gatling, JMeter and LoadRunner.

## User journey

1. `GET /users`
2. `GET /users/1`
3. `POST /posts`

There is a 1 second pause after each request.

## Structure

- `demo-api/server.py`: small local API used as the test target (Python, no extra packages)
- `k6/user-journey.js`: k6 script with checks and thresholds
- `gatling/`: Gatling simulation in Java (Maven) with checks and assertions
- `jmeter/user-journey.jmx`: JMeter test plan with response code assertions
- `loadrunner/UserJourney/`: LoadRunner (VuGen 2022) Web HTTP/HTML script with one transaction per request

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

Or run JMeter (non-GUI mode):

```
cd jmeter
jmeter -n -t user-journey.jmx -l result.jtl
```

For LoadRunner, open `loadrunner/UserJourney/UserJourney.usr` in VuGen and press F5 (1 user). For the load run, add the script to a Controller scenario with 5 Vusers and run until completion (20 iterations per user).

## Results (27 December 2026)

Load: 5 virtual users for 1 minute, same journey in each tool.

| Metric | k6 | Gatling | JMeter | LoadRunner |
|---|---|---|---|---|
| Requests | 300 | 300 | 295 | 300 |
| Requests per second | 5.0 | 4.9 | 5.1 | 4.8 |
| Failed requests | 0% | 0% | 0% | 0% |
| Average response time | 0.50 ms | 1 ms | 2 ms | 1 to 2 ms |
| p95 response time | 1.02 ms | 2 ms | 2 ms | not reported (p90: 1 to 2 ms) |
| Maximum response time | 7.08 ms | 13 ms | 29 ms | 5 ms |

Pass rules in k6 and Gatling: p95 below 500 ms and failed requests below 1%. The JMeter plan asserts response codes only; its p95 and error rate were checked from the results file against the same limits.

**LoadRunner:** 5 Vusers with 20 iterations each, 1 minute 2 seconds in total. Each of the three transactions passed 100 times with no failures. LoadRunner reports times per transaction, so the table gives the range across the three. It has no pass rule set in the scenario.

**Limitations:** the load tool and the API ran on the same laptop with no network or database, so these numbers show that the scripts work, not how a real system performs. Each tool was run once, and Gatling, JMeter and LoadRunner report whole milliseconds, so the small differences do not show that one tool is faster.

## What I learned

My first runs used a public demo site and had intermittent connection errors (22% failed requests in one 5-user run). Single requests sometimes failed too, so I did not treat it as a load problem. The cause was not confirmed, so I moved to a local API to get repeatable runs.
