package com.rv.stockalerts.watchlist.acceptance;

import com.rv.stockalerts.watchlist.messaging.RuleEventPublisher;
import com.rv.stockalerts.watchlist.notification.NotificationClient;
import com.rv.stockalerts.watchlist.rule.Condition;
import com.rv.stockalerts.watchlist.rule.Rule;
import com.rv.stockalerts.watchlist.rule.RuleRepository;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Steps used by more than one feature.
 */
public class CommonSteps {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RuleRepository ruleRepository;

    @Autowired
    private NotificationClient notificationClient;

    @Autowired
    private RuleEventPublisher ruleEventPublisher;

    @Autowired
    private ScenarioContext context;

    @Before
    public void resetState() {
        ruleRepository.deleteAll();
        reset(notificationClient, ruleEventPublisher);
        when(notificationClient.findAlerts(anyString())).thenReturn(List.of());
    }

    @Given("I am acting as {string}")
    public void iAmActingAs(String username) {
        context.username = username;
    }

    @Given("{string} has an ACTIVE rule for {string}")
    public void userHasAnActiveRule(String username, String symbol) {
        Rule rule = ruleRepository.save(new Rule(username, symbol, Condition.PRICE_BELOW, new BigDecimal("180.00")));
        context.username = username;
        context.ruleId = rule.getId();
    }

    @When("I view {word}'s page")
    public void iViewUsersPage(String username) throws Exception {
        context.lastResult = mockMvc.perform(get("/").param("username", username))
                .andExpect(status().isOk())
                .andReturn();
    }
}
