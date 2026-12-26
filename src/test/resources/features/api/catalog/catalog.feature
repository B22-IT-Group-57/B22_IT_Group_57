@api
Feature: Plant catalog API

  @catalog @224150L @TC_M6_API_01
  Scenario: A guest can find a plant by name
    Given the admin is authenticated with the API
    And a plant exists in the catalog
    When a guest searches the catalog for that plant
    Then the response status code should be 200
    And the response should be successful with message "Plants retrieved successfully"
    And the search results should contain only that plant

  @catalog @224150L
  Scenario Outline: A guest can find a plant however the name is typed
    Given the admin is authenticated with the API
    And a plant exists in the catalog
    When a guest searches the catalog with the plant name <typed>
    Then the response status code should be 200
    And the search results should contain only that plant

    @TC_M6_API_02
    Examples: upper case
      | typed           |
      | "in upper case" |

    @TC_M6_API_03
    Examples: lower case
      | typed           |
      | "in lower case" |

    @TC_M6_API_04
    Examples: part of the name
      | typed               |
      | "without its start" |
