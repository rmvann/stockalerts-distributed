package com.rv.stockalerts.evaluation.rule;

import org.junit.jupiter.api.Test;
import org.springframework.web.client.ResourceAccessException;

import java.util.List;

import static com.rv.stockalerts.evaluation.TestData.rule;
import static com.rv.stockalerts.evaluation.rule.ConditionType.PRICE_BELOW;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RuleLoaderTest {

    private final WatchlistClient client = mock(WatchlistClient.class);
    private final InMemoryRuleStore store = new InMemoryRuleStore();
    private final RuleLoader loader = new RuleLoader(client, store);

    @Test
    void loadsRulesOnceThenStops() {
        when(client.fetchActiveRules()).thenReturn(List.of(rule(1, "AAPL", PRICE_BELOW, "180", RuleStatus.ACTIVE)));

        loader.loadIfNeeded();
        loader.loadIfNeeded();

        assertThat(loader.isLoaded()).isTrue();
        assertThat(store.size()).isEqualTo(1);
        verify(client, times(1)).fetchActiveRules();
    }

    @Test
    void retriesWhenWatchlistIsDown() {
        when(client.fetchActiveRules())
                .thenThrow(new ResourceAccessException("connection refused"))
                .thenReturn(List.of());

        loader.loadIfNeeded();
        assertThat(loader.isLoaded()).isFalse();

        loader.loadIfNeeded();
        assertThat(loader.isLoaded()).isTrue();
    }
}
