package com.rv.stockalerts.evaluation.rule;

import org.junit.jupiter.api.Test;

import java.util.List;

import static com.rv.stockalerts.evaluation.TestData.rule;
import static com.rv.stockalerts.evaluation.rule.ConditionType.PRICE_BELOW;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InMemoryRuleStoreTest {

    private final InMemoryRuleStore store = new InMemoryRuleStore();

    @Test
    void saveAddsAndReplacesRule() {
        store.save(rule(1, "AAPL", PRICE_BELOW, "180", RuleStatus.ACTIVE));
        store.save(rule(1, "AAPL", PRICE_BELOW, "180", RuleStatus.PAUSED));

        assertThat(store.size()).isEqualTo(1);
        assertThat(store.findById(1L)).get().extracting(Rule::status).isEqualTo(RuleStatus.PAUSED);
    }

    @Test
    void saveRejectsRuleWithoutId() {
        assertThatThrownBy(() -> store.save(new Rule(null, "alice", "AAPL", PRICE_BELOW, null, RuleStatus.ACTIVE)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void loadAllKeepsRulesAlreadyReceivedThroughEvents() {
        store.save(rule(1, "AAPL", PRICE_BELOW, "180", RuleStatus.PAUSED));

        store.loadAll(List.of(rule(1, "AAPL", PRICE_BELOW, "180", RuleStatus.ACTIVE),
                rule(2, "MSFT", PRICE_BELOW, "300", RuleStatus.ACTIVE)));

        assertThat(store.size()).isEqualTo(2);
        assertThat(store.findById(1L)).get().extracting(Rule::status).isEqualTo(RuleStatus.PAUSED);
    }

    @Test
    void removeDeletesRule() {
        store.save(rule(1, "AAPL", PRICE_BELOW, "180", RuleStatus.ACTIVE));

        store.remove(1L);

        assertThat(store.findById(1L)).isEmpty();
    }

    @Test
    void findBySymbolIgnoresCaseAndOtherSymbols() {
        store.save(rule(1, "AAPL", PRICE_BELOW, "180", RuleStatus.ACTIVE));
        store.save(rule(2, "MSFT", PRICE_BELOW, "300", RuleStatus.ACTIVE));

        assertThat(store.findBySymbol("aapl")).extracting(Rule::id).containsExactly(1L);
        assertThat(store.findBySymbol(null)).isEmpty();
    }

    @Test
    void markTriggeredChangesActiveRuleOnlyOnce() {
        Rule rule = rule(1, "AAPL", PRICE_BELOW, "180", RuleStatus.ACTIVE);
        store.save(rule);

        assertThat(store.markTriggered(rule)).isTrue();
        assertThat(store.markTriggered(rule)).isFalse();
        assertThat(store.findById(1L)).get().extracting(Rule::status).isEqualTo(RuleStatus.TRIGGERED);
    }

    @Test
    void markTriggeredFailsForPausedOrRemovedRule() {
        Rule paused = rule(1, "AAPL", PRICE_BELOW, "180", RuleStatus.PAUSED);
        store.save(paused);

        assertThat(store.markTriggered(paused)).isFalse();
        assertThat(store.markTriggered(rule(9, "AAPL", PRICE_BELOW, "180", RuleStatus.ACTIVE))).isFalse();
    }
}
