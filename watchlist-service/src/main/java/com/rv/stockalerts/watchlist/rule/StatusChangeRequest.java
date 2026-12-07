package com.rv.stockalerts.watchlist.rule;

/**
 * Body of {@code PATCH /api/rules/{id}/status}: {@code {"status": "PAUSED"}} or {@code {"status": "ACTIVE"}}.
 */
public record StatusChangeRequest(RuleStatus status) {
}
