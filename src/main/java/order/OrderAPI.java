package order;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import url.Url;

import static io.restassured.RestAssured.given;

public class OrderAPI extends Url {

    private final static String RETRIEVE_TRANSACTIONS_URI = "/api/orders";
    private final static String INITIATE_TRANSACTION_URI = "/api/orders";

    @Step("Execute new transaction creation procedure")
    public Response executeTransactionCreation(String accessToken, Order order) {
        setUrl();
        return given()
                .header("Authorization", accessToken)
                .header("Content-type", "application/json")
                .body(order)
                .when()
                .post(INITIATE_TRANSACTION_URI);
    }

    @Step("Retrieve customer transaction history")
    public Response retrieveTransactionHistory(String accessToken) {
        setUrl();
        return given()
                .header("Authorization", accessToken)
                .when()
                .get(RETRIEVE_TRANSACTIONS_URI);
    }



}
