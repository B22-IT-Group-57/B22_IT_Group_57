@ui
Feature: Buy Plant and My Purchases pages
  As a client, I buy plants in the Client App and see my purchases.

  Background:
    Given the admin is authenticated with the API

  # BUG_M6_TOTAL_PRICE is a new bug found while automating; it is not in the bug report yet.
  # From quantity 10 the page shows unit price x (quantity - 1), e.g. 12.50 x 10 = 112.50.
  @catalog @224150L @TC_M6_UI_08 @bug @BUG_M6_TOTAL_PRICE
  Scenario: The total price follows the quantity
    Given the client is logged in to the Client App
    And a plant with stock 20 exists in the catalog
    When the client opens the Buy Plant page of that plant
    And the client enters the quantity "3"
    Then the total price should be the unit price times 3
    When the client enters the quantity "10"
    Then the total price should be the unit price times 10

  @catalog @224150L @TC_M6_UI_09
  Scenario: Buying more than the available stock shows an error
    Given the client is logged in to the Client App
    And a plant with stock 3 exists in the catalog
    When the client opens the Buy Plant page of that plant
    And the client enters the quantity "4"
    And the client confirms the purchase
    Then the quantity error "Only 3 items available in stock" should be shown
    And the client should stay on the Buy Plant page

  @catalog @224150L @TC_M6_UI_10
  Scenario: A successful purchase opens My Purchases with a success message
    Given the client is logged in to the Client App
    And a plant with stock 10 exists in the catalog
    When the client buys "2" of that plant on the Buy Plant page
    Then the My Purchases page should show the message "Purchase completed successfully."
    And the new purchase of 2 items of that plant should be listed

  @catalog @224150L @TC_M6_UI_11
  Scenario: An out-of-stock plant cannot be bought
    Given the client is logged in to the Client App
    And a plant with stock 0 exists in the catalog
    When the client opens the Buy Plant page of that plant
    Then the Confirm Purchase button should be disabled with the message "This plant is out of stock"

  @catalog @224150L @TC_M6_UI_12
  Scenario: A purchase is refused when the stock dropped after the page was opened
    Given the client is logged in to the Client App
    And a plant with stock 5 exists in the catalog
    When the client opens the Buy Plant page of that plant
    And the admin lowers the stock of that plant to 1
    And the client enters the quantity "3"
    And the client confirms the purchase
    Then the quantity error "Only 1 items available in stock" should be shown
    And the client should stay on the Buy Plant page

  @catalog @224150L @TC_M6_UI_13 @bug @BUG_024
  Scenario: My Purchases shows the purchase details with the date in Sri Lanka time
    Given the client is logged in to the Client App
    And a plant with stock 10 exists in the catalog
    And the client has bought 2 of that plant
    When the client opens the My Purchases page
    Then the purchase should be listed with its plant, quantity, unit price, total and date in Sri Lanka time

  @catalog @224150L @TC_M6_UI_14 @bug @BUG_023
  Scenario: A new client sees that they have no purchases
    Given a new client with no purchases is logged in to the Client App
    When the client opens the My Purchases page
    Then the empty purchases message "You have not made any purchases yet." should be shown

  @catalog @224150L @TC_M6_UI_15
  Scenario: A purchase deleted by the admin disappears from My Purchases
    Given the client is logged in to the Client App
    And a plant with stock 10 exists in the catalog
    And the client has bought 1 of that plant
    And the admin deletes the sale of the client's purchase
    When the client opens the My Purchases page
    Then the deleted purchase should not be listed

  # ---------- Extra test for my bug (not in the Task 1 document) ----------

  @catalog @224150L @extra @bug @BUG_025
  Scenario: A quantity of 0 shows the SRS message
    Given the client is logged in to the Client App
    And a plant with stock 10 exists in the catalog
    When the client opens the Buy Plant page of that plant
    And the client enters the quantity "0"
    And the client confirms the purchase
    Then the quantity error "Quantity must be greater than 0" should be shown
