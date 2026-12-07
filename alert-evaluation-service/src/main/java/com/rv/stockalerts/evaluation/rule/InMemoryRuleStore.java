package com.rv.stockalerts.evaluation.rule;

import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Thread-safe in-memory copy of the rules, keyed by rule id.
 * Loaded from the Watchlist Service at startup, then kept up to date by rule events.
 */
@Component
public class InMemoryRuleStore {

    private final Map<Long, Rule> rules = new ConcurrentHashMap<>();

    /**
     * Adds a rule or replaces the stored copy (from a {@code rule.changed} event).
     */
    public void save(Rule rule) {
        if (rule == null || rule.id() == null) {
            throw new IllegalArgumentException("Rule and rule id are required");
        }
        rules.put(rule.id(), rule);
    }

    /**
     * Adds the rules loaded at startup. A rule already received through an event is newer, so it is kept.
     */
    public void loadAll(Collection<Rule> loaded) {
        loaded.forEach(rule -> rules.putIfAbsent(rule.id(), rule));
    }

    public void remove(Long ruleId) {
        rules.remove(ruleId);
    }

    public Optional<Rule> findById(Long ruleId) {
        return Optional.ofNullable(rules.get(ruleId));
    }

    public List<Rule> findBySymbol(String symbol) {
        if (symbol == null) {
            return List.of();
        }
        String wanted = symbol.toUpperCase(Locale.ROOT);
        return rules.values().stream()
                .filter(rule -> rule.symbol().equalsIgnoreCase(wanted))
                .toList();
    }

    /**
     * Atomically changes an ACTIVE rule to TRIGGERED.
     *
     * @return true if this call triggered it; false if it was already changed, paused or removed
     */
    public boolean markTriggered(Rule rule) {
        if (!rule.isActive()) {
            return false;
        }
        return rules.replace(rule.id(), rule, rule.withStatus(RuleStatus.TRIGGERED));
    }

    public int size() {
        return rules.size();
    }

    public void clear() {
        rules.clear();
    }
}
