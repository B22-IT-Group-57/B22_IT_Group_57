@api @setup
Feature: Application Availability

  Scenario: The QA Training App is reachable
    When I send a health check request
    Then the response status code should be 200
    And the application status should be "UP"
