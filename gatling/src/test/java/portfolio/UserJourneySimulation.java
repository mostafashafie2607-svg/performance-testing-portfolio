package portfolio;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

import io.gatling.javaapi.core.ScenarioBuilder;
import io.gatling.javaapi.core.Simulation;
import io.gatling.javaapi.http.HttpProtocolBuilder;
import java.time.Duration;

/** Same journey and load as the k6 script: 5 users for 1 minute. */
public class UserJourneySimulation extends Simulation {

    private final HttpProtocolBuilder protocol = http
            .baseUrl(System.getProperty("baseUrl", "http://127.0.0.1:8000"))
            .contentTypeHeader("application/json");

    private final ScenarioBuilder journey = scenario("User journey")
            .during(Duration.ofMinutes(1)).on(
                    exec(http("List users").get("/users").check(status().is(200)))
                            .pause(Duration.ofSeconds(1))
                            .exec(http("Get user").get("/users/1").check(status().is(200)))
                            .pause(Duration.ofSeconds(1))
                            .exec(http("Create post").post("/posts")
                                    .body(StringBody("{\"title\":\"test\",\"body\":\"hello\",\"userId\":1}"))
                                    .check(status().is(201)))
                            .pause(Duration.ofSeconds(1)));

    {
        setUp(journey.injectOpen(atOnceUsers(5)))
                .protocols(protocol)
                .assertions(
                        global().responseTime().percentile(95.0).lt(500),
                        global().failedRequests().percent().lt(1.0));
    }
}
