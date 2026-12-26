@ui
Feature: Plant catalog page

  @catalog @224150L @TC_M6_UI_01
  Scenario: A guest can search for a plant on the catalog page
    Given the admin is authenticated with the API
    And a plant exists in the catalog
    When a guest searches for that plant on the catalog page
    Then only that plant is shown