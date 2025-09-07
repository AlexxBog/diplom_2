package api_test;

import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import net.datafaker.Faker;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import client.Client;
import client.ClientAPI;

import static constant.responseStatus.UNAUTHORIZED_ACCESS_RESPONSE;
import static org.apache.http.HttpStatus.*;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.junit.Assert.assertEquals;

public class UpdateClientTest {

    private final Faker faker = new Faker();
    private ClientAPI clientAPI = new ClientAPI();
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
        accessToken = clientAPI.performAuthentication(client)
                .then()
                .statusCode(SC_OK)
                .extract()
                .path("accessToken");
    }

    @Test
    @DisplayName("Update account email address with authentication")
    @Description("Verify successful email address modification for authenticated account")
    public void executeEmailAddressUpdate() {
        String newEmail = faker.internet().emailAddress();
        Client clientNewEmail = new Client(newEmail, client.getName(), client.getPassword());

        Response dataChanged = clientAPI.performAccountUpdate(accessToken, clientNewEmail);
        String newEmailResponse = dataChanged.then().extract().path("user.email");
        assertEquals(newEmail, newEmailResponse);
    }

    @Test
    @DisplayName("Update account name with authentication")
    @Description("Verify successful name modification for authenticated account")
    public void executeAccountNameUpdate() {
        String newName = faker.name().fullName();
        Client clientNewName = new Client(client.getEmail(), newName, client.getPassword());

        Response dataChanged = clientAPI.performAccountUpdate(accessToken, clientNewName);
        String newNameResponse = dataChanged.then().extract().path("user.name");
        assertEquals(newName, newNameResponse);
    }

    @Test
    @DisplayName("Update account password with authentication")
    @Description("Verify successful password modification for authenticated account")
    public void executePasswordUpdate() {
        String newPassword = faker.internet().password(8, 12);
        Client clientNewPassword = new Client(client.getEmail(), client.getName(), newPassword);

        Response dataChanged = clientAPI.performAccountUpdate(accessToken, clientNewPassword);
        Boolean newPasswordResponse = dataChanged.then().extract().path("success");
        assertEquals(true, newPasswordResponse);
    }

    @Test
    @DisplayName("Attempt account data modification without authentication")
    @Description("Verify authorization requirement for account data modification")
    public void attemptDataModificationWithoutAuthorization() {
        Client clientNewEmail = new Client(faker.internet().emailAddress(), client.getName(), client.getPassword());
        clientAPI.performAccountUpdate("", clientNewEmail)
                .then()
                .statusCode(SC_UNAUTHORIZED)
                .body(equalTo(UNAUTHORIZED_ACCESS_RESPONSE));
    }

    @After
    public void tearDown() {
        clientAPI.executeAccountRemoval(client);
    }
}
