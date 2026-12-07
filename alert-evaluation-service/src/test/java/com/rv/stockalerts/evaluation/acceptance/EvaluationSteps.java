package com.rv.stockalerts.evaluation.acceptance;

import com.rv.stockalerts.evaluation.messaging.AlertPublisher;
import com.rv.stockalerts.evaluation.messaging.AlertTriggeredEvent;
import com.rv.stockalerts.evaluation.messaging.PriceUpdatedEvent;
import com.rv.stockalerts.evaluation.messaging.PriceUpdatedListener;
import com.rv.stockalerts.evaluation.messaging.RuleChangedEvent;
import com.rv.stockalerts.evaluation.messaging.RuleEventListener;
import com.rv.stockalerts.evaluation.rule.InMemoryRuleStore;
import com.rv.stockalerts.evaluation.rule.Rule;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mockingDetails;
import static org.mockito.Mockito.reset;

/**
 * Steps for UC-4 (pause), UC-7 (evaluate and trigger) and UC-9 (re-activate).
 * Rule changes arrive as rule.changed events and prices as price.updated events, just as from RabbitMQ.
 */
public class EvaluationSteps {

    private static final long RULE_ID = 1L;

    @Autowired
    private RuleEventListener ruleEventListener;

    @Autowired
    private PriceUpdatedListener priceUpdatedListener;

    @Autowired
    private InMemoryRuleStore ruleStore;

    @Autowired
    private AlertPublisher alertPublisher;

    private RuleChangedEvent rule;
    private int alertsBeforeLastPrice;

    @Before
    public void resetState() {
        ruleStore.clear();
        reset(alertPublisher);
    }

    @Given("{string} has a(n) {word} rule {string} {string} {bigdecimal}")
    public void userHasRule(String username, String status, String symbol, String condition, BigDecimal threshold) {
        rule = new RuleChangedEvent(RULE_ID, username, symbol, condition, threshold, status);
        ruleEventListener.onRuleChanged(rule);
    }

    @When("she re-activates it")
    public void sheReactivatesIt() {
        rule = new RuleChangedEvent(rule.ruleId(), rule.username(), rule.symbol(), rule.condition(),
                rule.threshold(), "ACTIVE");
        ruleEventListener.onRuleChanged(rule);
    }

    @When("the price of {string} is {bigdecimal}")
    public void thePriceIs(String symbol, BigDecimal price) {
        alertsBeforeLastPrice = publishedAlerts().size();
        priceUpdatedListener.receive(new PriceUpdatedEvent(symbol, price, null, Instant.now()));
    }

    @Then("no alert is created")
    public void noAlertIsCreated() {
        assertThat(publishedAlerts()).isEmpty();
    }

    @Then("no new alert is created")
    public void noNewAlertIsCreated() {
        assertThat(alertsFromLastPrice()).isEmpty();
    }

    @Then("a new alert is created")
    public void aNewAlertIsCreated() {
        assertThat(alertsFromLastPrice()).hasSize(1);
    }

    @Then("an alert is created for {string} with price {bigdecimal}")
    public void anAlertIsCreatedFor(String username, BigDecimal price) {
        List<AlertTriggeredEvent> alerts = alertsFromLastPrice();
        assertThat(alerts).hasSize(1);
        AlertTriggeredEvent alert = alerts.getFirst();
        assertThat(alert.username()).isEqualTo(username);
        assertThat(alert.price()).isEqualByComparingTo(price);
        assertThat(alert.symbol()).isEqualTo(rule.symbol());
        assertThat(alert.condition()).isEqualTo(rule.condition());
        assertThat(alert.threshold()).isEqualByComparingTo(rule.threshold());
        assertThat(alert.triggeredAt()).isNotNull();
    }

    @Then("the rule status is {string}")
    public void theRuleStatusIs(String status) {
        assertThat(ruleStore.findById(RULE_ID)).get()
                .extracting(Rule::status)
                .hasToString(status);
    }

    private List<AlertTriggeredEvent> alertsFromLastPrice() {
        List<AlertTriggeredEvent> all = publishedAlerts();
        return all.subList(alertsBeforeLastPrice, all.size());
    }

    private List<AlertTriggeredEvent> publishedAlerts() {
        return mockingDetails(alertPublisher).getInvocations().stream()
                .filter(invocation -> invocation.getMethod().getName().equals("publish"))
                .map(invocation -> (AlertTriggeredEvent) invocation.getArgument(0))
                .toList();
    }
}
