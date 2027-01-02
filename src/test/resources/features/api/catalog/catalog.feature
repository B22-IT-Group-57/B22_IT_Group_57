@api
Feature: Plant catalog API
  As a guest, I browse the plant catalog
  so that I can find plants and see whether they are in stock.

  Background:
    Given the admin is authenticated with the API

  #Test cases from the Task 1 document

  @catalog @224150L @TC_M6_API_01
  Scenario: A guest gets the catalog with the default paging and sort
    Given at least 13 plants exist in the catalog
    # The plant list has more than one page. 4.8,7.3
    When a guest opens the plant catalog without any options
    Then the response status code should be 200
    And the response should be successful with message "Plants retrieved successfully"
    And the catalog should show page 1 with 12 plants and more pages after it
    And the catalog plants should be sorted by name from A to Z
    And every catalog plant should show its category path, price and stock details

  @catalog @224150L @TC_M6_API_02
  Scenario: Filtering by a main category returns the plants of all its sub-categories
    Given a main category with two sub-categories exists, each with one plant
    And a plant exists in a different main category
    When a guest filters the catalog by that main category
    Then the response status code should be 200
    And the catalog should contain exactly the plants of that main category's sub-categories

  @catalog @224150L @TC_M6_API_03
  # Cucumber data tables
  Scenario: Sorting by price from high to low keeps plants with equal prices in ID order
    Given the following plants exist in the catalog:
      | name  | stock | price |
      | Tie A | 10    | 15.37 |
      | Tie B | 10    | 15.37 |
      | Tie C | 10    | 15.37 |
    When a guest sorts the catalog by "price" in "desc" order with 100 per page
    Then the response status code should be 200
    And the catalog prices should go from highest to lowest
    And the plants priced 15.37 should be in ascending ID order

  # Scenario Outline works as a template of individual scenarios
  @catalog @224150L
  Scenario Outline: Plant details show the exact stock only when the stock is below 5
    Given a plant with stock <stock> exists in the catalog
    # Cucumber replaces placeholders with actual values from the Examples table.
    When a guest opens the details of that plant
    Then the response status code should be 200
    And the response should be successful with message "Plant retrieved successfully"
    And the plant details should show the plant's name, category path and price
    And the plant stock should show status "<status>" and label "<label>", and the plant can be bought
    And the available quantity should be <quantity>

    @TC_M6_API_04
    Examples: stock 3 shows the exact quantity
      | stock | status    | label       | quantity |
      | 3     | LOW_STOCK | Only 3 left | 3        |

    @TC_M6_API_05
    Examples: stock 5 hides the quantity
      | stock | status   | label    | quantity |
      | 5     | IN_STOCK | In Stock | hidden   |

  @catalog @224150L @TC_M6_API_06
  Scenario: Opening a plant that does not exist returns Plant not found
    When a guest opens the details of a plant that does not exist
    Then the response status code should be 404
    And the response should fail with message "Plant not found"

  # Bugs Task 3

  @catalog @224150L @extra @bug @BUG_027
  Scenario: A very large page number returns an empty page instead of a server error
    When a guest opens page "2147483647" of the plant catalog
    Then the response status code should be 200
    And the catalog page should be empty

  @catalog @224150L @extra @bug @BUG_028
  # Names that included é can be added to plants but cannot be searched.
  Scenario: Searching for an accented letter returns only plants with that letter
    Given a plant named "Café" exists in the catalog
    When a guest searches the catalog for "é"
    Then the response status code should be 200
    And every plant found should have "é" in its name

  # Extra search tests

  @catalog @224150L @extra
  Scenario: A guest can find a plant by name
    Given a plant exists in the catalog
    When a guest searches the catalog for that plant
    Then the response status code should be 200
    And the response should be successful with message "Plants retrieved successfully"
    And the search results should contain only that plant

  @catalog @224150L @extra
  Scenario Outline: A guest can find a plant however the name is typed
    Given a plant exists in the catalog
    When a guest searches the catalog with the plant name <typed>
    Then the response status code should be 200
    And the search results should contain only that plant

    Examples:
      | typed               |
      | "in upper case"     |
      | "in lower case"     |
      | "without its start" |
