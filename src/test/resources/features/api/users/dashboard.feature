@api
Feature: Admin dashboard summary API
  As an admin, I see the totals of the shop on the dashboard
  so that I know the state of categories, plants, sales and users at a glance.

  @users @224136B @TC_M4_API_14
  Scenario: Admin gets a dashboard summary whose counts match the list endpoints
    Given the admin is authenticated with the API
    When the admin requests the dashboard summary
    Then the response status code should be 200
    And the response should be successful with message "Dashboard summary retrieved successfully"
    And the dashboard category counts should match the category lists
    And the dashboard plant counts should match the plant list, with low stock meaning quantity below 5
    And the dashboard sales count and revenue should match the sales list
    And the dashboard user counts should match the users list

  @users @224136B @TC_M4_API_15
  Scenario: A client cannot get the dashboard summary
    Given the client is authenticated with the API
    When the client requests the dashboard summary
    Then the response status code should be 403
    And the response should fail with message "You do not have permission to access this resource"
    And no user data should be returned
