@ui
Feature: Admin sales pages

  Background:
    Given the admin is logged in to the Admin App

  @sales @224082E @TC_M3_UI_01
  Scenario: Admin can view all sales on the Sales page
    Given the client is authenticated with the API
    And a plant priced at "30.00" with stock 5 is available for sale
    And the admin has sold 1 of that plant
    And the client has purchased 2 of that plant
    When the admin opens the Sales page
    Then the Sell Plant button is shown
    And the sales table has the columns:
      | Plant       |
      | Quantity    |
      | Total price |
      | Sold date   |
      | Customer    |
      | Actions     |
    And every sale on the page has a Delete button
    And every sold date is shown in Sri Lanka time
    And the admin sale of that plant shows an "Admin" badge
    And the client purchase of that plant shows the client's username
    And at most 10 sales are listed, newest first

  @sales @224082E @TC_M3_UI_02
  Scenario: Admin can search sales by part of the plant name in lower case
    Given a plant priced at "30.00" with stock 5 is available for sale
    And the admin has sold 1 of that plant
    And the admin has sold another plant
    When the admin searches the Sales page for part of that plant name in lower case
    Then only the sales of that plant are listed on the Sales page

  @sales @224082E @TC_M3_UI_03
  Scenario: Admin can find admin sales by searching for "admin"
    Given the client is authenticated with the API
    And a plant priced at "30.00" with stock 5 is available for sale
    And the admin has sold 1 of that plant
    And the client has purchased 2 of that plant
    When the admin searches the Sales page for "admin"
    Then only sales with customer "Admin" are listed on the Sales page
    And the admin sale of that plant is listed on the Sales page

  @sales @224082E @TC_M3_UI_04
  Scenario: Admin can filter the Sales page to client purchases only
    Given the client is authenticated with the API
    And a plant priced at "30.00" with stock 5 is available for sale
    And the admin has sold 1 of that plant
    And the client has purchased 2 of that plant
    And the admin is on the Sales page with the customer type "All"
    When the admin changes the customer type to "Client"
    Then no sales with customer "Admin" are listed on the Sales page
    And the client purchase of that plant is listed on the Sales page

  # SRS v2.2 section 6.5.1: the message is shown below the Sold to field.
  @sales @224082E @TC_M3_UI_05
  Scenario: The date filter is rejected when the from date is after the to date
    Given a plant priced at "30.00" with stock 5 is available for sale
    And the admin has sold 1 of that plant
    And the admin is on the Sales page with the customer type "All"
    When the admin filters the sales sold from "2026-11-30" to "2026-11-01"
    Then the sold to date error is:
      """
      "Sold to" must be on or after "Sold from"
      """
    And the sales listed on the page do not change

  # Fern B and Fern C have the same total price, so the one sold first (lower ID) comes first.
  @sales @224082E @TC_M3_UI_06
  Scenario: Admin can sort sales by total price from low to high
    Given these plants have been sold in this order:
      | plant  | price | quantity |
      | Fern A | 30.00 | 2        |
      | Fern B | 10.00 | 3        |
      | Fern C | 15.00 | 2        |
      | Fern D | 5.00  | 1        |
    When the admin sorts the sales of those plants by total price from low to high
    Then the sales are listed in this order:
      | plant  | total price |
      | Fern D | 5.00        |
      | Fern B | 30.00       |
      | Fern C | 30.00       |
      | Fern A | 60.00       |

  # The empty list is simulated in the browser, so nobody's sales are deleted.
  @sales @224082E @TC_M3_UI_07
  Scenario: A message is shown when there are no sales
    Given the system has no sales
    When the admin opens the Sales page
    Then the message "No sales found" is shown on the Sales page
    And no sales are listed on the Sales page

  @sales @224082E @TC_M3_UI_08
  Scenario: Admin can delete a sale and the quantity returns to stock
    Given a plant priced at "30.00" with stock 5 is available for sale
    And the admin has sold 2 of that plant
    When the admin chooses to delete that sale on the Sales page
    Then the delete dialog for that plant asks:
      """
      Are you sure you want to delete the sale of 2 × "{plant}" to Admin? The quantity will be returned to stock.
      """
    When the admin confirms the delete
    Then the message "Sale deleted successfully" is shown on the Sales page
    And no sale should be recorded for that plant
    And the remaining stock of that plant should be 5

  @sales @224082E @TC_M3_UI_10
  Scenario: Admin can open the Sell Plant page from the Sales page
    Given the admin is on the Sales page with the customer type "All"
    When the admin clicks the Sell Plant button
    Then the admin is on the Sell Plant page
    And the plant dropdown starts with "Select a plant"
    And the quantity field is empty
    And the Sell and Cancel buttons are shown
    And a breadcrumb link back to Sales is shown

  # Related test case: TC_M3_UI_05. SRS v2.2 section 2.4: invalid values in the page address fall back to the defaults.
  @sales @224082E @bug @BUG_012
  Scenario: The sales list is still shown when the page address has an invalid date
    Given a plant priced at "30.00" with stock 5 is available for sale
    And the admin has sold 1 of that plant
    When the admin opens the Sales page with the sold from date "2026-13-45" in the address
    Then the admin sale of that plant is listed on the Sales page
    And no error message is shown on the Sales page

  @sales @224082E @TC_M3_UI_11
  Scenario: The plant dropdown lists only plants that are in stock
    Given a plant priced at "30.00" with stock 5 is available for sale
    And another plant is out of stock
    When the admin opens the Sell Plant page
    Then the plant dropdown shows that plant with stock "5"
    And the plant dropdown does not show the out-of-stock plant
    And the plant dropdown is sorted by plant name

  @sales @224082E @TC_M3_UI_12
  Scenario: Admin can sell a plant on the Sell Plant page
    Given a plant priced at "30.00" with stock 5 is available for sale
    When the admin tries to sell 1 of that plant on the Sell Plant page
    Then the message "Sale completed successfully" is shown on the Sales page
    And the Sales page shows a sale of 1 of that plant to "Admin"
    And the remaining stock of that plant should be 4

  @sales @224082E
  Scenario Outline: Admin cannot sell an invalid quantity on the Sell Plant page
    Given a plant priced at "30.00" with stock 2 is available for sale
    When the admin tries to sell <quantity> of that plant on the Sell Plant page
    Then the quantity error "<message>" is shown
    And the admin is on the Sell Plant page
    And no sale should be recorded for that plant
    And the remaining stock of that plant should be 2

    @TC_M3_UI_13
    Examples: zero, just below the minimum
      | quantity | message                         |
      | 0        | Quantity must be greater than 0 |

    @TC_M3_UI_14
    Examples: one more than the available stock
      | quantity | message                         |
      | 3        | Only 2 items available in stock |

  @sales @224082E @TC_M3_UI_15
  Scenario: Admin cannot sell without choosing a plant
    Given the number of recorded sales is known
    When the admin tries to sell 1 without choosing a plant on the Sell Plant page
    Then the plant error "Plant is required" is shown
    And the admin is on the Sell Plant page
    And the number of recorded sales should not change

  # Related test case: TC_M3_UI_14. SRS v2.2 section 6.5.2: the summary line is shown only for a valid quantity.
  @sales @224082E @bug @BUG_011
  Scenario: No total is shown for a quantity above the available stock
    Given a plant priced at "30.00" with stock 2 is available for sale
    When the admin enters quantity 3 for that plant on the Sell Plant page
    Then the sale summary line is not shown

  # Related test case: TC_M3_UI_11. SRS v2.2 section 2.5: counts are shown with thousands separators.
  @sales @224082E @bug @BUG_013
  Scenario: The plant dropdown shows a large stock with a thousands separator
    Given a plant priced at "15.00" with stock 1500 is available for sale
    When the admin opens the Sell Plant page
    Then the plant dropdown shows that plant with stock "1,500"
