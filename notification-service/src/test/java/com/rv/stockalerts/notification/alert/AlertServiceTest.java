package com.rv.stockalerts.notification.alert;

import com.rv.stockalerts.notification.messaging.AlertTriggeredEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AlertServiceTest {

    @Mock
    private AlertRepository alertRepository;

    @InjectMocks
    private AlertService alertService;

    private final AlertTriggeredEvent event = new AlertTriggeredEvent(1L, "alice", "AAPL", "PRICE_BELOW",
            new BigDecimal("180.00"), new BigDecimal("179.50"), Instant.parse("2026-12-07T10:00:00Z"));

    @Test
    void storeSavesAlertWithEventData() {
        when(alertRepository.save(any(Alert.class))).thenAnswer(invocation -> invocation.getArgument(0));

        alertService.store(event);

        ArgumentCaptor<Alert> captor = ArgumentCaptor.forClass(Alert.class);
        verify(alertRepository).save(captor.capture());
        Alert saved = captor.getValue();
        assertThat(saved.getUsername()).isEqualTo("alice");
        assertThat(saved.getSymbol()).isEqualTo("AAPL");
        assertThat(saved.getCondition()).isEqualTo("PRICE_BELOW");
        assertThat(saved.getThreshold()).isEqualByComparingTo("180.00");
        assertThat(saved.getPrice()).isEqualByComparingTo("179.50");
        assertThat(saved.getTriggeredAt()).isEqualTo(event.triggeredAt());
    }

    @Test
    void storeRejectsIncompleteEvent() {
        AlertTriggeredEvent noPrice = new AlertTriggeredEvent(1L, "alice", "AAPL", "PRICE_BELOW",
                new BigDecimal("180.00"), null, Instant.now());

        assertThatThrownBy(() -> alertService.store(noPrice)).isInstanceOf(IllegalArgumentException.class);
        verify(alertRepository, never()).save(any());
    }

    @Test
    void findByUsernameReturnsAlertsFromRepository() {
        Alert alert = new Alert(1L, "alice", "AAPL", "PRICE_BELOW", BigDecimal.TEN, BigDecimal.ONE, Instant.now());
        when(alertRepository.findByUsernameOrderByTriggeredAtDesc("alice")).thenReturn(List.of(alert));

        assertThat(alertService.findByUsername("alice")).containsExactly(alert);
    }

    @Test
    void findByUsernameRejectsBlankUsername() {
        assertThatThrownBy(() -> alertService.findByUsername(" ")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void dismissDeletesExistingAlert() {
        when(alertRepository.existsById(5L)).thenReturn(true);

        alertService.dismiss(5L);

        verify(alertRepository).deleteById(5L);
    }

    @Test
    void dismissThrowsWhenAlertDoesNotExist() {
        when(alertRepository.existsById(5L)).thenReturn(false);

        assertThatThrownBy(() -> alertService.dismiss(5L)).isInstanceOf(AlertNotFoundException.class);
        verify(alertRepository, never()).deleteById(any());
    }
}
