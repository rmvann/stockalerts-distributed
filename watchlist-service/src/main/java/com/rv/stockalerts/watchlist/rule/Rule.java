package com.rv.stockalerts.watchlist.rule;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * A one-shot alert rule owned by a user.
 */
@Entity
@Table(name = "rules")
public class Rule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String username;

    @Column(nullable = false)
    private String symbol;

    @Enumerated(EnumType.STRING)
    @Column(name = "rule_condition", nullable = false)
    private Condition condition;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal threshold;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RuleStatus status;

    @Column(nullable = false)
    private Instant createdAt;

    protected Rule() {
        // for JPA
    }

    public Rule(String username, String symbol, Condition condition, BigDecimal threshold) {
        this.username = username;
        this.symbol = symbol;
        this.condition = condition;
        this.threshold = threshold;
        this.status = RuleStatus.ACTIVE;
        this.createdAt = Instant.now();
    }

    /**
     * Only these changes are allowed: ACTIVE → PAUSED, PAUSED → ACTIVE, TRIGGERED → ACTIVE, ACTIVE → TRIGGERED.
     */
    public boolean canChangeTo(RuleStatus target) {
        return switch (status) {
            case ACTIVE -> target == RuleStatus.PAUSED || target == RuleStatus.TRIGGERED;
            case PAUSED, TRIGGERED -> target == RuleStatus.ACTIVE;
        };
    }

    public void changeStatus(RuleStatus target) {
        if (!canChangeTo(target)) {
            throw new InvalidStatusChangeException(id, status, target);
        }
        this.status = target;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getSymbol() {
        return symbol;
    }

    public Condition getCondition() {
        return condition;
    }

    public BigDecimal getThreshold() {
        return threshold;
    }

    public RuleStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
