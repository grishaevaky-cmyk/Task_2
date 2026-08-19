package praktikum.client;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import praktikum.model.User;
import praktikum.model.UserCredentials;

import static io.restassured.RestAssured.given;

/**
 * Клиент ручек работы с пользователем: /api/auth/*.
 */
public class UserClient extends BaseClient {

    private static final String REGISTER_PATH = "/api/auth/register";
    private static final String LOGIN_PATH = "/api/auth/login";
    private static final String USER_PATH = "/api/auth/user";

    @Step("Создать пользователя")
    public ValidatableResponse create(User user) {
        return given()
                .spec(spec())
                .body(user)
                .when()
                .post(REGISTER_PATH)
                .then();
    }

    @Step("Залогинить пользователя")
    public ValidatableResponse login(UserCredentials credentials) {
        return given()
                .spec(spec())
                .body(credentials)
                .when()
                .post(LOGIN_PATH)
                .then();
    }

    @Step("Изменить данные пользователя с авторизацией")
    public ValidatableResponse update(String accessToken, User user) {
        return given()
                .spec(spec())
                .header("Authorization", accessToken)
                .body(user)
                .when()
                .patch(USER_PATH)
                .then();
    }

    @Step("Изменить данные пользователя без авторизации")
    public ValidatableResponse updateWithoutAuthorization(User user) {
        return given()
                .spec(spec())
                .body(user)
                .when()
                .patch(USER_PATH)
                .then();
    }

    @Step("Получить данные пользователя")
    public ValidatableResponse get(String accessToken) {
        return given()
                .spec(spec())
                .header("Authorization", accessToken)
                .when()
                .get(USER_PATH)
                .then();
    }

    @Step("Удалить пользователя")
    public ValidatableResponse delete(String accessToken) {
        return given()
                .spec(spec())
                .header("Authorization", accessToken)
                .when()
                .delete(USER_PATH)
                .then();
    }
}
