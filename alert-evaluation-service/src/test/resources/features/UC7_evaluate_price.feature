Feature: UC-7 Evaluate a Price and Trigger Alerts
  Each valid price update is checked against the ACTIVE rules for its symbol;
  a rule whose condition is met fires once and becomes TRIGGERED (FR-11, FR-12, FR-13, FR-14).

  Scenario: A rule triggers once
    Given "alice" has an ACTIVE rule "AAPL" "PRICE_BELOW" 180.00
    When the price of "AAPL" is 179.50
    Then an alert is created for "alice" with price 179.50
    And the rule status is "TRIGGERED"
    When the price of "AAPL" is 178.00
    Then no new alert is created

  Scenario: Invalid price is ignored
    Given "alice" has an ACTIVE rule "AAPL" "PRICE_BELOW" 180.00
    When the price of "AAPL" is 0
    Then no alert is created
