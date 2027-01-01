@api
Feature: Admin users list API
  As an admin, I list the client users
  so that I can find the accounts I need to manage.

  @users @224136B @TC_M4_API_01
  Scenario: Admin gets the users list with default paging and the newest client first
    Given the admin is authenticated with the API
    And a new client user is registered
    When the admin requests the users list without any query parameters
    Then the response status code should be 200
    And the response should be successful with message "Users retrieved successfully"
    And the users page should be 1 with size 10 and at most 10 users
    And the users should be ordered by registration time, newest first
    And every listed user should be a client with all the user fields
    And the new client user should be the first user in the list
    And the admin account should not be in the users list

  @users @224136B @TC_M4_API_02
  Scenario: A guest cannot get the users list
    When a guest requests the users list
    Then the response status code should be 401
    And the response should fail with message "Authentication required"
    And no user data should be returned

  @users @224136B @TC_M4_API_03
  Scenario: A client cannot get the users list
    Given the client is authenticated with the API
    When the client requests the users list
    Then the response status code should be 403
    And the response should fail with message "You do not have permission to access this resource"
    And no user data should be returned

  @users @224136B @TC_M4_API_04
  Scenario: Admin finds users by a partial search that ignores upper and lower case
    Given the admin is authenticated with the API
    And a new client user whose username contains "use" is registered
    When the admin searches the users list for "USE"
    Then the response status code should be 200
    And the response should be successful with message "Users retrieved successfully"
    And every listed user should contain "use" in the username or email
    And the new client user should be in the users list
    And the admin account should not be in the users list

  @users @224136B @TC_M4_API_05
  Scenario: Admin lists only the inactive users when the status filter is INACTIVE
    Given the admin is authenticated with the API
    And one deactivated and one active client user share the same name prefix
    When the admin lists users with status "INACTIVE" and the shared name prefix
    Then the response status code should be 200
    And the response should be successful with message "Users retrieved successfully"
    And every listed user should have status "INACTIVE"
    And the deactivated client user should be in the users list
    And the active client user should not be in the users list

  @users @224136B @TC_M4_API_06
  Scenario: The users list rejects a page size of 101
    Given the admin is authenticated with the API
    When the admin requests the users list with size 101
    Then the response status code should be 400
    And the response should fail with message "Size must be between 1 and 100"
    And no user data should be returned
