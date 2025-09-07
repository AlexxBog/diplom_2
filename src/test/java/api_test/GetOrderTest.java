package api_test;

import ingredients.IngredientsAPI;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import net.datafaker.Faker;
import order.Order;
import order.OrderAPI;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import client.Client;
import client.ClientAPI;

import java.util.List;

import static constant.responseStatus.UNAUTHORIZED_ACCESS_RESPONSE;
import static org.apache.http.HttpStatus.*;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.junit.Assert.*;

public class GetOrderTest {

    private final Faker faker = new Faker();
    private OrderAPI orderAPI = new OrderAPI();
    private ClientAPI clientAPI = new ClientAPI();
    private IngredientsAPI ingredientsAPI = new IngredientsAPI();
    private Order order;
    private Client client;
    private String accessToken;

    @Before
    public void setUp() {
        client = new Client(
                faker.internet().emailAddress(),
                faker.name().fullName(),
                faker.internet().password(8, 12)
        );
        clientAPI.executeAccountRegistration(client);
        order = new Order();
        accessToken = clientAPI.performAuthentication(client)
                .then()
                .statusCode(SC_OK)
                .extract()
                .path("accessToken");
    }

    private void setIngredientsList() {
        List<String> ingredients = ingredientsAPI.getIngredientsListRequest()
                .then()
                .statusCode(SC_OK)
                .extract()
                .path("data._id");
        List<String> ingredientsList = order.getIngredients();
        ingredientsList.add(ingredients.get(1));
        ingredientsList.add(ingredients.get(3));
        ingredientsList.add(ingredients.get(5));
    }

    @Test
    @DisplayName("Retrieve transaction history for authenticated account")
    @Description("Verify successful retrieval of transaction history for authenticated account holder")
    public void getOrderByAuthorizedClientTest() {
        setIngredientsList();
        orderAPI.executeTransactionCreation(accessToken, order);

        Response getOrdersResponse = orderAPI.retrieveTransactionHistory(accessToken);
        getOrdersResponse.then().statusCode(SC_OK);
        boolean isSuccess = getOrdersResponse.then().extract().path("success");
        assertTrue(isSuccess);
    }

    @Test
    @DisplayName("Attempt transaction history retrieval without authentication")
    @Description("Verify authorization requirement for transaction history access")
    public void getOrderByUnauthorizedClientTest() {
        setIngredientsList();
        Response getOrdersResponse = orderAPI.retrieveTransactionHistory("");
        getOrdersResponse.then()
                .statusCode(SC_UNAUTHORIZED)
                .body(equalTo(UNAUTHORIZED_ACCESS_RESPONSE));
        boolean isSuccess = getOrdersResponse.then().extract().path("success");
        assertFalse(isSuccess);
    }

    @After
    public void tearDown() {
        clientAPI.executeAccountRemoval(client);
    }
}
