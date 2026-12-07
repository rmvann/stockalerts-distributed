package com.rv.stockalerts.evaluation.rule;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;

import java.util.List;

/**
 * Loads the ACTIVE rules from the Watchlist Service once at startup.
 * If the Watchlist Service is not up yet, it tries again a few seconds later until it succeeds.
 */
@Component
public class RuleLoader {

    private static final Logger log = LoggerFactory.getLogger(RuleLoader.class);

    private final WatchlistClient watchlistClient;
    private final InMemoryRuleStore ruleStore;
    private volatile boolean loaded;

    public RuleLoader(WatchlistClient watchlistClient, InMemoryRuleStore ruleStore) {
        this.watchlistClient = watchlistClient;
        this.ruleStore = ruleStore;
    }

    @Scheduled(initialDelay = 0, fixedDelayString = "${evaluation.rule-load-retry:5s}")
    public void loadIfNeeded() {
        if (loaded) {
            return;
        }
        try {
            List<Rule> rules = watchlistClient.fetchActiveRules();
            ruleStore.loadAll(rules);
            loaded = true;
            log.info("Loaded {} active rules from the Watchlist Service", rules.size());
        } catch (RestClientException e) {
            log.warn("Could not load rules from the Watchlist Service, will retry: {}", e.getMessage());
        }
    }

    public boolean isLoaded() {
        return loaded;
    }
}
