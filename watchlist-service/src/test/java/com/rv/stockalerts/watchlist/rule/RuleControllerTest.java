package com.rv.stockalerts.watchlist.rule;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static com.rv.stockalerts.watchlist.rule.TestRules.rule;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RuleController.class)
class RuleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RuleService ruleService;

    @Test
    void createReturnsCreatedRule() throws Exception {
        when(ruleService.create(any(RuleForm.class))).thenReturn(rule(7L, "alice", "AAPL", RuleStatus.ACTIVE));

        mockMvc.perform(post("/api/rules").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"alice","symbol":"AAPL","condition":"PRICE_BELOW","threshold":180.00}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/rules/7"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void createWithInvalidInputReturnsBadRequest() throws Exception {
        when(ruleService.create(any(RuleForm.class)))
                .thenThrow(new InvalidRuleException(List.of("Threshold must be greater than 0")));

        mockMvc.perform(post("/api/rules").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"alice","symbol":"AAPL","condition":"PRICE_BELOW","threshold":0}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0]").value("Threshold must be greater than 0"));
    }

    @Test
    void listReturnsUsersRules() throws Exception {
        when(ruleService.findByUsername("alice")).thenReturn(List.of(rule(1L, "alice", "AAPL", RuleStatus.PAUSED)));

        mockMvc.perform(get("/api/rules").param("username", "alice"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].symbol").value("AAPL"))
                .andExpect(jsonPath("$[0].status").value("PAUSED"));
    }

    @Test
    void changeStatusReturnsUpdatedRule() throws Exception {
        when(ruleService.changeStatus(1L, RuleStatus.PAUSED)).thenReturn(rule(1L, "alice", "AAPL", RuleStatus.PAUSED));

        mockMvc.perform(patch("/api/rules/1/status").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"PAUSED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PAUSED"));
    }

    @Test
    void invalidStatusChangeReturnsConflict() throws Exception {
        when(ruleService.changeStatus(1L, RuleStatus.PAUSED))
                .thenThrow(new InvalidStatusChangeException(1L, RuleStatus.TRIGGERED, RuleStatus.PAUSED));

        mockMvc.perform(patch("/api/rules/1/status").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"PAUSED\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void deleteReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/rules/1")).andExpect(status().isNoContent());

        verify(ruleService).delete(1L);
    }

    @Test
    void deleteUnknownRuleReturnsNotFound() throws Exception {
        doThrow(new RuleNotFoundException(9L)).when(ruleService).delete(9L);

        mockMvc.perform(delete("/api/rules/9")).andExpect(status().isNotFound());
    }

    @Test
    void activeSymbolsReturnsSymbols() throws Exception {
        when(ruleService.findActiveSymbols()).thenReturn(List.of("AAPL", "MSFT"));

        mockMvc.perform(get("/api/rules/active-symbols"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[1]").value("MSFT"));
    }

    @Test
    void activeRulesReturnsRules() throws Exception {
        when(ruleService.findActiveRules()).thenReturn(List.of(rule(1L, "bob", "TSLA", RuleStatus.ACTIVE)));

        mockMvc.perform(get("/api/rules/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username").value("bob"))
                .andExpect(jsonPath("$[0].condition").value("PRICE_BELOW"));
    }
}
