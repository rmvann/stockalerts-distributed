package com.rv.stockalerts.watchlist.rule;

import com.rv.stockalerts.watchlist.messaging.RuleEventPublisher;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class RuleService {

    private static final Logger log = LoggerFactory.getLogger(RuleService.class);

    private final RuleRepository ruleRepository;
    private final RuleEventPublisher eventPublisher;
    private final Validator validator;

    public RuleService(RuleRepository ruleRepository, RuleEventPublisher eventPublisher, Validator validator) {
        this.ruleRepository = ruleRepository;
        this.eventPublisher = eventPublisher;
        this.validator = validator;
    }

    /**
     * Validates the form, saves a new ACTIVE rule and announces it (UC-2).
     */
    @Transactional
    public Rule create(RuleForm form) {
        List<String> errors = validator.validate(form).stream()
                .map(ConstraintViolation::getMessage)
                .sorted()
                .toList();
        if (!errors.isEmpty()) {
            throw new InvalidRuleException(errors);
        }
        String symbol = form.symbol().trim().toUpperCase(Locale.ROOT);
        Rule rule = ruleRepository.save(new Rule(form.username().trim(), symbol, form.condition(), form.threshold()));
        eventPublisher.publishRuleChanged(rule);
        return rule;
    }

    /**
     * Returns all of a user's rules, newest first.
     */
    @Transactional(readOnly = true)
    public List<Rule> findByUsername(String username) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username is required");
        }
        return ruleRepository.findByUsernameOrderByCreatedAtDesc(username);
    }

    /**
     * Pauses, resumes or re-activates a rule (UC-4, UC-9).
     */
    @Transactional
    public Rule changeStatus(Long id, RuleStatus target) {
        if (target == null || target == RuleStatus.TRIGGERED) {
            throw new IllegalArgumentException("Status must be ACTIVE or PAUSED");
        }
        Rule rule = ruleRepository.findById(id).orElseThrow(() -> new RuleNotFoundException(id));
        rule.changeStatus(target);
        Rule saved = ruleRepository.save(rule);
        eventPublisher.publishRuleChanged(saved);
        return saved;
    }

    /**
     * Deletes a rule and announces it (UC-5).
     */
    @Transactional
    public void delete(Long id) {
        if (!ruleRepository.existsById(id)) {
            throw new RuleNotFoundException(id);
        }
        ruleRepository.deleteById(id);
        eventPublisher.publishRuleDeleted(id);
    }

    /**
     * Symbols that have at least one ACTIVE rule (used by the Market Data Service).
     */
    @Transactional(readOnly = true)
    public List<String> findActiveSymbols() {
        return ruleRepository.findActiveSymbols();
    }

    /**
     * All ACTIVE rules (used by the Alert Evaluation Service at startup).
     */
    @Transactional(readOnly = true)
    public List<Rule> findActiveRules() {
        return ruleRepository.findByStatus(RuleStatus.ACTIVE);
    }

    /**
     * Marks a rule TRIGGERED after an {@code alert.triggered} event.
     * No event is published: the Alert Evaluation Service already marked its own copy.
     *
     * @return true if the rule was marked, false if it no longer exists or is not ACTIVE
     */
    @Transactional
    public boolean markTriggered(Long id) {
        Rule rule = ruleRepository.findById(id).orElse(null);
        if (rule == null || !rule.canChangeTo(RuleStatus.TRIGGERED)) {
            log.info("Rule {} not marked TRIGGERED (deleted or not ACTIVE)", id);
            return false;
        }
        rule.changeStatus(RuleStatus.TRIGGERED);
        ruleRepository.save(rule);
        return true;
    }
}
