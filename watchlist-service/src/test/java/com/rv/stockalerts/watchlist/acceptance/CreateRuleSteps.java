package com.rv.stockalerts.watchlist.acceptance;

import com.rv.stockalerts.watchlist.messaging.RuleEventPublisher;
import com.rv.stockalerts.watchlist.rule.Rule;
import com.rv.stockalerts.watchlist.rule.RuleRepository;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/**
 * UC-2 Create a Rule.
 */
public class CreateRuleSteps {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RuleRepository ruleRepository;

    @Autowired
    private RuleEventPublisher ruleEventPublisher;

    @Autowired
    private ScenarioContext context;

    @When("I create a rule {string} {string} {bigdecimal}")
    public void iCreateARule(String symbol, String condition, BigDecimal threshold) throws Exception {
        context.lastResult = mockMvc.perform(post("/rules")
                        .param("username", context.username)
                        .param("symbol", symbol)
                        .param("condition", condition)
                        .param("threshold", threshold.toPlainString()))
                .andReturn();
    }

    @Then("the rule appears in my active list with status {string}")
    @SuppressWarnings("unchecked")
    public void theRuleAppearsInMyActiveList(String status) throws Exception {
        var page = mockMvc.perform(get("/").param("username", context.username)).andReturn();
        List<Rule> active = (List<Rule>) page.getModelAndView().getModel().get("activeRules");
        assertThat(active).hasSize(1);
        assertThat(active.getFirst().getStatus().name()).isEqualTo(status);
        verify(ruleEventPublisher).publishRuleChanged(any(Rule.class));
    }

    @Then("I see an error")
    public void iSeeAnError() throws Exception {
        assertThat(context.lastResult.getModelAndView().getModel()).containsKey("errors");
        assertThat(context.lastResult.getResponse().getContentAsString())
                .contains("Threshold must be greater than 0");
    }

    @Then("no rule is created")
    public void noRuleIsCreated() {
        assertThat(ruleRepository.count()).isZero();
    }
}
