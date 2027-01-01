@api
Feature: Activate and deactivate client users API
  As an admin, I change the status of a client account
  so that a client who should not use the shop can be blocked and allowed again.

  @users @224136B @TC_M4_API_07
  Scenario: Admin deactivates an active client
    Given the admin is authenticated with the API
    And a new client user is registered
    When the admin deactivates the new client user
    Then the response status code should be 200
    And the response should be successful with message "User deactivated successfully."
    And the response should show the new client user as "INACTIVE"
    And the users list should show the new client user as "INACTIVE"

  @users @224136B @TC_M4_API_08
  Scenario: Admin cannot deactivate a client who is already inactive
    Given the admin is authenticated with the API
    And a new client user is registered and already deactivated
    When the admin deactivates the new client user
    Then the response status code should be 409
    And the response should fail with message "User is already inactive"
    And the users list should show the new client user as "INACTIVE"

  @users @224136B @TC_M4_API_09
  Scenario: Admin cannot deactivate the admin account
    Given the admin is authenticated with the API
    When the admin deactivates the admin account
    Then the response status code should be 404
    And the response should fail with message "User not found"
    And the admin token should still be accepted by the users list

  @users @224136B @TC_M4_API_10
  Scenario: A client token is rejected with the inactive account message after the client is deactivated
    Given the admin is authenticated with the API
    And the seeded client account is the client user of this test
    And the new client user logs in through the API and keeps the token
    And the new client user can open their account with that token
    And the admin has deactivated the new client user
    When the new client user opens their account with the old token
    Then the response status code should be 401
    And the response should fail with message "Your account is inactive. Please contact support."

  @users @224136B @TC_M4_API_11
  Scenario: Admin activates an inactive client
    Given the admin is authenticated with the API
    And a new client user is registered and already deactivated
    When the admin activates the new client user
    Then the response status code should be 200
    And the response should be successful with message "User activated successfully."
    And the response should show the new client user as "ACTIVE"
    And the users list should show the new client user as "ACTIVE"

  @users @224136B @TC_M4_API_12
  Scenario: Admin cannot activate a client who is already active
    Given the admin is authenticated with the API
    And a new client user is registered
    When the admin activates the new client user
    Then the response status code should be 409
    And the response should fail with message "User is already active"
    And the users list should show the new client user as "ACTIVE"

  @users @224136B @TC_M4_API_13
  Scenario: A client token issued before deactivation stays invalid after the client is reactivated
    Given the admin is authenticated with the API
    And the seeded client account is the client user of this test
    And the new client user logs in through the API and keeps the token
    And the admin has deactivated the new client user
    And the admin has reactivated the new client user
    When the new client user opens their account with the old token
    Then the response status code should be 401
    And the response should fail with message "Invalid or expired token"
    And the new client user should be able to log in again and open their account
