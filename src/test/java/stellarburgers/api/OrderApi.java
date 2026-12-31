package stellarburgers.api;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import stellarburgers.models.Order;

import java.util.List;

import static io.restassured.RestAssured.given;

public class OrderApi extends BaseApi {

    @Step("Создание заказа без авторизации")
    public Response createOrder(Order order) {
        return given()
                .spec(getBaseSpec())
                .body(order)
                .when()
                .post("/orders");
    }

    @Step("Создание заказа с авторизацией")
    public Response createOrderWithAuth(Order order, String accessToken) {
        return given()
                .spec(getBaseSpec())
                .header("Authorization", accessToken)
                .body(order)
                .when()
                .post("/orders");
    }

    @Step("Получение валидных ID ингредиентов")
    public List<String> getValidIngredientIds() {
        return given()
                .spec(getBaseSpec())
                .when()
                .get("/ingredients")
                .then()
                .statusCode(200)
                .extract()
                .jsonPath()
                .getList("data._id", String.class);
    }
}