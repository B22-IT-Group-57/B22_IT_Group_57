@api
Feature: Client account details API
  As a client, I view my account details
  so that I can check my information.

  @account @224076N @TC_M5_API_12
  Scenario: A client can view their own account details
    Given the client is authenticated with the API
    When the client requests their account details
    Then the response status code should be 200
    And the response should be successful with message "Account details retrieved successfully"
    And the account detail "username" should be "user"
    And the account detail "fullName" should be "Test Client"
    And the account detail "email" should be "user@qatraining.local"
    And the account detail "role" should be "CLIENT"
    And the account detail "status" should be "ACTIVE"
    And the account registration time should be in UTC
    And the account details should not contain a password

  @account @224076N @TC_M5_API_13
  Scenario: A guest cannot view account details without a token
    When a guest requests the client account details without a token
    Then the response status code should be 401
    And the response should fail with message "Authentication required"
    And the account response should contain no data

  @account @224076N @TC_M5_API_14
  Scenario: An admin cannot view client account details
    Given the admin is authenticated with the API
    When the admin requests the client account details
    Then the response status code should be 403
    And the response should fail with message "You do not have permission to access this resource"

  @account @224076N @TC_M5_API_15 @bug @BUG_017
  Scenario: A deactivated client cannot view account details with an old token
    Given the admin is authenticated with the API
    And a client account is already registered
    And the registered client is logged in
    And the admin has deactivated the registered client
    When the client requests their account details
    Then the response status code should be 401
    And the response should fail with message "Your account is inactive. Please contact support."
