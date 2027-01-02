@api
Feature: Admin sales API

  Background:
    Given the admin is authenticated with the API

  @sales @224082E @TC_M3_API_01
  Scenario: Admin can view the sales list with the newest sale first
    Given a plant priced at "30.00" with stock 5 is available for sale
    And the admin has sold 1 of that plant
    When the admin requests the sales list
    Then the response status code should be 200
    And the response should be successful with message "Sales retrieved successfully"
    And the sales list should have at most 10 sales, newest first
    And every sale in the list should have a plant name, quantity, total price, sold date and customer

  @sales @224082E @TC_M3_API_02
  Scenario: The sales list cannot be viewed without a token
    When the sales list is requested without a token
    Then the response status code should be 401
    And the response should fail with message "Authentication required"
    And no sales data should be returned

  @sales @224082E @TC_M3_API_03
  Scenario: A client cannot view the admin sales list
    Given the client is authenticated with the API
    When the client requests the admin sales list
    Then the response status code should be 403
    And the response should fail with message "You do not have permission to access this resource"
    And no sales data should be returned

  @sales @224082E @TC_M3_API_04
  Scenario: The sales list is rejected when the from date is after the to date
    When the admin requests the sales sold from "2026-11-30" to "2026-11-01"
    Then the response status code should be 400
    And the response should fail with message "soldFrom must be on or before soldTo"
    And no sales data should be returned

  @sales @224082E @TC_M3_API_05
  Scenario: Admin can filter the sales list to admin sales only
    Given the client is authenticated with the API
    And a plant priced at "30.00" with stock 5 is available for sale
    And the admin has sold 1 of that plant
    And the client has purchased 2 of that plant
    When the admin requests the sales list for customer type "ADMIN"
    Then the response status code should be 200
    And the response should be successful with message "Sales retrieved successfully"
    And every sale in the list should have customer "Admin" and customer type "ADMIN"
    And the sales list should include the admin sale but not the client purchase

  @sales @224082E @TC_M3_API_06
  Scenario: Admin can sell a plant and the stock is reduced
    Given a plant priced at "30.00" with stock 5 is available for sale
    When the admin sells 1 of that plant through the API
    Then the response status code should be 201
    And the response should be successful with message "Sale completed successfully"
    And the sale should show quantity 1, total price "30.00" and customer "Admin"
    And the remaining stock of that plant should be 4

  @sales @224082E
  Scenario Outline: Admin cannot sell an invalid quantity
    Given a plant priced at "30.00" with stock 5 is available for sale
    When the admin sells <quantity> of that plant through the API
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response error for "quantity" should be "<message>"
    And no sale should be recorded for that plant
    And the remaining stock of that plant should be 5

    @TC_M3_API_07
    Examples: zero, just below the minimum
      | quantity | message                         |
      | 0        | Quantity must be greater than 0 |

    @TC_M3_API_08
    Examples: one more than the available stock
      | quantity | message                         |
      | 6        | Only 5 items available in stock |

  @sales @224082E @TC_M3_API_09
  Scenario: Admin can sell all of the available stock
    Given a plant priced at "5.00" with stock 8 is available for sale
    When the admin sells 8 of that plant through the API
    Then the response status code should be 201
    And the response should be successful with message "Sale completed successfully"
    And the sale should show quantity 8, total price "40.00" and customer "Admin"
    And the remaining stock of that plant should be 0
    And that plant should not be in the in-stock plant list

  @sales @224082E @TC_M3_API_10
  Scenario: A sale is rejected when no plant is given
    Given the number of recorded sales is known
    When the admin sends a sale request with quantity 1 and no plant
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response error for "plantId" should be "Plant is required"
    And the number of recorded sales should not change

  @sales @224082E @TC_M3_API_11
  Scenario: Admin cannot sell a plant that is out of stock
    Given a plant that is out of stock exists
    When the admin sells 1 of that plant through the API
    Then the response status code should be 409
    And the response should fail with message "This plant is out of stock"
    And no sale should be recorded for that plant
    And the remaining stock of that plant should be 0

  # Related test case: TC_M3_API_08. SRS v2.2 section 4.6: a malformed request body returns 400.
  @sales @224082E @bug @BUG_014
  Scenario: A sale request with the quantity field sent twice is rejected
    Given a plant priced at "30.00" with stock 2 is available for sale
    When the admin sends a sale request for that plant with quantity 3 and quantity 1 in the same body
    Then the response status code should be 400
    And no sale should be recorded for that plant
    And the remaining stock of that plant should be 2

  @sales @224082E @TC_M3_API_12
  Scenario: Deleting a sale returns the sold quantity to stock
    Given a plant priced at "30.00" with stock 5 is available for sale
    And the admin has sold 2 of that plant
    When the admin deletes that sale through the API
    Then the response status code should be 200
    And the response should be successful with message "Sale deleted successfully"
    And no sale should be recorded for that plant
    And the remaining stock of that plant should be 5

  @sales @224082E @TC_M3_API_13
  Scenario: Admin cannot delete a sale that does not exist
    When the admin deletes a sale that does not exist
    Then the response status code should be 404
    And the response should fail with message "Sale not found"

  @sales @224082E @TC_M3_API_14
  Scenario: The in-stock list shows only plants that can be sold
    Given a plant priced at "30.00" with stock 5 is available for sale
    And another plant is out of stock
    When the admin requests the in-stock plant list
    Then the response status code should be 200
    And the response should be successful with message "In-stock plants retrieved successfully"
    And the in-stock list should show that plant with stock 5
    And the in-stock list should not include the out-of-stock plant
    And the in-stock list should be sorted by plant name
    And every label in the in-stock list should show the plant name and its stock

  @sales @224082E @TC_M3_API_15
  Scenario: Admin cannot delete a plant that has sales
    Given a plant priced at "30.00" with stock 5 is available for sale
    And the admin has sold 1 of that plant
    When the admin deletes that plant through the API
    Then the response status code should be 409
    And the response should fail with message "Plant cannot be deleted because it has sales records."
    And that plant should still exist

  @sales @224082E @TC_M3_API_16
  Scenario: Admin can delete a plant that has no sales
    Given a plant priced at "30.00" with stock 5 is available for sale
    When the admin deletes that plant through the API
    Then the response status code should be 200
    And the response should be successful with message "Plant deleted successfully"
    And that plant should no longer exist
