package com.rv.stockalerts.notification.alert;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * An alert that was triggered for a user's rule.
 */
@Entity
@Table(name = "alerts")
public class Alert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long ruleId;

    @Column(nullable = false)
    private String username;

    @Column(nullable = false)
    private String symbol;

    @Column(name = "rule_condition", nullable = false)
    private String condition;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal threshold;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal price;

    @Column(nullable = false)
    private Instant triggeredAt;

    protected Alert() {
        // for JPA
    }

    public Alert(Long ruleId, String username, String symbol, String condition,
                 BigDecimal threshold, BigDecimal price, Instant triggeredAt) {
        this.ruleId = ruleId;
        this.username = username;
        this.symbol = symbol;
        this.condition = condition;
        this.threshold = threshold;
        this.price = price;
        this.triggeredAt = triggeredAt;
    }

    public Long getId() {
        return id;
    }

    public Long getRuleId() {
        return ruleId;
    }

    public String getUsername() {
        return username;
    }

    public String getSymbol() {
        return symbol;
    }

    public String getCondition() {
        return condition;
    }

    public BigDecimal getThreshold() {
        return threshold;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public Instant getTriggeredAt() {
        return triggeredAt;
    }
}
