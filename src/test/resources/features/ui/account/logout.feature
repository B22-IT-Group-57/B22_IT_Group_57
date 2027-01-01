@ui
Feature: Client logout from the header
  As a client, I log out
  so that nobody else can use my session.

  @account @224076N @TC_M5_UI_15
  Scenario: A client can log out with the Logout button in the header
    Given the client has logged in on the Client login page
    And the header should show the client "user" as logged in
    When the client clicks Logout in the header
    Then the client should be on the Plant Catalog page
    And the Plant Catalog page should show the message "You have been logged out successfully."
    And the header should show that nobody is logged in
