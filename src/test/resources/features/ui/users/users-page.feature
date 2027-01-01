@ui
Feature: Admin Users page
  As an admin, I manage the client accounts on the Users page
  so that I can find a client and block or allow their access.

  @users @224136B @TC_M4_UI_01
  Scenario: A visitor who is not logged in is redirected to the Admin login page
    When a guest opens the Users page
    Then the Admin login page should be shown
