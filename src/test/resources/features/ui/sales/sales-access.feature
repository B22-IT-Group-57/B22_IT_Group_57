@ui
Feature: Access to the admin sales pages

  @sales @224082E @TC_M3_UI_09
  Scenario: A guest is sent to the admin login page
    When a guest opens the Sales page
    Then the admin login page is shown
    And no sales are listed on the Sales page
