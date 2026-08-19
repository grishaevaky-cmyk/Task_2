package praktikum.client;

import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

/**
 * Общая спецификация запросов ко всем ручкам Stellar Burgers.
 */
public abstract class BaseClient {

    protected static final String BASE_URL = "https://stellarburgers.education-services.ru";

    protected RequestSpecification spec() {
        return new RequestSpecBuilder()
                .setBaseUri(BASE_URL)
                .setContentType(ContentType.JSON)
                .addFilter(new AllureRestAssured())
                .build();
    }
}
