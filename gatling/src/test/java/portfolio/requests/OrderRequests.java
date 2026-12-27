package portfolio.requests;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

import io.gatling.javaapi.http.HttpRequestActionBuilder;

public final class OrderRequests {
    public static final HttpRequestActionBuilder CREATE_ORDER = http("Create order")
            .post("/orders")
            .header("Authorization", "Bearer #{token}")
            .body(ElFileBody("bodies/create-order.json"))
            .check(status().is(201), jsonPath("$.id").saveAs("orderId"));

    public static final HttpRequestActionBuilder GET_ORDER = http("Get order")
            .get("/orders/#{orderId}")
            .header("Authorization", "Bearer #{token}")
            .check(status().is(200));

    private OrderRequests() {}
}
