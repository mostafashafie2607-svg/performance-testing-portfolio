package portfolio.requests;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

import io.gatling.javaapi.http.HttpRequestActionBuilder;

public final class AuthRequests {
    public static final HttpRequestActionBuilder LOGIN = http("Login")
            .post("/login")
            .body(ElFileBody("bodies/login.json"))
            .check(status().is(200), jsonPath("$.token").saveAs("token"));

    private AuthRequests() {}
}
