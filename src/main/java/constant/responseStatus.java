package constant;

public class responseStatus {

    public static final String ACCOUNT_ALREADY_EXISTS_RESPONSE = "{\"success\":false,\"message\":\"User already exists\"}";

    public static final String MISSING_REQUIRED_FIELDS_RESPONSE = "{\"success\":false,\"message\":\"Email, password and name are required fields\"}";

    public static final String INVALID_CREDENTIALS_RESPONSE = "{\"success\":false,\"message\":\"email or password are incorrect\"}";

    public static final String UNAUTHORIZED_ACCESS_RESPONSE = "{\"success\":false,\"message\":\"You should be authorised\"}";

    public static final String EMPTY_ORDER_VALIDATION_MESSAGE = "Ingredient ids must be provided";

}
