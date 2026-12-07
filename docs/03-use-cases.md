# Use Cases — Stock Alert System

## Actors
| Actor | Description |
|---|---|
| User | Creates and manages alert rules, views and dismisses alerts |
| Finnhub | External API that provides stock prices |
| System | Fetches prices, evaluates rules and creates alerts automatically |

## Rule statuses
- **ACTIVE:** evaluated against every price update for its symbol
- **PAUSED:** shown in the active list, but not evaluated and not polled
- **TRIGGERED:** its condition was met once; it no longer fires until re-activated

## Conditions
- **PRICE_ABOVE:** price is greater than or equal to the threshold
- **PRICE_BELOW:** price is less than or equal to the threshold
- **PERCENT_CHANGE:** price has moved at least the threshold percent from the previous close, in either direction

---

## UC-1 Select Acting User
**Actor:** User
**Requirements:** FR-1

**Main flow:**
1. User opens the web page.
2. System shows a list of sample usernames.
3. User selects a username.
4. System shows that user's rules and alerts (UC-3).

**Alternate flows:**
- 3a. User selects a different username at any time → system shows that user's page.

```gherkin
Scenario: Selecting a user shows their rules
  Given the application is running with sample data
  When I select the user "alice"
  Then I see alice's rules
```

---

## UC-2 Create a Rule
**Actor:** User
**Requirements:** FR-4, FR-8, FR-9, FR-15

**Main flow:**
1. User enters a symbol, chooses a condition and enters a threshold.
2. System validates the input.
3. System saves the rule with status ACTIVE.
4. System starts fetching prices for the symbol (if not already) and starts evaluating the rule.
5. The rule appears in the user's active list.

**Alternate flows:**
- 2a. Symbol is empty, condition is missing, or threshold is 0 or less → system shows an error and saves nothing.

```gherkin
Scenario: User creates a rule
  Given I am acting as "alice"
  When I create a rule "AAPL" "PRICE_BELOW" 180.00
  Then the rule appears in my active list with status "ACTIVE"

Scenario: Invalid threshold is rejected
  Given I am acting as "alice"
  When I create a rule "AAPL" "PRICE_BELOW" 0
  Then I see an error
  And no rule is created
```

---

## UC-3 View Rules and Alerts
**Actor:** User
**Requirements:** FR-2, FR-3, FR-14, NFR-5

**Main flow:**
1. System shows the user's page with three sections:
    - **Active rules:** ACTIVE and PAUSED rules, with their status
    - **Triggered rules:** rules that have fired
    - **Alerts:** newest first, each with symbol, condition, threshold, triggering price and time
2. The page refreshes automatically so new alerts appear.

**Alternate flows:**
- 1a. The alerts cannot be loaded → system still shows the rules, with the message "Alerts are unavailable right now."

```gherkin
Scenario: Rules are shown when alerts are unavailable
  Given "alice" has an ACTIVE rule for "AAPL"
  And alerts cannot be loaded
  When I view alice's page
  Then I see the "AAPL" rule
  And I see "Alerts are unavailable right now."
```

---

## UC-4 Pause or Resume a Rule
**Actor:** User
**Requirements:** FR-6, FR-10, FR-15

**Main flow (pause):**
1. User chooses to pause an ACTIVE rule.
2. System sets the rule to PAUSED. It stays in the active list.
3. System stops evaluating the rule, and stops fetching the symbol's price if no other ACTIVE rule uses it.

**Main flow (resume):**
1. User chooses to resume a PAUSED rule.
2. System sets the rule to ACTIVE.
3. System starts evaluating the rule again, and fetching the symbol's price if needed.

```gherkin
Scenario: A paused rule does not trigger
  Given "alice" has a PAUSED rule "AAPL" "PRICE_BELOW" 180.00
  When the price of "AAPL" is 175.00
  Then no alert is created
```

---

## UC-5 Delete a Rule
**Actor:** User
**Requirements:** FR-5, FR-15

**Main flow:**
1. User chooses to delete a rule.
2. System removes the rule.
3. System stops evaluating it, and stops fetching the symbol's price if no other ACTIVE rule uses it.

**Postcondition:** Existing alerts for the rule remain in the alert list.

```gherkin
Scenario: User deletes a rule
  Given "alice" has an ACTIVE rule for "AAPL"
  When she deletes the rule
  Then the rule no longer appears in her lists
```

---

## UC-6 Fetch Stock Prices
**Actor:** System, Finnhub
**Requirements:** FR-7, NFR-6

**Main flow:**
1. Every 30 seconds, the system finds the symbols that have at least one ACTIVE rule.
2. For each symbol, the system requests the current price and previous close from Finnhub.
3. The system publishes each price for evaluation (UC-7).

**Alternate flows:**
- 1a. No symbols have ACTIVE rules → no requests are made.
- 2a. Finnhub fails or limits requests → the system skips that symbol this round and tries again next round.

```gherkin
Scenario: Only symbols with active rules are fetched
  Given an ACTIVE rule for "AAPL"
  And a PAUSED rule for "TSLA"
  When prices are fetched
  Then a price is requested for "AAPL"
  And no price is requested for "TSLA"
```

---

## UC-7 Evaluate a Price and Trigger Alerts
**Actor:** System
**Requirements:** FR-11, FR-12, FR-13, FR-14

**Main flow:**
1. System receives a price update for a symbol.
2. System checks that the price is valid (present and greater than 0).
3. For each rule on that symbol, system checks that the rule is ACTIVE.
4. System checks whether the rule's condition is met.
5. If it is, system marks the rule TRIGGERED and creates an alert with the symbol, condition, threshold, price and time.

**Alternate flows:**
- 2a. Price is missing or 0 → the update is ignored.
- 3a. Rule is PAUSED or TRIGGERED → it is skipped.
- 4a. Condition is not met → nothing happens; the rule stays ACTIVE.

```gherkin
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
```

---

## UC-8 Dismiss an Alert
**Actor:** User
**Requirements:** FR-16

**Main flow:**
1. User chooses to dismiss an alert.
2. System removes it from the user's alert list.

```gherkin
Scenario: User dismisses an alert
  Given "alice" has an alert for "AAPL"
  When she dismisses it
  Then it no longer appears in her alert list
```

---

## UC-9 Re-activate a Triggered Rule
**Actor:** User
**Requirements:** FR-17, FR-15

**Main flow:**
1. User chooses to re-activate a TRIGGERED rule.
2. System sets the rule to ACTIVE.
3. System starts evaluating it again, and fetching the symbol's price if needed.

```gherkin
Scenario: A re-activated rule can trigger again
  Given "alice" has a TRIGGERED rule "AAPL" "PRICE_BELOW" 180.00
  When she re-activates it
  And the price of "AAPL" is 179.00
  Then a new alert is created
```
---

![Use Case Diagram](uml-diagrams/use-case-image.png)

---

## Traceability
| Requirement | Use case |
|---|---|
| FR-1 | UC-1 |
| FR-2, FR-3, FR-14 | UC-3 |
| FR-4, FR-8, FR-9 | UC-2 |
| FR-5 | UC-5 |
| FR-6, FR-10 | UC-4 |
| FR-7 | UC-6 |
| FR-11, FR-12, FR-13 | UC-7 |
| FR-15 | UC-2, UC-4, UC-5, UC-9 |
| FR-16 | UC-8 |
| FR-17 | UC-9 |
| NFR-5 | UC-3 |
| NFR-6 | UC-6 |