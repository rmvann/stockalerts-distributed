package com.rv.stockalerts.notification.alert;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AlertController.class)
class AlertControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AlertService alertService;

    @Test
    void listReturnsUsersAlerts() throws Exception {
        Alert alert = new Alert(1L, "alice", "AAPL", "PRICE_BELOW", new BigDecimal("180"),
                new BigDecimal("179.5"), Instant.parse("2026-12-07T10:00:00Z"));
        when(alertService.findByUsername("alice")).thenReturn(List.of(alert));

        mockMvc.perform(get("/api/alerts").param("username", "alice"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].symbol").value("AAPL"))
                .andExpect(jsonPath("$[0].price").value(179.5));
    }

    @Test
    void listWithBlankUsernameIsBadRequest() throws Exception {
        when(alertService.findByUsername("")).thenThrow(new IllegalArgumentException("Username is required"));

        mockMvc.perform(get("/api/alerts").param("username", ""))
                .andExpect(status().isBadRequest());
    }

    @Test
    void dismissReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/alerts/3")).andExpect(status().isNoContent());

        verify(alertService).dismiss(3L);
    }

    @Test
    void dismissUnknownAlertReturnsNotFound() throws Exception {
        doThrow(new AlertNotFoundException(9L)).when(alertService).dismiss(9L);

        mockMvc.perform(delete("/api/alerts/9")).andExpect(status().isNotFound());
    }
}
