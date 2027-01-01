@api
Feature: Admin categories API
  As an admin, I manage plant categories
  so that plants can be grouped correctly.

  Background:
    Given the admin is authenticated with the API

  @category @224231L @TC_M1_API_01
  Scenario: Admin can create a main category
    When the admin creates a main category with a new name
    Then the response status code should be 201
    And the response should be successful with message "Category created successfully"
    And the new main category should be returned with the name that was sent

  @category @224231L
  Scenario Outline: Admin cannot create a category when the name length is outside 3 to 10
    When the admin creates a main category with a name of <length> characters
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response error for "name" should be "Category name must be between 3 and 10 characters"
    And no main category with the sent name should be saved

    @TC_M1_API_02
    Examples: one below the minimum
      | length |
      | 2      |

    @TC_M1_API_05
    Examples: one above the maximum
      | length |
      | 11     |

  @category @224231L
  Scenario Outline: Admin can create a category when the name length is at the limit
    When the admin creates a main category with a name of <length> characters
    Then the response status code should be 201
    And the response should be successful with message "Category created successfully"
    And the new main category should be returned with the name that was sent

    @TC_M1_API_03
    Examples: minimum
      | length |
      | 3      |

    @TC_M1_API_04
    Examples: maximum
      | length |
      | 10     |

  @category @224231L @TC_M1_API_06
  Scenario: Admin cannot create a category with an existing name in a different letter case
    Given a main category exists
    When the admin creates a main category with the same name in upper case
    Then the response status code should be 409
    And the response should fail with message "Validation failed"
    And the response error for "name" should be "Category name already exists"

  @category @224231L @TC_M1_API_07
  Scenario: A category cannot be created without a token
    When a main category is sent without a token
    Then the response status code should be 401
    And the response should fail with message "Authentication required"
    And no main category with the sent name should be saved

  @category @224231L @TC_M1_API_08
  Scenario: A client cannot create a category
    Given the client is authenticated with the API
    When the client tries to create a main category
    Then the response status code should be 403
    And the response should fail with message "You do not have permission to access this resource"
    And no main category with the sent name should be saved

  @category @224231L @TC_M1_API_09
  Scenario: Admin gets the category list with the default paging and sort
    Given at least 11 categories exist
    When the admin opens the category list without any options
    Then the response status code should be 200
    And the response should be successful with message "Categories retrieved successfully"
    And the category list should show page 1 with 10 categories in ID order
    And the category totals should match the number of categories

  @category @224231L @TC_M1_API_10
  Scenario: Admin can open a category by its ID
    Given a main category exists
    When the admin opens that category
    Then the response status code should be 200
    And the response should be successful with message "Category retrieved successfully"
    And the category details should be those of that main category

  @category @224231L @TC_M1_API_11
  Scenario: Opening a category that does not exist returns Category not found
    When the admin opens a category that does not exist
    Then the response status code should be 404
    And the response should fail with message "Category not found"

  @category @224231L @TC_M1_API_12
  Scenario: Admin can rename a category and the new name is saved
    Given a main category exists
    When the admin renames that category
    Then the response status code should be 200
    And the response should be successful with message "Category updated successfully"
    And the category details should show the new name
    When the admin opens that category
    Then the response status code should be 200
    And the category details should show the new name

  @category @224231L @TC_M1_API_13
  Scenario: Admin can delete a category that has no sub-categories or plants
    Given a main category exists
    When the admin deletes that category
    Then the response status code should be 200
    And the response should be successful with message "Category deleted successfully"
    And the category response should contain no data
    When the admin opens that category
    Then the response status code should be 404
    And the response should fail with message "Category not found"

  @category @224231L @TC_M1_API_14
  Scenario: Admin cannot delete a main category that has 2 sub-categories
    Given a main category with 2 sub-categories exists
    When the admin deletes that category
    Then the response status code should be 409
    And the response should fail with message "Category cannot be deleted because it has 2 sub-categories."
    When the admin opens that category
    Then the response status code should be 200
    And the category details should be those of that main category

  @category @224231L @TC_M1_API_15
  Scenario: The main category list shows only main categories in name order
    Given three main categories exist, created out of name order, and one has a sub-category
    When the admin opens the main category list
    Then the response status code should be 200
    And the response should be successful with message "Main categories retrieved successfully"
    And the main category list should contain only main categories
    And the three main categories should be listed in name order

  # ---------- Extra tests for my bugs (not in the Task 1 document) ----------

  @category @224231L @extra @bug @BUG_002
  Scenario: A very large page number returns an empty page instead of a server error
    When the admin opens page "2147483647" of the category list
    Then the response status code should be 200
    And the category list page should be empty

  @category @224231L @extra @bug @BUG_003
  Scenario: Searching for an accented letter returns only categories with that letter
    Given one category with the letter "é" and one with the letter "e" exist
    When the admin searches the category list for "é"
    Then the response status code should be 200
    And only categories with "é" in the name should be found, including the new one
