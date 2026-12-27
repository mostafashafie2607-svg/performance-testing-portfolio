package portfolio.scenarios;

import static io.gatling.javaapi.core.CoreDsl.*;

import io.gatling.javaapi.core.ScenarioBuilder;
import portfolio.chains.JourneyChains;

public final class Scenarios {
    public static final ScenarioBuilder USER_JOURNEY = scenario("User journey")
            .feed(csv("data/users.csv").circular())
            .exec(JourneyChains.LOGIN, JourneyChains.BROWSE_USERS, JourneyChains.ORDER);

    private Scenarios() {}
}
