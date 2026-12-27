package portfolio.simulations;

import static io.gatling.javaapi.core.CoreDsl.*;

import io.gatling.javaapi.core.ClosedInjectionStep;
import io.gatling.javaapi.core.Simulation;
import java.time.Duration;
import portfolio.config.Config;
import portfolio.scenarios.Scenarios;

/** Shared setup and pass rules. Each subclass only describes its load shape. */
abstract class BaseSimulation extends Simulation {

    protected void run(ClosedInjectionStep... steps) {
        setUp(Scenarios.USER_JOURNEY.injectClosed(steps))
                .protocols(Config.PROTOCOL)
                .assertions(
                        global().responseTime().percentile(95.0).lt(500),
                        details("Create order").responseTime().percentile(95.0).lt(500),
                        global().failedRequests().percent().lt(1.0));
    }

    protected static ClosedInjectionStep ramp(int from, int to, int seconds) {
        return rampConcurrentUsers(from).to(to).during(Duration.ofSeconds(seconds));
    }

    protected static ClosedInjectionStep hold(int users, int seconds) {
        return constantConcurrentUsers(users).during(Duration.ofSeconds(seconds));
    }
}
