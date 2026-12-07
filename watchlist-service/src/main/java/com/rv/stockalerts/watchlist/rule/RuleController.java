package com.rv.stockalerts.watchlist.rule;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/rules")
public class RuleController {

    private final RuleService ruleService;

    public RuleController(RuleService ruleService) {
        this.ruleService = ruleService;
    }

    @PostMapping
    public ResponseEntity<RuleResponse> create(@RequestBody RuleForm form) {
        Rule rule = ruleService.create(form);
        return ResponseEntity.created(URI.create("/api/rules/" + rule.getId())).body(RuleResponse.from(rule));
    }

    @GetMapping
    public List<RuleResponse> list(@RequestParam String username) {
        return ruleService.findByUsername(username).stream().map(RuleResponse::from).toList();
    }

    @PatchMapping("/{id}/status")
    public RuleResponse changeStatus(@PathVariable Long id, @RequestBody StatusChangeRequest request) {
        return RuleResponse.from(ruleService.changeStatus(id, request.status()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        ruleService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/active-symbols")
    public List<String> activeSymbols() {
        return ruleService.findActiveSymbols();
    }

    @GetMapping("/active")
    public List<RuleResponse> activeRules() {
        return ruleService.findActiveRules().stream().map(RuleResponse::from).toList();
    }

    @ExceptionHandler(InvalidRuleException.class)
    public ProblemDetail handleInvalidRule(InvalidRuleException e) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
        problem.setProperty("errors", e.getErrors());
        return problem;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleBadRequest(IllegalArgumentException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(RuleNotFoundException.class)
    public ProblemDetail handleNotFound(RuleNotFoundException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(InvalidStatusChangeException.class)
    public ProblemDetail handleConflict(InvalidStatusChangeException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }
}
