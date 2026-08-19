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

import java.util.List;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;

/**
 * Тесты ручки получения заказов конкретного пользователя: GET /api/orders.
 */
public class GetUserOrdersTest {

    private UserClient userClient;
    private OrderClient orderClient;
    private String accessToken;
    private Integer orderNumber;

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

        List<String> ingredients = new IngredientClient().getIngredientIds(2);
        orderNumber = orderClient.create(accessToken, new Order(ingredients))
                .assertThat()
                .statusCode(200)
                .extract()
                .path("order.number");
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            userClient.delete(accessToken).assertThat().statusCode(202);
        }
    }

    @Test
    @DisplayName("Авторизованный пользователь получает свои заказы")
    @Description("GET /api/orders с токеном возвращает 200 и список заказов пользователя с созданным заказом")
    public void authorizedUserCanGetOwnOrders() {
        orderClient.getUserOrders(accessToken)
                .assertThat()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("orders", hasSize(1))
                .body("orders.number", hasItem(orderNumber))
                .body("total", notNullValue())
                .body("totalToday", notNullValue());
    }

    @Test
    @DisplayName("Неавторизованный пользователь не получает заказы")
    @Description("GET /api/orders без токена возвращает 401 и сообщение You should be authorised")
    public void unauthorizedUserCannotGetOrders() {
        orderClient.getUserOrdersWithoutAuthorization()
                .assertThat()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("You should be authorised"));
    }
}
