@api
Feature: Client logout API
  As a client, I log out
  so that nobody else can use my session.

  @account @224076N @TC_M5_API_08
  Scenario: A logged-in client can log out
    Given the client is authenticated with the API
    When the client logs out through the API
    Then the response status code should be 200
    And the response should be successful with message "You have been logged out successfully."
    And the account response should contain no data

  @account @224076N @TC_M5_API_09
  Scenario: A client cannot log out again with a logged-out token
    Given the client is authenticated with the API
    And the client has already logged out through the API
    When the client logs out through the API
    Then the response status code should be 401
    And the response should fail with message "Invalid or expired token"

  @account @224076N @TC_M5_API_10
  Scenario: A guest cannot log out without a token
    When a guest calls the client logout API without a token
    Then the response status code should be 401
    And the response should fail with message "Authentication required"

  @account @224076N @TC_M5_API_11
  Scenario: An admin cannot use the client logout API
    Given the admin is authenticated with the API
    When the admin calls the client logout API
    Then the response status code should be 403
    And the response should fail with message "You do not have permission to access this resource"
