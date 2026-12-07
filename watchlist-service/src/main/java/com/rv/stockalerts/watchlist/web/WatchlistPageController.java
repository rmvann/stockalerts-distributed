package com.rv.stockalerts.watchlist.web;

import com.rv.stockalerts.watchlist.notification.AlertsUnavailableException;
import com.rv.stockalerts.watchlist.notification.NotificationClient;
import com.rv.stockalerts.watchlist.rule.Condition;
import com.rv.stockalerts.watchlist.rule.InvalidRuleException;
import com.rv.stockalerts.watchlist.rule.Rule;
import com.rv.stockalerts.watchlist.rule.RuleForm;
import com.rv.stockalerts.watchlist.rule.RuleService;
import com.rv.stockalerts.watchlist.rule.RuleStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * The Thymeleaf web page: pick a user, see their rules and alerts, and manage them.
 */
@Controller
public class WatchlistPageController {

    static final String ALERTS_UNAVAILABLE = "Alerts are unavailable right now.";

    private final RuleService ruleService;
    private final NotificationClient notificationClient;
    private final List<String> users;
    private final int refreshSeconds;

    public WatchlistPageController(RuleService ruleService,
                                   NotificationClient notificationClient,
                                   @Value("${watchlist.users}") List<String> users,
                                   @Value("${watchlist.page-refresh-seconds:15}") int refreshSeconds) {
        this.ruleService = ruleService;
        this.notificationClient = notificationClient;
        this.users = List.copyOf(users);
        this.refreshSeconds = refreshSeconds;
    }

    @GetMapping("/")
    public String page(@RequestParam(required = false) String username, Model model) {
        String selected = knownUserOrNull(username);
        model.addAttribute("form", new RuleForm(selected, "", null, null));
        populate(model, selected);
        return "index";
    }

    @PostMapping("/rules")
    public String create(@ModelAttribute("form") RuleForm form, BindingResult binding,
                         Model model, RedirectAttributes redirect) {
        if (binding.hasErrors()) {
            List<String> errors = binding.getFieldErrors().stream()
                    .map(error -> "Invalid value for " + error.getField())
                    .toList();
            return showErrors(form, errors, model);
        }
        try {
            ruleService.create(form);
        } catch (InvalidRuleException e) {
            return showErrors(form, e.getErrors(), model);
        }
        redirect.addFlashAttribute("message", "Rule created.");
        return redirectTo(form.username(), redirect);
    }

    @PostMapping("/rules/{id}/pause")
    public String pause(@PathVariable Long id, @RequestParam String username, RedirectAttributes redirect) {
        return changeStatus(id, RuleStatus.PAUSED, "Rule paused.", username, redirect);
    }

    @PostMapping("/rules/{id}/resume")
    public String resume(@PathVariable Long id, @RequestParam String username, RedirectAttributes redirect) {
        return changeStatus(id, RuleStatus.ACTIVE, "Rule resumed.", username, redirect);
    }

    @PostMapping("/rules/{id}/reactivate")
    public String reactivate(@PathVariable Long id, @RequestParam String username, RedirectAttributes redirect) {
        return changeStatus(id, RuleStatus.ACTIVE, "Rule re-activated.", username, redirect);
    }

    @PostMapping("/rules/{id}/delete")
    public String delete(@PathVariable Long id, @RequestParam String username, RedirectAttributes redirect) {
        try {
            ruleService.delete(id);
            redirect.addFlashAttribute("message", "Rule deleted.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return redirectTo(username, redirect);
    }

    @PostMapping("/alerts/{id}/dismiss")
    public String dismissAlert(@PathVariable Long id, @RequestParam String username, RedirectAttributes redirect) {
        try {
            notificationClient.dismiss(id);
            redirect.addFlashAttribute("message", "Alert dismissed.");
        } catch (AlertsUnavailableException e) {
            redirect.addFlashAttribute("error", "The alert could not be dismissed. Try again later.");
        }
        return redirectTo(username, redirect);
    }

    private String changeStatus(Long id, RuleStatus target, String message, String username,
                                RedirectAttributes redirect) {
        try {
            ruleService.changeStatus(id, target);
            redirect.addFlashAttribute("message", message);
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return redirectTo(username, redirect);
    }

    private String showErrors(RuleForm form, List<String> errors, Model model) {
        model.addAttribute("errors", errors);
        populate(model, knownUserOrNull(form.username()));
        return "index";
    }

    private String knownUserOrNull(String username) {
        return username != null && users.contains(username) ? username : null;
    }

    private String redirectTo(String username, RedirectAttributes redirect) {
        redirect.addAttribute("username", username);
        return "redirect:/";
    }

    private void populate(Model model, String username) {
        model.addAttribute("users", users);
        model.addAttribute("username", username);
        model.addAttribute("conditions", Condition.values());
        model.addAttribute("refreshSeconds", refreshSeconds);
        if (username == null) {
            return;
        }
        List<Rule> rules = ruleService.findByUsername(username);
        model.addAttribute("activeRules", rules.stream()
                .filter(rule -> rule.getStatus() != RuleStatus.TRIGGERED)
                .toList());
        model.addAttribute("triggeredRules", rules.stream()
                .filter(rule -> rule.getStatus() == RuleStatus.TRIGGERED)
                .toList());
        try {
            model.addAttribute("alerts", notificationClient.findAlerts(username));
        } catch (AlertsUnavailableException e) {
            model.addAttribute("alerts", List.of());
            model.addAttribute("alertsError", ALERTS_UNAVAILABLE);
        }
    }
}
