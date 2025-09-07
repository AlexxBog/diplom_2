package api_test;

import io.qameta.allure.junit4.DisplayName;
import net.datafaker.Faker;
import org.junit.After;
import org.junit.Test;
import client.Client;
import client.ClientAPI;

import static constant.responseStatus.MISSING_REQUIRED_FIELDS_RESPONSE;
import static constant.responseStatus.ACCOUNT_ALREADY_EXISTS_RESPONSE;
import static org.apache.http.HttpStatus.*;
import static org.hamcrest.CoreMatchers.equalTo;

public class CreateClientTest {

    private final Faker faker = new Faker();
    private ClientAPI clientAPI = new ClientAPI();
    private Client client;
    private Client accountWithoutPassword;
    private Client accountWithoutEmail;
    private Client accountWithoutName;

    @Test
    @DisplayName("Successful account registration scenario")
    public void executeSuccessfulAccountRegistration() {
        client = new Client(
                faker.internet().emailAddress(),
                faker.name().fullName(),
                faker.internet().password(8, 12)
        );

        clientAPI.executeAccountRegistration(client).then()
                .assertThat().statusCode(SC_OK)
                .extract()
                .path("success", String.valueOf(equalTo("true")));
    }

    @Test
    @DisplayName("Duplicate account registration attempt")
    public void attemptDuplicateAccountRegistration() {
        client = new Client(
                faker.internet().emailAddress(),
                faker.name().fullName(),
                faker.internet().password(8, 12)
        );

        clientAPI.executeAccountRegistration(client).then()
                .assertThat().statusCode(SC_OK);
        clientAPI.executeAccountRegistration(client).then()
                .assertThat().statusCode(SC_FORBIDDEN)
                .and()
                .body(equalTo(ACCOUNT_ALREADY_EXISTS_RESPONSE));
    }

    @Test
    @DisplayName("Account registration with missing email field")
    public void attemptRegistrationWithoutEmail() {
        accountWithoutEmail = new Client(
                "",
                faker.name().fullName(),
                faker.internet().password(8, 12)
        );

        clientAPI.executeAccountRegistration(accountWithoutEmail).then()
                .assertThat().statusCode(SC_FORBIDDEN)
                .and()
                .body(equalTo(MISSING_REQUIRED_FIELDS_RESPONSE));
    }

    @Test
    @DisplayName("Account registration with missing password field")
    public void attemptRegistrationWithoutPassword() {
        accountWithoutPassword = new Client(
                faker.internet().emailAddress(),
                faker.name().fullName(),
                ""
        );

        clientAPI.executeAccountRegistration(accountWithoutPassword).then()
                .assertThat().statusCode(SC_FORBIDDEN)
                .and()
                .body(equalTo(MISSING_REQUIRED_FIELDS_RESPONSE));
    }

    @Test
    @DisplayName("Account registration with missing name field")
    public void attemptRegistrationWithoutName() {
        accountWithoutName = new Client(
                faker.internet().emailAddress(),
                "",
                faker.internet().password(8, 12)
        );

        clientAPI.executeAccountRegistration(accountWithoutName).then()
                .assertThat().statusCode(SC_FORBIDDEN)
                .and()
                .body(equalTo(MISSING_REQUIRED_FIELDS_RESPONSE));
    }

    @After
    public void deleteClient() {
        try {
            if (client != null && client.getEmail() != null && !client.getEmail().isEmpty()
                    && client.getPassword() != null && !client.getPassword().isEmpty()) {
                String accessToken = clientAPI.performAuthentication(client)
                        .then()
                        .extract()
                        .path("accessToken");

                if (accessToken != null) {
                    clientAPI.executeAccountRemoval(accessToken);
                }
            }
        } catch (Exception e) {
            System.out.println("Failed to delete client: " + e.getMessage());
        }
    }
}
