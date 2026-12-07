package com.rv.stockalerts.watchlist.acceptance;

import io.cucumber.spring.ScenarioScope;
import org.springframework.stereotype.Component;
import org.springframework.test.web.servlet.MvcResult;

/**
 * State shared between the step classes of one scenario.
 */
@Component
@ScenarioScope
public class ScenarioContext {

    String username;
    Long ruleId;
    MvcResult lastResult;
}
