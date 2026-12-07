package com.rv.stockalerts.watchlist.web;

import com.rv.stockalerts.watchlist.notification.AlertView;
import com.rv.stockalerts.watchlist.notification.AlertsUnavailableException;
import com.rv.stockalerts.watchlist.notification.NotificationClient;
import com.rv.stockalerts.watchlist.rule.InvalidRuleException;
import com.rv.stockalerts.watchlist.rule.InvalidStatusChangeException;
import com.rv.stockalerts.watchlist.rule.RuleForm;
import com.rv.stockalerts.watchlist.rule.RuleService;
import com.rv.stockalerts.watchlist.rule.RuleStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static com.rv.stockalerts.watchlist.rule.TestRules.rule;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(WatchlistPageController.class)
class WatchlistPageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RuleService ruleService;

    @MockitoBean
    private NotificationClient notificationClient;

    @Test
    void pageWithoutUserShowsUserList() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("alice")))
                .andExpect(content().string(containsString("carol")))
                .andExpect(content().string(not(containsString("Active rules"))));
        verify(ruleService, never()).findByUsername(any());
    }

    @Test
    void pageForUserSplitsRulesAndShowsAlerts() throws Exception {
        when(ruleService.findByUsername("alice")).thenReturn(List.of(
                rule(1L, "alice", "AAPL", RuleStatus.ACTIVE),
                rule(2L, "alice", "MSFT", RuleStatus.PAUSED),
                rule(3L, "alice", "TSLA", RuleStatus.TRIGGERED)));
        when(notificationClient.findAlerts("alice")).thenReturn(List.of(new AlertView(9L, 3L, "alice", "TSLA",
                "PRICE_BELOW", new BigDecimal("180"), new BigDecimal("175.25"), Instant.parse("2026-12-07T10:00:00Z"))));

        mockMvc.perform(get("/").param("username", "alice"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("activeRules", hasSize(2)))
                .andExpect(model().attribute("triggeredRules", hasSize(1)))
                .andExpect(content().string(containsString("175.25")))
                .andExpect(content().string(containsString("2026-12-07 10:00:00")));
    }

    @Test
    void pageShowsRulesWhenAlertsAreUnavailable() throws Exception {
        when(ruleService.findByUsername("alice")).thenReturn(List.of(rule(1L, "alice", "AAPL", RuleStatus.ACTIVE)));
        when(notificationClient.findAlerts("alice")).thenThrow(new AlertsUnavailableException("down", null));

        mockMvc.perform(get("/").param("username", "alice"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("AAPL")))
                .andExpect(content().string(containsString("Alerts are unavailable right now.")));
    }

    @Test
    void unknownUserIsTreatedAsNoSelection() throws Exception {
        mockMvc.perform(get("/").param("username", "mallory"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("username", (Object) null));
        verify(ruleService, never()).findByUsername(any());
    }

    @Test
    void createRuleRedirectsToUsersPage() throws Exception {
        mockMvc.perform(post("/rules").param("username", "alice").param("symbol", "AAPL")
                        .param("condition", "PRICE_BELOW").param("threshold", "180.00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/?username=alice"));
        verify(ruleService).create(new RuleForm("alice", "AAPL",
                com.rv.stockalerts.watchlist.rule.Condition.PRICE_BELOW, new BigDecimal("180.00")));
    }

    @Test
    void createInvalidRuleShowsErrors() throws Exception {
        when(ruleService.create(any())).thenThrow(new InvalidRuleException(List.of("Threshold must be greater than 0")));

        mockMvc.perform(post("/rules").param("username", "alice").param("symbol", "AAPL")
                        .param("condition", "PRICE_BELOW").param("threshold", "0"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("errors"))
                .andExpect(content().string(containsString("Threshold must be greater than 0")));
    }

    @Test
    void createWithNonNumericThresholdShowsErrors() throws Exception {
        mockMvc.perform(post("/rules").param("username", "alice").param("symbol", "AAPL")
                        .param("condition", "PRICE_BELOW").param("threshold", "abc"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("errors"));
        verify(ruleService, never()).create(any());
    }

    @Test
    void pauseChangesStatus() throws Exception {
        mockMvc.perform(post("/rules/1/pause").param("username", "alice"))
                .andExpect(redirectedUrl("/?username=alice"))
                .andExpect(flash().attribute("message", "Rule paused."));
        verify(ruleService).changeStatus(1L, RuleStatus.PAUSED);
    }

    @Test
    void resumeAndReactivateSetActive() throws Exception {
        mockMvc.perform(post("/rules/1/resume").param("username", "alice")).andExpect(redirectedUrl("/?username=alice"));
        mockMvc.perform(post("/rules/2/reactivate").param("username", "alice")).andExpect(redirectedUrl("/?username=alice"));

        verify(ruleService).changeStatus(1L, RuleStatus.ACTIVE);
        verify(ruleService).changeStatus(2L, RuleStatus.ACTIVE);
    }

    @Test
    void invalidStatusChangeShowsError() throws Exception {
        when(ruleService.changeStatus(1L, RuleStatus.PAUSED))
                .thenThrow(new InvalidStatusChangeException(1L, RuleStatus.TRIGGERED, RuleStatus.PAUSED));

        mockMvc.perform(post("/rules/1/pause").param("username", "alice"))
                .andExpect(flash().attributeExists("error"));
    }

    @Test
    void deleteRemovesRule() throws Exception {
        mockMvc.perform(post("/rules/1/delete").param("username", "alice"))
                .andExpect(redirectedUrl("/?username=alice"))
                .andExpect(flash().attribute("message", "Rule deleted."));
        verify(ruleService).delete(1L);
    }

    @Test
    void dismissAlertCallsNotificationService() throws Exception {
        mockMvc.perform(post("/alerts/9/dismiss").param("username", "alice"))
                .andExpect(redirectedUrl("/?username=alice"))
                .andExpect(flash().attribute("message", "Alert dismissed."));
        verify(notificationClient).dismiss(9L);
    }

    @Test
    void dismissAlertShowsErrorWhenNotificationServiceIsDown() throws Exception {
        doThrow(new AlertsUnavailableException("down", null)).when(notificationClient).dismiss(9L);

        mockMvc.perform(post("/alerts/9/dismiss").param("username", "alice"))
                .andExpect(flash().attributeExists("error"));
    }
}
