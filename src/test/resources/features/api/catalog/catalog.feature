@api
Feature: Plant catalog API

  @catalog @224150L
  Scenario: A guest can find a plant by name
    Given the admin is authenticated with the API
    And a plant exists in the catalog
    When a guest searches the catalog for that plant
    Then the response status code should be 200
    And the response should be successful with message "Plants retrieved successfully"
    And the search results should contain only that plant