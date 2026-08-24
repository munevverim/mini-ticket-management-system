package com.essa.ticket_management.automation.api;

import com.essa.ticket_management.automation.api.dto.*;
import com.essa.ticket_management.automation.application.AutomationRuleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/automation-rules")
@RequiredArgsConstructor
public class AutomationRuleController {
    private final AutomationRuleService service;

    @GetMapping
    public List<AutomationRuleResponse> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public AutomationRuleResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AutomationRuleResponse create(@Valid @RequestBody CreateAutomationRuleRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public AutomationRuleResponse update(@PathVariable Long id, @Valid @RequestBody UpdateAutomationRuleRequest request) {
        return service.update(id, request);
    }

    @PatchMapping("/{id}/enabled")
    public AutomationRuleResponse setEnabled(@PathVariable Long id, @Valid @RequestBody SetAutomationRuleEnabledRequest request) {
        return service.setEnabled(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @GetMapping("/{id}/logs")
    public List<AutomationExecutionLogResponse> logs(@PathVariable Long id,
            @RequestParam(defaultValue = "50") int limit) {
        return service.logs(id, Math.min(limit, 200));
    }
}
