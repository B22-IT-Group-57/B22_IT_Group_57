@ui
Feature: Known bugs in the Admin Users and Dashboard screens
  These scenarios check the correct behaviour, so they fail while the bug is still in the app.

  # The link in the Client Users card is named View users, so it must open the Users page.
  @users @224136B @extra @bug @BUG_015
  Scenario: The View users link on the Dashboard opens the Users page
    Given the admin is logged in to the Admin App
    When the admin opens the Dashboard
    And the admin clicks View users on the Dashboard
    Then the admin should be taken to the Users page
