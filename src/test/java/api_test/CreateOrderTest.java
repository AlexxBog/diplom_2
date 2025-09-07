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

import static constant.responseStatus.*;
import static org.apache.http.HttpStatus.*;
import static org.junit.Assert.*;

public class CreateOrderTest {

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
        ingredientsList.add(ingredients.get(0));
        ingredientsList.add(ingredients.get(2));
        ingredientsList.add(ingredients.get(4));
        ingredientsList.add(ingredients.get(6));
        ingredientsList.add(ingredients.get(8));
    }

    @Test
    @DisplayName("Process transaction with valid components for authenticated user")
    @Description("Verify successful transaction processing for authenticated user with valid component selection")
    public void executeSuccessfulTransactionProcessing() {
        setIngredientsList();
        Response response = orderAPI.executeTransactionCreation(accessToken, order);

        boolean orderResponse = response
                .then()
                .statusCode(SC_OK)
                .extract()
                .path("success");

        int orderNumber = response
                .then()
                .extract()
                .path("order.number");

        assertTrue(orderResponse);
        assertNotNull(orderNumber);
    }

    @Test
    @DisplayName("Process transaction with valid components for unauthenticated user")
    @Description("Verify transaction processing for unauthenticated user with valid component selection")
    public void attemptTransactionWithoutAuthentication() {
        setIngredientsList();
        Response response = orderAPI.executeTransactionCreation("", order);

        boolean orderResponse = response
                .then()
                .statusCode(SC_OK)
                .extract()
                .path("success");

        int orderNumber = response
                .then()
                .extract()
                .path("order.number");

        assertTrue(orderResponse);
        assertNotNull(orderNumber);
    }

    @Test
    @DisplayName("Attempt transaction processing without component selection")
    @Description("Verify transaction failure when no components are selected")
    public void attemptTransactionWithoutComponents() {
        Response response = orderAPI.executeTransactionCreation(accessToken, order);

        boolean orderResponse = response
                .then()
                .statusCode(SC_BAD_REQUEST)
                .extract()
                .path("success");

        String message = response
                .then()
                .extract()
                .path("message");

        assertFalse(orderResponse);
        assertEquals(EMPTY_ORDER_VALIDATION_MESSAGE, message);
    }

    @Test
    @DisplayName("Attempt transaction processing with invalid components")
    @Description("Verify transaction failure when invalid component identifiers are provided")
    public void attemptTransactionWithInvalidComponents() {
        List<String> ingredients = ingredientsAPI.getIngredientsListRequest()
                .then()
                .statusCode(SC_OK)
                .extract()
                .path("data._id");
        List<String> ingredientsList = order.getIngredients();
        ingredientsList.add(ingredients.get(0).replaceAll("0", "X"));
        ingredientsList.add(ingredients.get(1).replaceAll("f", "X"));

        orderAPI.executeTransactionCreation(accessToken, order)
                .then()
                .statusCode(SC_INTERNAL_SERVER_ERROR);
    }

    @After
    public void tearDown() {
        clientAPI.executeAccountRemoval(client);
    }
}
