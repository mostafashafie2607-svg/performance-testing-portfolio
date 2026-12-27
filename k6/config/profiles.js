// Same user numbers and timings as the Gatling simulations.
const ramp = (stages) => ({ executor: 'ramping-vus', startVUs: 0, stages, gracefulRampDown: '30s' });

export const PROFILES = {
  smoke: { executor: 'constant-vus', vus: 1, duration: '30s' },
  load: ramp([
    { duration: '30s', target: 20 },
    { duration: '2m', target: 20 },
    { duration: '10s', target: 0 },
  ]),
  stress: ramp([
    { duration: '20s', target: 40 }, { duration: '30s', target: 40 },
    { duration: '20s', target: 80 }, { duration: '30s', target: 80 },
    { duration: '20s', target: 150 }, { duration: '30s', target: 150 },
    { duration: '10s', target: 0 },
  ]),
  spike: ramp([
    { duration: '10s', target: 10 }, { duration: '30s', target: 10 },
    { duration: '5s', target: 150 }, { duration: '30s', target: 150 },
    { duration: '5s', target: 10 }, { duration: '60s', target: 10 },
  ]),
};
