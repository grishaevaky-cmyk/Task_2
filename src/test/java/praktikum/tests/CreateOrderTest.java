package praktikum.tests;

import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import praktikum.client.IngredientClient;
import praktikum.client.OrderClient;
import praktikum.client.UserClient;
import praktikum.model.Order;
import praktikum.model.User;
import praktikum.util.UserGenerator;

import java.util.Collections;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.not;

/**
 * Тесты ручки создания заказа: POST /api/orders.
 */
public class CreateOrderTest {

    private UserClient userClient;
    private OrderClient orderClient;
    private String accessToken;
    private List<String> ingredients;

    @Before
    public void setUp() {
        userClient = new UserClient();
        orderClient = new OrderClient();
        User user = UserGenerator.random();
        accessToken = userClient.create(user)
                .assertThat()
                .statusCode(200)
                .extract()
                .path("accessToken");
        ingredients = new IngredientClient().getIngredientIds(2);
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            userClient.delete(accessToken).assertThat().statusCode(202);
        }
    }

    @Test
    @DisplayName("Заказ можно создать с авторизацией и ингредиентами")
    @Description("POST /api/orders с токеном и валидными хешами ингредиентов возвращает 200 и номер заказа")
    public void orderCanBeCreatedWithAuthorizationAndIngredients() {
        orderClient.create(accessToken, new Order(ingredients))
                .assertThat()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("name", not(equalTo("")))
                .body("order.number", greaterThan(0));
    }

    @Test
    @DisplayName("Заказ создаётся без авторизации")
    @Description("POST /api/orders без токена возвращает 200 и номер заказа. "
            + "Это расхождение с документацией: она заявляет, что заказы могут делать только авторизованные пользователи")
    public void orderIsCreatedWithoutAuthorization() {
        orderClient.createWithoutAuthorization(new Order(ingredients))
                .assertThat()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("name", not(equalTo("")))
                .body("order.number", greaterThan(0));
    }

    @Test
    @DisplayName("Нельзя создать заказ без ингредиентов")
    @Description("POST /api/orders с пустым списком ингредиентов возвращает 400 и сообщение Ingredient ids must be provided")
    public void orderCannotBeCreatedWithoutIngredients() {
        orderClient.create(accessToken, new Order(Collections.emptyList()))
                .assertThat()
                .statusCode(400)
                .body("success", equalTo(false))
                .body("message", equalTo("Ingredient ids must be provided"));
    }

    @Test
    @DisplayName("Нельзя создать заказ с неверным хешем ингредиентов")
    @Description("POST /api/orders с невалидным хешем ингредиента возвращает 500 Internal Server Error")
    public void orderCannotBeCreatedWithInvalidIngredientHash() {
        String responseBody = orderClient
                .create(accessToken, new Order(Collections.singletonList("invalid-ingredient-hash")))
                .assertThat()
                .statusCode(500)
                .extract()
                .body()
                .asString();

        assertThat("В теле ответа должна быть ошибка Internal Server Error",
                responseBody, containsString("Internal Server Error"));
    }
}
