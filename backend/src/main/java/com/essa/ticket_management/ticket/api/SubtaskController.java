package com.essa.ticket_management.ticket.api;

import com.essa.ticket_management.ticket.api.dto.*;
import com.essa.ticket_management.ticket.application.*;
import com.essa.ticket_management.shared.idempotency.IdempotentCommandExecutor;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class SubtaskController {
    private final SubtaskCommandService commands;
    private final SubtaskQueryService queries;
    private final SubtaskHistoryService history;
    private final IdempotentCommandExecutor idempotency;

    @GetMapping("/tickets/{ticketId}/subtasks")
    public List<SubtaskResponse> list(@PathVariable Long ticketId) {
        return queries.listByTicket(ticketId);
    }

    @PostMapping("/tickets/{ticketId}/subtasks")
    public ResponseEntity<SubtaskResponse> create(@PathVariable Long ticketId,
                                                   @RequestHeader("Idempotency-Key") @NotBlank @Size(max = 100) String key,
                                                   @Valid @RequestBody CreateSubtaskRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(idempotency.execute(
                "SUBTASK_CREATE:" + ticketId, key, request, SubtaskResponse.class,
                () -> commands.create(ticketId, request)));
    }

    @PutMapping("/subtasks/{id}")
    public SubtaskResponse update(@PathVariable Long id, @Valid @RequestBody UpdateSubtaskRequest request) {
        return commands.update(id, request);
    }

    @PatchMapping("/subtasks/{id}/assign")
    public SubtaskResponse assign(@PathVariable Long id, @Valid @RequestBody AssignSubtaskRequest request) {
        return commands.assign(id, request);
    }

    @DeleteMapping("/subtasks/{id}/assignment")
    public SubtaskResponse unassign(@PathVariable Long id) {
        return commands.unassign(id);
    }

    @PatchMapping("/subtasks/{id}/status")
    public SubtaskResponse status(@PathVariable Long id, @Valid @RequestBody ChangeSubtaskStatusRequest request) {
        return commands.changeStatus(id, request);
    }

    @DeleteMapping("/subtasks/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        commands.delete(id);
    }

    @GetMapping("/subtasks/{id}/history")
    public List<SubtaskHistoryResponse> history(@PathVariable Long id) {
        queries.requireAccessible(id);
        return history.list(id);
    }
}
