package com.rv.stockalerts.watchlist.acceptance;

import com.rv.stockalerts.watchlist.messaging.RuleEventPublisher;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * UC-5 Delete a Rule.
 */
public class DeleteRuleSteps {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RuleEventPublisher ruleEventPublisher;

    @Autowired
    private ScenarioContext context;

    @When("she deletes the rule")
    public void sheDeletesTheRule() throws Exception {
        mockMvc.perform(delete("/api/rules/{id}", context.ruleId)).andExpect(status().isNoContent());
    }

    @Then("the rule no longer appears in her lists")
    public void theRuleNoLongerAppears() throws Exception {
        mockMvc.perform(get("/api/rules").param("username", context.username))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
        var page = mockMvc.perform(get("/").param("username", context.username)).andReturn();
        assertThat((List<?>) page.getModelAndView().getModel().get("activeRules")).isEmpty();
        assertThat((List<?>) page.getModelAndView().getModel().get("triggeredRules")).isEmpty();
        verify(ruleEventPublisher).publishRuleDeleted(context.ruleId);
    }
}
