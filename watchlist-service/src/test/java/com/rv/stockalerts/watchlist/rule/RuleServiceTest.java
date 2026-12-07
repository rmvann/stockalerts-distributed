package com.rv.stockalerts.watchlist.rule;

import com.rv.stockalerts.watchlist.messaging.RuleEventPublisher;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static com.rv.stockalerts.watchlist.rule.TestRules.rule;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class RuleServiceTest {

    private static final jakarta.validation.ValidatorFactory VALIDATOR_FACTORY =
            Validation.buildDefaultValidatorFactory();

    private RuleRepository ruleRepository;
    private RuleEventPublisher eventPublisher;
    private RuleService ruleService;

    @BeforeEach
    void setUp() {
        ruleRepository = mock(RuleRepository.class);
        eventPublisher = mock(RuleEventPublisher.class);
        Validator validator = VALIDATOR_FACTORY.getValidator();
        ruleService = new RuleService(ruleRepository, eventPublisher, validator);
    }

    @AfterAll
    static void closeValidator() {
        VALIDATOR_FACTORY.close();
    }

    @Test
    void createSavesActiveRuleWithUppercaseSymbolAndPublishesEvent() {
        when(ruleRepository.save(any(Rule.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Rule rule = ruleService.create(new RuleForm("alice", " aapl ", Condition.PRICE_BELOW, new BigDecimal("180.00")));

        assertThat(rule.getSymbol()).isEqualTo("AAPL");
        assertThat(rule.getStatus()).isEqualTo(RuleStatus.ACTIVE);
        verify(eventPublisher).publishRuleChanged(rule);
    }

    @Test
    void createRejectsZeroThreshold() {
        RuleForm form = new RuleForm("alice", "AAPL", Condition.PRICE_BELOW, BigDecimal.ZERO);

        assertThatThrownBy(() -> ruleService.create(form))
                .isInstanceOf(InvalidRuleException.class)
                .hasMessageContaining("Threshold must be greater than 0");
        verify(ruleRepository, never()).save(any());
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void createRejectsEmptySymbolAndMissingCondition() {
        RuleForm form = new RuleForm("alice", " ", null, BigDecimal.TEN);

        assertThatThrownBy(() -> ruleService.create(form))
                .isInstanceOfSatisfying(InvalidRuleException.class, e -> assertThat(e.getErrors())
                        .containsExactly("Condition is required", "Symbol is required"));
        verify(ruleRepository, never()).save(any());
    }

    @Test
    void findByUsernameReturnsUsersRules() {
        Rule rule = rule(1L, "alice", "AAPL", RuleStatus.ACTIVE);
        when(ruleRepository.findByUsernameOrderByCreatedAtDesc("alice")).thenReturn(List.of(rule));

        assertThat(ruleService.findByUsername("alice")).containsExactly(rule);
    }

    @Test
    void findByUsernameRejectsBlankUsername() {
        assertThatThrownBy(() -> ruleService.findByUsername("")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void changeStatusPausesActiveRuleAndPublishesEvent() {
        Rule rule = rule(1L, "alice", "AAPL", RuleStatus.ACTIVE);
        when(ruleRepository.findById(1L)).thenReturn(Optional.of(rule));
        when(ruleRepository.save(rule)).thenReturn(rule);

        Rule changed = ruleService.changeStatus(1L, RuleStatus.PAUSED);

        assertThat(changed.getStatus()).isEqualTo(RuleStatus.PAUSED);
        verify(eventPublisher).publishRuleChanged(rule);
    }

    @Test
    void changeStatusReactivatesTriggeredRule() {
        Rule rule = rule(1L, "alice", "AAPL", RuleStatus.TRIGGERED);
        when(ruleRepository.findById(1L)).thenReturn(Optional.of(rule));
        when(ruleRepository.save(rule)).thenReturn(rule);

        assertThat(ruleService.changeStatus(1L, RuleStatus.ACTIVE).getStatus()).isEqualTo(RuleStatus.ACTIVE);
    }

    @Test
    void changeStatusThrowsWhenRuleNotFound() {
        when(ruleRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> ruleService.changeStatus(1L, RuleStatus.PAUSED))
                .isInstanceOf(RuleNotFoundException.class);
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void changeStatusRejectsInvalidTransition() {
        when(ruleRepository.findById(1L)).thenReturn(Optional.of(rule(1L, "alice", "AAPL", RuleStatus.TRIGGERED)));

        assertThatThrownBy(() -> ruleService.changeStatus(1L, RuleStatus.PAUSED))
                .isInstanceOf(InvalidStatusChangeException.class);
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void changeStatusRejectsTriggeredAsTarget() {
        assertThatThrownBy(() -> ruleService.changeStatus(1L, RuleStatus.TRIGGERED))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void deleteRemovesRuleAndPublishesEvent() {
        when(ruleRepository.existsById(1L)).thenReturn(true);

        ruleService.delete(1L);

        verify(ruleRepository).deleteById(1L);
        verify(eventPublisher).publishRuleDeleted(1L);
    }

    @Test
    void deleteThrowsWhenRuleNotFound() {
        when(ruleRepository.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> ruleService.delete(1L)).isInstanceOf(RuleNotFoundException.class);
        verify(ruleRepository, never()).deleteById(any());
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void findActiveSymbolsReturnsRepositoryResult() {
        when(ruleRepository.findActiveSymbols()).thenReturn(List.of("AAPL", "MSFT"));

        assertThat(ruleService.findActiveSymbols()).containsExactly("AAPL", "MSFT");
    }

    @Test
    void findActiveSymbolsIsEmptyWhenNoActiveRules() {
        when(ruleRepository.findActiveSymbols()).thenReturn(List.of());

        assertThat(ruleService.findActiveSymbols()).isEmpty();
    }

    @Test
    void findActiveRulesReturnsOnlyActiveRules() {
        Rule rule = rule(1L, "alice", "AAPL", RuleStatus.ACTIVE);
        when(ruleRepository.findByStatus(RuleStatus.ACTIVE)).thenReturn(List.of(rule));

        assertThat(ruleService.findActiveRules()).containsExactly(rule);
    }

    @Test
    void findActiveRulesIsEmptyWhenNoActiveRules() {
        when(ruleRepository.findByStatus(RuleStatus.ACTIVE)).thenReturn(List.of());

        assertThat(ruleService.findActiveRules()).isEmpty();
    }

    @Test
    void markTriggeredChangesActiveRuleWithoutPublishing() {
        Rule rule = rule(1L, "alice", "AAPL", RuleStatus.ACTIVE);
        when(ruleRepository.findById(1L)).thenReturn(Optional.of(rule));

        assertThat(ruleService.markTriggered(1L)).isTrue();

        assertThat(rule.getStatus()).isEqualTo(RuleStatus.TRIGGERED);
        verify(ruleRepository).save(rule);
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void markTriggeredIgnoresDeletedRule() {
        when(ruleRepository.findById(1L)).thenReturn(Optional.empty());

        assertThat(ruleService.markTriggered(1L)).isFalse();
        verify(ruleRepository, never()).save(any());
    }

    @Test
    void markTriggeredIgnoresPausedRule() {
        Rule rule = rule(1L, "alice", "AAPL", RuleStatus.PAUSED);
        when(ruleRepository.findById(1L)).thenReturn(Optional.of(rule));

        assertThat(ruleService.markTriggered(1L)).isFalse();
        assertThat(rule.getStatus()).isEqualTo(RuleStatus.PAUSED);
    }
}
