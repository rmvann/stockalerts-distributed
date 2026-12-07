Feature: UC-3 View Rules and Alerts
  The page shows active rules, triggered rules and alerts, and still shows rules
  when alerts cannot be loaded (FR-2, FR-3, FR-14, NFR-5).

  Scenario: Rules are shown when alerts are unavailable
    Given "alice" has an ACTIVE rule for "AAPL"
    And alerts cannot be loaded
    When I view alice's page
    Then I see the "AAPL" rule
    And I see "Alerts are unavailable right now."
