// Run: k6 run -e PROFILE=load tests/main.js   (smoke, load, stress, spike)
import { SharedArray } from 'k6/data';
import { THRESHOLDS } from '../config/settings.js';
import { PROFILES } from '../config/profiles.js';
import { userJourney } from '../scenarios/userJourney.js';

const users = new SharedArray('users', () =>
  open('../data/users.csv').trim().split(/\r?\n/).slice(1).map((line) => {
    const [username, password] = line.split(',');
    return { username, password };
  }));

const profile = __ENV.PROFILE || 'smoke';
if (!PROFILES[profile]) throw new Error(`Unknown PROFILE "${profile}"`);

export const options = { scenarios: { [profile]: PROFILES[profile] }, thresholds: THRESHOLDS };

export default function () {
  userJourney(users[(__VU - 1) % users.length]);
}
