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

/**
 * Тесты ручки изменения данных пользователя: PATCH /api/auth/user.
 */
public class UpdateUserTest {

    private static final String NOT_AUTHORISED_MESSAGE = "You should be authorised";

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
    @DisplayName("Имейл можно изменить с авторизацией")
    @Description("PATCH /api/auth/user с токеном меняет имейл и возвращает 200 с обновлённым пользователем")
    public void emailCanBeChangedWithAuthorization() {
        User update = new User();
        update.setEmail(UserGenerator.randomEmail());

        userClient.update(accessToken, update)
                .assertThat()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.email", equalTo(update.getEmail()))
                .body("user.name", equalTo(user.getName()));

        userClient.get(accessToken)
                .assertThat()
                .statusCode(200)
                .body("user.email", equalTo(update.getEmail()));
    }

    @Test
    @DisplayName("Имя можно изменить с авторизацией")
    @Description("PATCH /api/auth/user с токеном меняет имя и возвращает 200 с обновлённым пользователем")
    public void nameCanBeChangedWithAuthorization() {
        User update = new User();
        update.setName("Updated-" + user.getName());

        userClient.update(accessToken, update)
                .assertThat()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.name", equalTo(update.getName()))
                .body("user.email", equalTo(user.getEmail()));

        userClient.get(accessToken)
                .assertThat()
                .statusCode(200)
                .body("user.name", equalTo(update.getName()));
    }

    @Test
    @DisplayName("Пароль можно изменить с авторизацией")
    @Description("PATCH /api/auth/user с токеном меняет пароль: логин проходит с новым паролем")
    public void passwordCanBeChangedWithAuthorization() {
        User update = new User();
        update.setPassword("updated-" + user.getPassword());

        userClient.update(accessToken, update)
                .assertThat()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.email", equalTo(user.getEmail()));

        userClient.login(new UserCredentials(user.getEmail(), update.getPassword()))
                .assertThat()
                .statusCode(200)
                .body("success", equalTo(true));
    }

    @Test
    @DisplayName("Имейл нельзя изменить без авторизации")
    @Description("PATCH /api/auth/user без токена возвращает 401 и сообщение You should be authorised")
    public void emailCannotBeChangedWithoutAuthorization() {
        User update = new User();
        update.setEmail(UserGenerator.randomEmail());

        userClient.updateWithoutAuthorization(update)
                .assertThat()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo(NOT_AUTHORISED_MESSAGE));

        userClient.get(accessToken)
                .assertThat()
                .statusCode(200)
                .body("user.email", equalTo(user.getEmail()));
    }

    @Test
    @DisplayName("Имя нельзя изменить без авторизации")
    @Description("PATCH /api/auth/user без токена возвращает 401 и сообщение You should be authorised")
    public void nameCannotBeChangedWithoutAuthorization() {
        User update = new User();
        update.setName("Updated-" + user.getName());

        userClient.updateWithoutAuthorization(update)
                .assertThat()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo(NOT_AUTHORISED_MESSAGE));

        userClient.get(accessToken)
                .assertThat()
                .statusCode(200)
                .body("user.name", equalTo(user.getName()));
    }

    @Test
    @DisplayName("Пароль нельзя изменить без авторизации")
    @Description("PATCH /api/auth/user без токена возвращает 401, старый пароль продолжает работать")
    public void passwordCannotBeChangedWithoutAuthorization() {
        User update = new User();
        update.setPassword("updated-" + user.getPassword());

        userClient.updateWithoutAuthorization(update)
                .assertThat()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo(NOT_AUTHORISED_MESSAGE));

        userClient.login(UserCredentials.from(user))
                .assertThat()
                .statusCode(200)
                .body("success", equalTo(true));
    }
}
