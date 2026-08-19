package praktikum.client;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import praktikum.model.Order;

import static io.restassured.RestAssured.given;

/**
 * Клиент ручек работы с заказами: /api/orders.
 */
public class OrderClient extends BaseClient {

    private static final String ORDERS_PATH = "/api/orders";

    @Step("Создать заказ с авторизацией")
    public ValidatableResponse create(String accessToken, Order order) {
        return given()
                .spec(spec())
                .header("Authorization", accessToken)
                .body(order)
                .when()
                .post(ORDERS_PATH)
                .then();
    }

    @Step("Создать заказ без авторизации")
    public ValidatableResponse createWithoutAuthorization(Order order) {
        return given()
                .spec(spec())
                .body(order)
                .when()
                .post(ORDERS_PATH)
                .then();
    }

    @Step("Получить заказы пользователя с авторизацией")
    public ValidatableResponse getUserOrders(String accessToken) {
        return given()
                .spec(spec())
                .header("Authorization", accessToken)
                .when()
                .get(ORDERS_PATH)
                .then();
    }

    @Step("Получить заказы пользователя без авторизации")
    public ValidatableResponse getUserOrdersWithoutAuthorization() {
        return given()
                .spec(spec())
                .when()
                .get(ORDERS_PATH)
                .then();
    }
}
