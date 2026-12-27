package portfolio.requests;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

import io.gatling.javaapi.http.HttpRequestActionBuilder;

public final class UserRequests {
    public static final HttpRequestActionBuilder LIST_USERS = http("List users")
            .get("/users")
            .check(status().is(200), jsonPath("$[*].id").findRandom().saveAs("userId"));

    public static final HttpRequestActionBuilder GET_USER = http("Get user")
            .get("/users/#{userId}")
            .check(status().is(200));

    private UserRequests() {}
}
