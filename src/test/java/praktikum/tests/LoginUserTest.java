package praktikum.tests;

import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import praktikum.client.UserClient;
import praktikum.model.User;
import praktikum.model.UserCredentials;
import praktikum.util.UserGenerator;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.startsWith;

/**
 * Тесты ручки логина пользователя: POST /api/auth/login.
 */
public class LoginUserTest {

    private UserClient userClient;
    private User user;
    private String accessToken;

    @Before
    public void setUp() {
        userClient = new UserClient();
        user = UserGenerator.random();
        accessToken = userClient.create(user)
                .assertThat()
                .statusCode(200)
                .extract()
                .path("accessToken");
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            userClient.delete(accessToken).assertThat().statusCode(202);
        }
    }

    @Test
    @DisplayName("Существующий пользователь может залогиниться")
    @Description("POST /api/auth/login с валидными данными возвращает 200, токены и данные пользователя")
    public void existingUserCanLogin() {
        userClient.login(UserCredentials.from(user))
                .assertThat()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.email", equalTo(user.getEmail()))
                .body("user.name", equalTo(user.getName()))
                .body("accessToken", startsWith("Bearer "))
                .body("refreshToken", notNullValue());
    }

    @Test
    @DisplayName("Нельзя залогиниться с неверным логином и паролем")
    @Description("POST /api/auth/login с несуществующим имейлом и неверным паролем возвращает 401")
    public void userCannotLoginWithWrongEmailAndPassword() {
        UserCredentials wrongCredentials =
                new UserCredentials(UserGenerator.randomEmail(), "wrong-" + user.getPassword());

        userClient.login(wrongCredentials)
                .assertThat()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("email or password are incorrect"));
    }

    @Test
    @DisplayName("Нельзя залогиниться с неверным логином")
    @Description("POST /api/auth/login с несуществующим имейлом и верным паролем возвращает 401")
    public void userCannotLoginWithWrongEmail() {
        UserCredentials wrongCredentials =
                new UserCredentials(UserGenerator.randomEmail(), user.getPassword());

        userClient.login(wrongCredentials)
                .assertThat()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("email or password are incorrect"));
    }

    @Test
    @DisplayName("Нельзя залогиниться с неверным паролем")
    @Description("POST /api/auth/login с верным имейлом и неверным паролем возвращает 401")
    public void userCannotLoginWithWrongPassword() {
        UserCredentials wrongCredentials =
                new UserCredentials(user.getEmail(), "wrong-" + user.getPassword());

        userClient.login(wrongCredentials)
                .assertThat()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("email or password are incorrect"));
    }
}
