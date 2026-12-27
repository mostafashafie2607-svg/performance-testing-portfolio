# Analysis: order bottleneck (27 December 2026)

## Summary

With a pool of 2, order creation breaks the p95 limit of 500 ms in the stress and spike tests. With a pool of 10, the same tests pass. No request failed in any run, so the problem shows only in response time.

The bottleneck was built into the demo API on purpose, to practise finding it and retesting after a fix.

## Results (k6 on GitHub Actions, one run each)

| Test | Pool | Requests | Req/s | Failed | Avg | p95 | Max | Create order p95 | p95 below 500 ms |
|---|---|---|---|---|---|---|---|---|---|
| Load | 2 | 2780 | 16.9 | 0% | 21 ms | 101 ms | 102 ms | 101 ms | Pass |
| Load | 10 | 2780 | 16.9 | 0% | 20 ms | 100 ms | 102 ms | 101 ms | Pass |
| Stress | 2 | 11000 | 66.8 | 0% | 203 ms | 2505 ms | 4914 ms | 2508 ms | **Fail** |
| Stress | 10 | 12845 | 77.9 | 0% | 20 ms | 101 ms | 103 ms | 101 ms | Pass |
| Spike | 2 | 4970 | 34.3 | 0% | 372 ms | 2507 ms | 4913 ms | 2509 ms | **Fail** |
| Spike | 10 | 6500 | 44.8 | 0% | 21 ms | 101 ms | 103 ms | 101 ms | Pass |

## Cause

Each order holds one pool connection for 100 ms, so a pool of 2 can create at most 20 orders per second. When users ask for more than that, orders wait in a queue. The wait adds to the response time, and each user takes longer to finish a journey, which lowers total throughput.

At normal load (20 users) the demand is far below 20 orders per second, so both pool sizes behave the same. A load test alone would have missed this problem.

## Fix and retest

Raising the pool from 2 to 10 brought stress p95 from 2505 ms to 101 ms. Requests completed went from 11000 to 12845. The remaining 100 ms is the simulated query time itself.

## Limits of this analysis

- The API, the pool and the query are simulated, and load generator and API share one machine.
- Each test ran once.
- The figures cover each whole run, so they do not show how fast response times recovered after the spike. A time series view is the next step.
- On a real system, the pool size would be confirmed with server metrics (pool wait time, active connections, database CPU) before changing it.

## Reproduce

Run the **Load, stress and spike tests** workflow in the Actions tab. Each job saves an HTML report as an artifact.
