package client;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import url.Url;

import static io.restassured.RestAssured.given;

public class ClientAPI extends Url {

    private final static String REGISTER_ACCOUNT_URI = "/api/auth/register";
    private final static String AUTHENTICATE_ACCOUNT_URI = "/api/auth/login";
    private final static String TERMINATE_SESSION_URI = "/api/v1/logout";
    private final static String REMOVE_ACCOUNT_URI = "/api/auth/user";
    private final static String UPDATE_ACCOUNT_URI = "/api/auth/user";

    @Step("Execute account registration procedure")
    public Response executeAccountRegistration(Client client) {
        setUrl();
        return given()
                .header("Content-type", "application/json")
                .body(client)
                .when()
                .post(REGISTER_ACCOUNT_URI);
    }

    @Step("Perform authentication process")
    public Response performAuthentication(Client client) {
        setUrl();
        return given()
                .header("Content-type", "application/json")
                .body(client)
                .when()
                .post(AUTHENTICATE_ACCOUNT_URI);
    }

    @Step("Initiate session termination sequence")
    public Response initiateSessionTermination(Client client) {
        setUrl();
        String refreshToken = performAuthentication(client).then().extract().path("refreshToken");
        return given()
                .header("Content-type", "application/json")
                .body(new LogoutRequest(refreshToken))
                .post(TERMINATE_SESSION_URI);
    }

    @Step("Execute account removal operation")
    public void executeAccountRemoval(String accessToken) {
        setUrl();
        given()
                .header("Authorization", accessToken)
                .delete(REMOVE_ACCOUNT_URI);
    }

    @Deprecated
    public void executeAccountRemoval(Client client) {
        try {
            String accessToken = performAuthentication(client).then().extract().path("accessToken");
            if (accessToken != null) {
                executeAccountRemoval(accessToken);
            }
        } catch (Exception e) {
            System.out.println("Failed to delete user: " + e.getMessage());
        }
    }

    @Step("Perform account details modification")
    public Response performAccountUpdate(String accessToken, Client client) {
        setUrl();
        return given()
                .header("Authorization", accessToken)
                .header("Content-type", "application/json")
                .body(client)
                .patch(UPDATE_ACCOUNT_URI);
    }

    private static class LogoutRequest {
        private final String token;

        public LogoutRequest(String token) {
            this.token = token;
        }

        public String getToken() {
            return token;
        }
    }
}
