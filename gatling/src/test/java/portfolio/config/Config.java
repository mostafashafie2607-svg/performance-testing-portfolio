package portfolio.config;

import static io.gatling.javaapi.http.HttpDsl.http;

import io.gatling.javaapi.http.HttpProtocolBuilder;
import java.time.Duration;

public final class Config {
    public static final Duration THINK_TIME = Duration.ofSeconds(1);

    public static final HttpProtocolBuilder PROTOCOL = http
            .baseUrl(System.getProperty("baseUrl", "http://127.0.0.1:8000"))
            .contentTypeHeader("application/json");

    private Config() {}
}
