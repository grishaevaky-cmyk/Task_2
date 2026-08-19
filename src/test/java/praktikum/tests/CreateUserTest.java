package praktikum.tests;

import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.ValidatableResponse;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import praktikum.client.UserClient;
import praktikum.model.User;
import praktikum.util.UserGenerator;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.startsWith;

/**
 * Тесты ручки создания пользователя: POST /api/auth/register.
 */
public class CreateUserTest {

    private UserClient userClient;
    private User user;
    private String accessToken;

    @Before
    public void setUp() {
        userClient = new UserClient();
        user = UserGenerator.random();
        accessToken = null;
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            userClient.delete(accessToken).assertThat().statusCode(202);
        }
    }

    @Test
    @DisplayName("Уникального пользователя можно создать")
    @Description("POST /api/auth/register с уникальными данными возвращает 200 и данные пользователя с токенами")
    public void uniqueUserCanBeCreated() {
        ValidatableResponse response = userClient.create(user);

        response.assertThat()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.email", equalTo(user.getEmail()))
                .body("user.name", equalTo(user.getName()))
                .body("accessToken", startsWith("Bearer "))
                .body("refreshToken", notNullValue());

        accessToken = response.extract().path("accessToken");
    }

    @Test
    @DisplayName("Нельзя создать пользователя, который уже зарегистрирован")
    @Description("Повторный POST /api/auth/register с теми же данными возвращает 403 и сообщение User already exists")
    public void userCannotBeCreatedTwice() {
        accessToken = userClient.create(user).extract().path("accessToken");

        userClient.create(user)
                .assertThat()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("User already exists"));
    }

    @Test
    @DisplayName("Нельзя создать пользователя без имейла")
    @Description("POST /api/auth/register без поля email возвращает 403 и сообщение об обязательных полях")
    public void userCannotBeCreatedWithoutEmail() {
        user.setEmail(null);

        userClient.create(user)
                .assertThat()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }

    @Test
    @DisplayName("Нельзя создать пользователя без пароля")
    @Description("POST /api/auth/register без поля password возвращает 403 и сообщение об обязательных полях")
    public void userCannotBeCreatedWithoutPassword() {
        user.setPassword(null);

        userClient.create(user)
                .assertThat()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }

    @Test
    @DisplayName("Нельзя создать пользователя без имени")
    @Description("POST /api/auth/register без поля name возвращает 403 и сообщение об обязательных полях")
    public void userCannotBeCreatedWithoutName() {
        user.setName(null);

        userClient.create(user)
                .assertThat()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }
}
