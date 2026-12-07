package com.rv.stockalerts.notification.alert;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// PATTERN: Repository — keeps database access out of AlertService and lets tests mock it
public interface AlertRepository extends JpaRepository<Alert, Long> {

    List<Alert> findByUsernameOrderByTriggeredAtDesc(String username);
}
