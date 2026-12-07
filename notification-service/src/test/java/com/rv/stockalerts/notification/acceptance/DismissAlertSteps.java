package com.rv.stockalerts.notification.acceptance;

import com.rv.stockalerts.notification.alert.Alert;
import com.rv.stockalerts.notification.alert.AlertRepository;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class DismissAlertSteps {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AlertRepository alertRepository;

    private String username;
    private Long alertId;

    @Before
    public void cleanDatabase() {
        alertRepository.deleteAll();
    }

    @Given("{string} has an alert for {string}")
    public void userHasAnAlert(String username, String symbol) {
        this.username = username;
        Alert alert = alertRepository.save(new Alert(1L, username, symbol, "PRICE_BELOW",
                new BigDecimal("180.00"), new BigDecimal("179.50"), Instant.now()));
        alertId = alert.getId();
    }

    @When("she dismisses it")
    public void sheDismissesIt() throws Exception {
        mockMvc.perform(delete("/api/alerts/{id}", alertId)).andExpect(status().isNoContent());
    }

    @Then("it no longer appears in her alert list")
    public void itNoLongerAppears() throws Exception {
        mockMvc.perform(get("/api/alerts").param("username", username))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }
}
