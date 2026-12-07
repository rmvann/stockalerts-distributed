package com.rv.stockalerts.watchlist.acceptance;

import com.rv.stockalerts.watchlist.rule.Condition;
import com.rv.stockalerts.watchlist.rule.Rule;
import com.rv.stockalerts.watchlist.rule.RuleRepository;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * UC-1 Select Acting User.
 */
public class SelectUserSteps {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RuleRepository ruleRepository;

    @Autowired
    private ScenarioContext context;

    @Given("the application is running with sample data")
    public void theApplicationIsRunningWithSampleData() {
        ruleRepository.save(new Rule("alice", "AAPL", Condition.PRICE_BELOW, new BigDecimal("180.00")));
        ruleRepository.save(new Rule("bob", "TSLA", Condition.PRICE_ABOVE, new BigDecimal("400.00")));
    }

    @When("I select the user {string}")
    public void iSelectTheUser(String username) throws Exception {
        context.lastResult = mockMvc.perform(get("/").param("username", username))
                .andExpect(status().isOk())
                .andReturn();
    }

    @Then("I see {word}'s rules")
    @SuppressWarnings("unchecked")
    public void iSeeUsersRules(String username) throws Exception {
        List<Rule> shown = (List<Rule>) context.lastResult.getModelAndView().getModel().get("activeRules");
        assertThat(shown).isNotEmpty().allMatch(rule -> rule.getUsername().equals(username));
        assertThat(context.lastResult.getModelAndView().getModel().get("username")).isEqualTo(username);
        String html = context.lastResult.getResponse().getContentAsString();
        assertThat(html).contains("AAPL").doesNotContain("TSLA");
    }
}
