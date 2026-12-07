Feature: UC-8 Dismiss an Alert
  A user can dismiss an alert, removing it from their alert list (FR-16).

  Scenario: User dismisses an alert
    Given "alice" has an alert for "AAPL"
    When she dismisses it
    Then it no longer appears in her alert list
