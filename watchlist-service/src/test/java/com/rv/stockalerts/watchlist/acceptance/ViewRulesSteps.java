package com.rv.stockalerts.watchlist.acceptance;

import com.rv.stockalerts.watchlist.notification.AlertsUnavailableException;
import com.rv.stockalerts.watchlist.notification.NotificationClient;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * UC-3 View Rules and Alerts.
 */
public class ViewRulesSteps {

    @Autowired
    private NotificationClient notificationClient;

    @Autowired
    private ScenarioContext context;

    @Given("alerts cannot be loaded")
    public void alertsCannotBeLoaded() {
        when(notificationClient.findAlerts(anyString()))
                .thenThrow(new AlertsUnavailableException("Notification Service is down", null));
    }

    @Then("I see the {string} rule")
    public void iSeeTheRule(String symbol) throws Exception {
        assertThat(context.lastResult.getResponse().getContentAsString()).contains(symbol);
    }

    @Then("I see {string}")
    public void iSee(String text) throws Exception {
        assertThat(context.lastResult.getResponse().getContentAsString()).contains(text);
    }
}
