Feature: UC-9 Re-activate a Triggered Rule
  A TRIGGERED rule set back to ACTIVE is evaluated again (FR-17, FR-15).
  The re-activation arrives here as a rule.changed event from the Watchlist Service.

  Scenario: A re-activated rule can trigger again
    Given "alice" has a TRIGGERED rule "AAPL" "PRICE_BELOW" 180.00
    When she re-activates it
    And the price of "AAPL" is 179.00
    Then a new alert is created
