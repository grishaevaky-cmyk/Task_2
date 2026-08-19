package praktikum.client;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;

import java.util.List;

import static io.restassured.RestAssured.given;

/**
 * Клиент ручки получения ингредиентов: /api/ingredients.
 * Нужен, чтобы брать актуальные хеши ингредиентов для заказов.
 */
public class IngredientClient extends BaseClient {

    private static final String INGREDIENTS_PATH = "/api/ingredients";

    @Step("Получить список ингредиентов")
    public ValidatableResponse getAll() {
        return given()
                .spec(spec())
                .when()
                .get(INGREDIENTS_PATH)
                .then();
    }

    @Step("Получить хеши первых {count} ингредиентов")
    public List<String> getIngredientIds(int count) {
        List<String> ids = getAll()
                .statusCode(200)
                .extract()
                .path("data._id");
        return ids.subList(0, Math.min(count, ids.size()));
    }
}
