@ui
Feature: Admin Users page
  As an admin, I manage the client accounts on the Users page
  so that I can find a client and block or allow their access.

  @users @224136B @TC_M4_UI_01
  Scenario: A visitor who is not logged in is redirected to the Admin login page
    When a guest opens the Users page
    Then the Admin login page should be shown

  @users @224136B @TC_M4_UI_02
  Scenario: Admin sees only client accounts with all their details when the Users page is opened
    Given the admin is logged in to the Admin App
    And a new client user is registered
    When the admin opens the Users page
    Then the Users table should have the columns Username, Full Name, Email, Registered Date, Status and Action
    And the new client user should be listed with their details, the status Active and a Deactivate action
    And the admin account should not be listed on the Users page
    And Users should be highlighted in the navigation menu

  @users @224136B @TC_M4_UI_03
  Scenario: The Status column shows a green badge for Active users and a grey badge for Inactive users
    Given the admin is logged in to the Admin App
    And one deactivated and one active client user share the same name prefix
    When the admin opens the Users page
    And the admin searches the Users page for the shared name prefix
    Then the active client user should show a green Active badge
    And the deactivated client user should show a grey Inactive badge

  @users @224136B @TC_M4_UI_04
  Scenario: The users are sorted by Registered Date, newest first, and the Status filter is All when the page is first opened
    Given the admin is logged in to the Admin App
    And two new client users are registered one after the other
    When the admin opens the Users page
    Then the Status filter should show All
    And the users should be listed with the newest registration first

  @users @224136B @TC_M4_UI_05
  Scenario: Admin finds users by a partial, case-insensitive username or email when USE is entered in the search box
    Given the admin is logged in to the Admin App
    And a new client user whose username contains "use" is registered
    When the admin opens the Users page
    And the admin searches the Users page for "USE"
    Then every user on the page should contain "use" in the username or email
    And the new client user should be shown in the search result
    And the admin account should not be listed on the Users page

  @users @224136B @TC_M4_UI_06
  Scenario: The message No users found is shown when the search text matches no user
    Given the admin is logged in to the Admin App
    When the admin opens the Users page
    And the admin searches the Users page for "zzzzzz"
    Then the message "No users found" should be shown instead of the users

  @users @224136B @TC_M4_UI_07
  Scenario: Admin sees only Inactive users with an Activate action when the Status filter is Inactive
    Given the admin is logged in to the Admin App
    And one deactivated and one active client user share the same name prefix
    When the admin opens the Users page
    And the admin sets the Status filter of the Users page to "Inactive"
    Then only Inactive users should be listed, each with an Activate action
    And the deactivated client user should be in the list
    And the active client user should not be in the list

  @users @224136B @TC_M4_UI_08
  Scenario: The confirmation prompt Are you sure you want to deactivate is shown when admin clicks Deactivate
    Given the admin is logged in to the Admin App
    And a new client user is registered
    When the admin opens the Users page
    And the admin clicks Deactivate for the new client user
    Then the deactivation prompt should ask about the new client user with Cancel and Deactivate buttons

  @users @224136B @TC_M4_UI_09
  Scenario: The status changes to Inactive and the message User deactivated successfully is shown when admin confirms
    Given the admin is logged in to the Admin App
    And a new client user is registered
    When the admin opens the Users page
    And the admin clicks Deactivate for the new client user
    And the admin confirms the deactivation
    Then the page should show the message "User deactivated successfully."
    And the new client user should be shown as Inactive with an Activate action
    And the users list should show the new client user as "INACTIVE"

  @users @224136B @TC_M4_UI_10
  Scenario: The user stays Active and no message is shown when admin cancels the deactivation
    Given the admin is logged in to the Admin App
    And a new client user is registered
    When the admin opens the Users page
    And the admin clicks Deactivate for the new client user
    And the admin cancels the deactivation
    Then the prompt should close and no message should be shown
    And the new client user should still be shown as Active with a Deactivate action
    And the users list should show the new client user as "ACTIVE"

  @users @224136B @TC_M4_UI_11
  Scenario: The user becomes Active with no prompt and the message User activated successfully is shown
    Given the admin is logged in to the Admin App
    And a new client user is registered and already deactivated
    When the admin opens the Users page
    And the admin clicks Activate for the new client user
    Then the page should show the message "User activated successfully."
    And no confirmation prompt should have been shown
    And the new client user should be shown as Active with a Deactivate action
    And the users list should show the new client user as "ACTIVE"

  @users @224136B @TC_M4_UI_12
  Scenario: A logged-in client is logged out with the inactive message when the admin has deactivated the account
    Given the admin is authenticated with the API
    And the seeded client has logged in to the Client App in the browser
    And the admin has deactivated the client account that is logged in
    When the deactivated client opens the My Purchases page
    Then the client should be logged out and sent to the Client login page with the message "Your account is inactive. Please contact support."

  @users @224136B @TC_M4_UI_13
  Scenario: The Client Users counts on the Dashboard match the Users page and change after a deactivation
    Given the admin is authenticated with the API
    And the admin is logged in to the Admin App
    And a new client user is registered
    When the admin opens the Dashboard
    And the admin notes the Client Users counts shown on the Dashboard
    And the admin notes how many users the Users page shows for the filters All, Active and Inactive
    Then the Dashboard Total, Active and Inactive counts should equal what the Users page showed
    When the admin has deactivated the new client user
    And the admin opens the Dashboard
    Then the Dashboard should show one less Active user, one more Inactive user and the same Total

  @users @224136B @TC_M4_UI_14
  Scenario: The Low stock count on the Dashboard counts plants with a quantity below 5
    Given the admin is authenticated with the API
    And the admin is logged in to the Admin App
    When the admin opens the Dashboard
    And the admin notes the Low stock count shown on the Dashboard
    And plants with a quantity of 0, 4 and 5 have been added
    And the admin opens the Dashboard
    Then the Low stock count should be 2 higher, counting the plants with 0 and 4 but not the one with 5

  @users @224136B @TC_M4_UI_15
  Scenario: The Total sales and Total revenue on the Dashboard match the sales list
    Given the admin is authenticated with the API
    And the admin is logged in to the Admin App
    When the admin has sold 2 units of a new plant priced 25.50
    And the admin opens the Dashboard
    Then the Dashboard Total sales and Total revenue should match the sales list, with the revenue shown to two decimals
