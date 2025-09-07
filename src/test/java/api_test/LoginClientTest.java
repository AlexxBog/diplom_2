package api_test;

import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import net.datafaker.Faker;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import client.Client;
import client.ClientAPI;

import static constant.responseStatus.INVALID_CREDENTIALS_RESPONSE;
import static org.apache.http.HttpStatus.*;
import static org.hamcrest.CoreMatchers.equalTo;

public class LoginClientTest {

    private final Faker faker = new Faker();
    private ClientAPI clientAPI = new ClientAPI();
    private Client client;
    private String correctPassword;

    @Before
    public void createClient() {
        correctPassword = faker.internet().password(8, 12);
        client = new Client(
                faker.internet().emailAddress(),
                faker.name().fullName(),
                correctPassword
        );
        clientAPI.executeAccountRegistration(client);
    }

    @Test
    @DisplayName("Successful account authentication")
    @Description("Verify successful authentication with valid account credentials")
    public void loginClientSuccessfulTest() {
        clientAPI.performAuthentication(client)
                .then()
                .statusCode(SC_OK)
                .extract()
                .path("success", String.valueOf(equalTo("true")));
    }

    @Test
    @DisplayName("Authentication attempt with incorrect email")
    @Description("Verify authentication failure with invalid email address")
    public void loginClientWrongEmailTest() {
        Client incorrectEmail = new Client(
                "wrong_" + client.getEmail(),
                client.getName(),
                correctPassword
        );
        clientAPI.performAuthentication(incorrectEmail)
                .then()
                .statusCode(SC_UNAUTHORIZED)
                .body(equalTo(INVALID_CREDENTIALS_RESPONSE));
    }

    @Test
    @DisplayName("Authentication attempt with incorrect password")
    @Description("Verify authentication failure with invalid password")
    public void loginClientWrongPasswordTest() {
        Client incorrectPassword = new Client(
                client.getEmail(),
                client.getName(),
                "wrong_" + correctPassword
        );
        clientAPI.performAuthentication(incorrectPassword)
                .then()
                .statusCode(SC_UNAUTHORIZED)
                .body(equalTo(INVALID_CREDENTIALS_RESPONSE));
    }

    @After
    public void deleteUser() {
        clientAPI.executeAccountRemoval(client);
    }
}
