package praktikum.util;

import io.qameta.allure.Step;
import praktikum.model.User;

import java.util.UUID;

/**
 * Генерация уникальных тестовых данных, чтобы тесты не зависели друг от друга.
 */
public class UserGenerator {

    private UserGenerator() {
    }

    @Step("Сгенерировать уникального пользователя")
    public static User random() {
        String unique = UUID.randomUUID().toString().substring(0, 8);
        return new User("qa-test-" + unique + "@yandex.ru", "password-" + unique, "User-" + unique);
    }

    @Step("Сгенерировать уникальный имейл")
    public static String randomEmail() {
        return "qa-test-" + UUID.randomUUID().toString().substring(0, 8) + "@yandex.ru";
    }
}
