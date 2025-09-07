package ingredients;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import url.Url;

import static io.restassured.RestAssured.given;

public class IngredientsAPI extends Url {

    private final static String GET_INGREDIENTS_PATH = "/api/ingredients";

    @Step("Get available ingredients list")
    public Response getIngredientsListRequest() {
        setUrl();
        return given()
                .get(GET_INGREDIENTS_PATH);
    }
}
