package com.rv.stockalerts.watchlist.rule;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

// PATTERN: Repository — keeps database access out of RuleService and lets tests mock it
public interface RuleRepository extends JpaRepository<Rule, Long> {

    List<Rule> findByUsernameOrderByCreatedAtDesc(String username);

    List<Rule> findByStatus(RuleStatus status);

    @Query("select distinct r.symbol from Rule r where r.status = com.rv.stockalerts.watchlist.rule.RuleStatus.ACTIVE order by r.symbol")
    List<String> findActiveSymbols();
}
