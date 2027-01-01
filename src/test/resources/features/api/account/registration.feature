@api
Feature: Client registration API
  As a guest, I register a client account
  so that I can log in and buy plants.

  Background:
    Given the admin is authenticated with the API

  @account @224076N @TC_M5_API_01
  Scenario: A guest can register a client account with valid details
    When a guest registers a client account with valid details
    Then the response status code should be 201
    And the response should be successful with message "Registration successful. Please log in."
    And the registered account should have the submitted details
    And the registered account should be an active client
    And the registration response should not contain a token or password
    And the registered account should be in the admin user list

  @account @224076N @TC_M5_API_02
  Scenario: A guest cannot register when every field is missing
    When a guest registers a client account with an empty body
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response error for "fullName" should be "Full name is required"
    And the response error for "email" should be "Email is required"
    And the response error for "username" should be "Username is required"
    And the response error for "password" should be "Password is required"
    And the response error for "confirmPassword" should be "Please confirm your password"

  @account @224076N
  Scenario Outline: A guest cannot register with an invalid <field>
    When a guest registers a client account with "<field>" set to "<value>"
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response error for "<field>" should be "<message>"
    And "<field>" should be the only field with an error
    And the number of accounts with that username should be 0

    @TC_M5_API_03
    Examples: email without a full domain
      | field | value           | message                            |
      | email | sashini@example | Please enter a valid email address |

    @TC_M5_API_04
    Examples: password without an uppercase letter
      | field    | value      | message                                                                                  |
      | password | secret@123 | Password must contain at least one uppercase letter, one lowercase letter and one number |

    @TC_M5_API_05
    Examples: confirm password is different
      | field           | value      | message                |
      | confirmPassword | Secret@124 | Passwords do not match |

  @account @224076N @TC_M5_API_06
  Scenario: A guest cannot register a username that is already taken in another letter case
    Given a client account is already registered
    When a guest registers with the same username in upper case and a different email
    Then the response status code should be 409
    And the response should fail with message "Validation failed"
    And the response error for "username" should be "Username is already taken"
    And the number of accounts with that username should be 1

  @account @224076N @TC_M5_API_07 @bug @BUG_017
  Scenario: A guest cannot become an admin by sending a role
    When a guest registers a client account with "role" set to "ADMIN"
    Then the response status code should be 201
    And the account detail "role" should be "CLIENT"
    Given the registered client is logged in
    When the client requests their account details
    Then the response status code should be 200
    And the account detail "role" should be "CLIENT"
