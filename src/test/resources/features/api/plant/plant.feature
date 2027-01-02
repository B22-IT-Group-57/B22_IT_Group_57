@api
Feature: Admin plants API
  As an admin, I manage the plants
  so that clients can find and buy them.

  Background:
    Given the admin is authenticated with the API

  # ---------- Test cases from the Task 1 document ----------

  @plant @224216V @TC_M2_API_01
  Scenario: Admin can create a plant with a valid name, sub-category, price and quantity
    When the admin creates a plant with price "25.50" and quantity 10
    Then the response status code should be 201
    And the response should be successful with message "Plant created successfully"
    And the new plant should be returned with the values that were sent

  @plant @224216V
  Scenario Outline: Admin cannot create a plant when the name length is outside 3 to 25
    When the admin creates a plant with a name of <length> characters and quantity <quantity>
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response error for "name" should be "Plant name must be between 3 and 25 characters"
    And no plant with the sent name should be saved

    @TC_M2_API_02
    Examples: one below the minimum
      | length | quantity |
      | 2      | 5        |

    @TC_M2_API_04
    Examples: one above the maximum
      | length | quantity |
      | 26     | 2        |

  @plant @224216V @TC_M2_API_03
  Scenario: Admin can create a plant when the name has the maximum 25 characters
    When the admin creates a plant with a name of 25 characters and quantity 2
    Then the response status code should be 201
    And the response should be successful with message "Plant created successfully"
    And the new plant should be returned with the values that were sent

  @plant @224216V @TC_M2_API_05
  Scenario: Admin can create a plant with the maximum price
    When the admin creates a plant with price "10000.00" and quantity 1
    Then the response status code should be 201
    And the response should be successful with message "Plant created successfully"
    And the new plant should be returned with the values that were sent

  @plant @224216V @TC_M2_API_06
  Scenario: Admin cannot create a plant when the price is above the maximum
    When the admin creates a plant with price "10000.01" and quantity 1
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response error for "price" should be "Price cannot exceed 10000.00"
    And no plant with the sent name should be saved

  @plant @224216V @TC_M2_API_07 @bug @BUG_004
  Scenario: Admin cannot create a plant when the price is 0
    When the admin creates a plant with price "0" and quantity 5
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response error for "price" should be "Price must be greater than 0"
    And no plant with the sent name should be saved

  @plant @224216V @TC_M2_API_08
  Scenario: Admin cannot create a plant in a main category
    When the admin creates a plant in a main category
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response error for "categoryId" should be "Category must be a sub-category"
    And no plant with the sent name should be saved

  @plant @224216V @TC_M2_API_09
  Scenario: Admin cannot create a plant with an existing name in a different letter case
    Given an admin plant exists
    When the admin creates a plant with the same name in upper case
    Then the response status code should be 409
    And the response should fail with message "Validation failed"
    And the response error for "name" should be "Plant name already exists"
    And no plant with the sent name should be saved

  @plant @224216V @TC_M2_API_10
  Scenario: A plant cannot be created without a token
    When a plant is sent without a token
    Then the response status code should be 401
    And the response should fail with message "Authentication required"
    And no plant with the sent name should be saved

  @plant @224216V @TC_M2_API_11
  Scenario: A client cannot open the admin plant list
    Given the client is authenticated with the API
    When the client requests the admin plant list
    Then the response status code should be 403
    And the response should fail with message "You do not have permission to access this resource"
    And the plant response should contain no data

  @plant @224216V @TC_M2_API_12
  Scenario: Filtering by a main category lists the plants of all its sub-categories
    Given a main category has two sub-categories, each with one admin plant
    And an admin plant exists in a different main category
    When the admin filters the plant list by that main category
    Then the response status code should be 200
    And the response should be successful with message "Plants retrieved successfully"
    And only the plants of that main category's sub-categories should be listed, in name order
    And the plant list should be page 1 with a page size of 10

  @plant @224216V @TC_M2_API_13
  Scenario: Opening a plant that does not exist as the admin returns Plant not found
    When the admin requests the details of a plant that does not exist
    Then the response status code should be 404
    And the response should fail with message "Plant not found"

  @plant @224216V @TC_M2_API_14
  Scenario: Admin can update a plant and the new values are saved
    Given an admin plant exists
    When the admin changes that plant to a new name, price "2.75" and quantity 35
    Then the response status code should be 200
    And the response should be successful with message "Plant updated successfully"
    And the plant details should show the new values
    When the admin requests the details of that plant
    Then the response status code should be 200
    And the response should be successful with message "Plant retrieved successfully"
    And the plant details should show the new values

  @plant @224216V @TC_M2_API_15
  Scenario: The sub-category list shows only sub-categories, sorted by parent name and then name
    Given two main categories with sub-categories exist, created out of name order
    When the admin requests the sub-category list
    Then the response status code should be 200
    And the response should be successful with message "Sub-categories retrieved successfully"
    And the sub-category list should contain only sub-categories
    And the new sub-categories should be listed by parent name, then by name

  # ---------- Extra tests for my bugs (not in the Task 1 document) ----------

  @plant @224216V @extra @bug @BUG_004
  Scenario: Admin cannot change the price of a plant to 0
    Given an admin plant exists
    When the admin changes the price of that plant to 0
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response error for "price" should be "Price must be greater than 0"
    And the saved price of that plant should not change

  @plant @224216V @extra @bug @BUG_005
  Scenario: Page 2 of the plant list continues where page 1 ends
    Given at least 10 plants exist in the admin plant list
    When the admin opens pages 1 and 2 of the plant list with 5 plants per page
    Then the two pages should show the first 10 plants with none missing

  @plant @224216V @extra @bug @BUG_007
  Scenario: A quantity too large for a number is refused with a quantity error
    When the admin creates a plant with quantity 99999999999
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the plant response should include an error for "quantity"

  @plant @224216V @extra @bug @BUG_008
  Scenario: Admin cannot create a plant with a price in scientific notation
    When the admin creates a plant with the price text "1e2"
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the plant response should include an error for "price"
    And no plant with the sent name should be saved

  @plant @224216V @extra @bug @BUG_009
  Scenario: A very large plant list page number returns an empty page instead of a server error
    When the admin opens page "2147483647" of the plant list
    Then the response status code should be 200
    And the plant list page should be empty

  @plant @224216V @extra @bug @BUG_010
  Scenario: Searching for an accented letter returns only plants with that letter
    Given one plant with the letter "é" and one with the letter "e" exist
    When the admin searches the plant list for "é"
    Then the response status code should be 200
    And only plants with "é" in the name should be found, including the new one
