package portfolio.chains;

import static io.gatling.javaapi.core.CoreDsl.*;

import io.gatling.javaapi.core.ChainBuilder;
import portfolio.config.Config;
import portfolio.requests.AuthRequests;
import portfolio.requests.OrderRequests;
import portfolio.requests.UserRequests;

/** Each chain stops the user if a step fails, so later steps never run without their data. */
public final class JourneyChains {
    public static final ChainBuilder LOGIN =
            exec(AuthRequests.LOGIN).exitHereIfFailed().pause(Config.THINK_TIME);

    public static final ChainBuilder BROWSE_USERS =
            exec(UserRequests.LIST_USERS).exitHereIfFailed().pause(Config.THINK_TIME)
                    .exec(UserRequests.GET_USER).pause(Config.THINK_TIME);

    public static final ChainBuilder ORDER =
            exec(OrderRequests.CREATE_ORDER).exitHereIfFailed().pause(Config.THINK_TIME)
                    .exec(OrderRequests.GET_ORDER).pause(Config.THINK_TIME);

    private JourneyChains() {}
}
