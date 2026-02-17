package framework.api;

import framework.core.Config;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.specification.RequestSpecification;

public class ApiSpecs {

    public static RequestSpecification getRequestSpec() {
        return new RequestSpecBuilder()
                .setBaseUri(Config.get("api.baseUrl"))
                .addHeader("Content-Type", Config.get("api.contentType"))
                .addHeader("User-Agent", "Mozilla/5.0")
                .build();
    }
}
