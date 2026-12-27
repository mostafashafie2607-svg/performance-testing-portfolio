# Performance Testing Portfolio

Performance tests for a local demo API: a layered framework in k6 and Gatling, and a basic journey in JMeter and LoadRunner.

**Start here:** [analysis of the order bottleneck](docs/analysis.md), with results before and after the fix. Smoke tests run on every push with GitHub Actions.

## User journeys

**k6 and Gatling (full journey)**

1. `POST /login` with a user from a CSV file, keep the token
2. `GET /users`, pick a random user id from the response
3. `GET /users/{id}`
4. `POST /orders` with the token, keep the order id
5. `GET /orders/{id}` with the token

**JMeter and LoadRunner (basic journey):** `GET /users`, `GET /users/1`, `POST /posts`.

There is a 1 second pause after each request.

## Framework layout

| Layer | k6 (`k6/`) | Gatling (`gatling/src/test/`) |
|---|---|---|
| Settings and load profiles | `config/` | `java/portfolio/config/`, `simulations/` |
| Test data | `data/users.csv` | `resources/data/users.csv` |
| Request bodies | `bodies/` | `resources/bodies/` |
| Requests | `requests/` | `java/portfolio/requests/` |
| Chains and scenarios | `scenarios/` | `java/portfolio/chains/`, `scenarios/` |
| Entry point | `tests/main.js` | `java/portfolio/simulations/` |

## Load profiles

| Profile | Shape | Question it answers |
|---|---|---|
| smoke | 1 user, 30 s | Do the scripts work? |
| load | 20 users, about 3 min | Are response times acceptable at normal load? |
| stress | 40, 80, then 150 users | Where does it stop scaling? |
| spike | 10 to 150 and back | Does it recover after a sudden peak? |

Pass rules: p95 below 500 ms (overall and for Create order) and failed requests below 1%.

The demo API has a deliberate bottleneck: orders pass through a simulated connection pool of 2, each query taking 100 ms. Start it with `POOL_SIZE=10` to compare.

## How to run

```
cd demo-api
python server.py
```

In a second terminal, k6:

```
cd k6
k6 run -e PROFILE=load tests/main.js
```

Or Gatling:

```
cd gatling
mvn gatling:test -Dgatling.simulationClass=portfolio.simulations.LoadSimulation
```

JMeter:

```
cd jmeter
jmeter -n -t user-journey.jmx -l result.jtl
```

LoadRunner: open `loadrunner/UserJourney/UserJourney.usr` in VuGen. For the load run, use a Controller scenario with 5 Vusers, run until completion.

## Results: basic journey, JMeter and LoadRunner (27 December 2026)

Load: 5 virtual users for about 1 minute.

| Metric | JMeter | LoadRunner |
|---|---|---|
| Requests | 295 | 300 |
| Requests per second | 5.1 | 4.8 |
| Failed requests | 0% | 0% |
| Average response time | 2 ms | 1 to 2 ms |
| p95 response time | 2 ms | not reported (p90: 1 to 2 ms) |
| Maximum response time | 29 ms | 5 ms |

The JMeter plan asserts response codes only; its p95 and error rate were checked from the results file. The LoadRunner scenario has no pass rule.

**LoadRunner:** 5 Vusers with 20 iterations each, 1 minute 2 seconds in total. Each of the three transactions passed 100 times with no failures. LoadRunner reports times per transaction, so the table gives the range across the three. It has no pass rule set in the scenario.

**Limitations:** the load tool and the API ran on the same laptop with no network or real database, so these numbers show that the scripts work, not how a real system performs. Each tool was run once.

## What I learned

My first runs used a public demo site and had intermittent connection errors (22% failed requests in one 5-user run). Single requests sometimes failed too, so I did not treat it as a load problem. The cause was not confirmed, so I moved to a local API to get repeatable runs.
