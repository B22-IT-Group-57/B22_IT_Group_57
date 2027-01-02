@api
Feature: Buy plants and view purchases API
  As a client, I buy plants and see my purchase history,
  so that I know what I bought and the stock stays correct.

  Background:
    Given the admin is authenticated with the API
    And the client is authenticated with the API

  @catalog @224150L @TC_M6_API_07
  Scenario: A client gets the buy details of a plant
    Given a plant with stock 10 exists in the catalog
    When the client opens the buy details of that plant
    Then the response status code should be 200
    And the response should be successful with message "Purchase details retrieved successfully"
    And the buy details should show the plant's name, price and an available stock of 10

  @catalog @224150L @TC_M6_API_08
    #4.3 Admin cannot access client protected APIs
  Scenario: An admin cannot get the buy details of a plant
    Given a plant with stock 10 exists in the catalog
    When the admin opens the buy details of that plant
    Then the response status code should be 403
    And the response should fail with message "You do not have permission to access this resource"

  @catalog @224150L @TC_M6_API_09 @bug @BUG_022
  Scenario: A successful purchase is recorded as a sale and reduces the stock
    Given a plant with stock 10 exists in the catalog
    When the client buys 2 of that plant
    Then the response status code should be 201
    And the response should be successful with message "Purchase completed successfully."
    And the purchase should show 2 items of that plant with the correct total price
    And the admin should see a sale of 2 items of that plant for the client
    And the stock of that plant should be 8

  @catalog @224150L @TC_M6_API_10
  Scenario: Buying more than the available stock is refused
    Given a plant with stock 3 exists in the catalog
    When the client buys 4 of that plant
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response error for "quantity" should be "Only 3 items available in stock"

  @catalog @224150L @TC_M6_API_11 @bug @BUG_026
  Scenario: A quantity too large for a number is refused with a quantity error
    Given a plant with stock 10 exists in the catalog
    When the client buys that plant with the quantity "99999999999999999999"
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the purchase error for quantity should be shown
    And the stock of that plant should be 10

  @catalog @224150L @TC_M6_API_12 @bug @BUG_022
  Scenario: Only one of several purchases sent at the same time gets the last item
    Given a plant with stock 1 exists in the catalog
    When 5 purchases of 1 item of that plant are sent at the same time
    Then exactly 1 purchase should succeed and the other 4 should fail with status 409
    And the stock of that plant should be 0

  @catalog @224150L @TC_M6_API_13
  Scenario: A client's purchases are listed newest first with UTC dates
    Given a plant with stock 10 exists in the catalog
    And the client has bought 1 of that plant
    And the client has bought 2 of that plant
    When the client opens their purchase list
    Then the response status code should be 200
    And the response should be successful with message "Purchases retrieved successfully"
    And the purchases should be listed newest first with dates in UTC

  @catalog @224150L @TC_M6_API_14 @bug @BUG_023
  Scenario: A new client sees only their own purchases
    Given a new client with no purchases is authenticated with the API
    When the client opens their purchase list
    Then the response status code should be 200
    And the purchase list should be empty

  @catalog @224150L @TC_M6_API_15 @bug @BUG_022
  Scenario: Deleting a sale removes the purchase and puts the stock back
    Given a plant with stock 5 exists in the catalog
    And the client has bought 1 of that plant
    When the admin deletes the sale of that purchase
    Then the response status code should be 200
    And the response should be successful with message "Sale deleted successfully"
    And the stock of that plant should be 5
    When the client opens their purchase list
    Then that purchase should not be in the purchase list
    When the admin deletes the same sale again
    Then the response status code should be 404
    And the response should fail with message "Sale not found"
