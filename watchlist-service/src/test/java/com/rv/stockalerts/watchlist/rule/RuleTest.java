package com.rv.stockalerts.watchlist.rule;

import org.junit.jupiter.api.Test;

import static com.rv.stockalerts.watchlist.rule.TestRules.rule;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RuleTest {

    @Test
    void newRuleIsActive() {
        assertThat(new Rule("alice", "AAPL", Condition.PRICE_ABOVE, java.math.BigDecimal.ONE).getStatus())
                .isEqualTo(RuleStatus.ACTIVE);
    }

    @Test
    void activeRuleCanBePausedAndTriggered() {
        assertThat(rule(1L, "alice", "AAPL", RuleStatus.ACTIVE).canChangeTo(RuleStatus.PAUSED)).isTrue();
        assertThat(rule(1L, "alice", "AAPL", RuleStatus.ACTIVE).canChangeTo(RuleStatus.TRIGGERED)).isTrue();
    }

    @Test
    void pausedAndTriggeredRulesCanOnlyBecomeActive() {
        assertThat(rule(1L, "alice", "AAPL", RuleStatus.PAUSED).canChangeTo(RuleStatus.ACTIVE)).isTrue();
        assertThat(rule(1L, "alice", "AAPL", RuleStatus.TRIGGERED).canChangeTo(RuleStatus.ACTIVE)).isTrue();
        assertThat(rule(1L, "alice", "AAPL", RuleStatus.PAUSED).canChangeTo(RuleStatus.TRIGGERED)).isFalse();
        assertThat(rule(1L, "alice", "AAPL", RuleStatus.TRIGGERED).canChangeTo(RuleStatus.PAUSED)).isFalse();
    }

    @Test
    void changeStatusRejectsInvalidChange() {
        Rule rule = rule(1L, "alice", "AAPL", RuleStatus.TRIGGERED);

        assertThatThrownBy(() -> rule.changeStatus(RuleStatus.PAUSED))
                .isInstanceOf(InvalidStatusChangeException.class);
        assertThat(rule.getStatus()).isEqualTo(RuleStatus.TRIGGERED);
    }
}
