package com.essa.ticket_management.ticket.api;

import com.essa.ticket_management.shared.api.PageResponse;
import com.essa.ticket_management.shared.idempotency.IdempotentCommandExecutor;
import com.essa.ticket_management.ticket.api.dto.*;
import com.essa.ticket_management.ticket.application.*;
import com.essa.ticket_management.ticket.domain.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.*;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;
@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
@Validated
public class TicketController {
    private final TicketCommandService commands;
    private final TicketQueryService queries;
    private final CurrentUserProvider currentUserProvider;
    private final TicketHistoryService historyService;
    private final TicketAccessPolicy accessPolicy;
    private final IdempotentCommandExecutor idempotency;
    @GetMapping
    public PageResponse<TicketResponse> list(@RequestParam(required=false) String search,
            @RequestParam(required=false) TicketStatus status,
            @RequestParam(required=false) TicketPriority priority,@RequestParam(required=false) UUID assignedTo,
            @RequestParam(required=false) UUID createdBy,@RequestParam(defaultValue="0") @Min(0) int page,
            @RequestParam(defaultValue="20") @Min(1) @Max(100) int size){
        return queries.getTickets(new TicketFilter(search,status,priority,assignedTo,createdBy),PageRequest.of(page,size,Sort.by(Sort.Direction.DESC,"createdAt")));
    }
    @GetMapping("/mine/created")
    public PageResponse<TicketResponse> createdByMe(@RequestParam(required=false) String search,
            @RequestParam(defaultValue="0") @Min(0) int page,@RequestParam(defaultValue="20") @Min(1) @Max(100) int size){
        return queries.getTickets(new TicketFilter(search,null,null,null,currentUserProvider.get().getId()),PageRequest.of(page,size,Sort.by(Sort.Direction.DESC,"createdAt")));
    }
    @GetMapping("/mine/assigned")
    public PageResponse<TicketResponse> assignedToMe(@RequestParam(required=false) String search,
            @RequestParam(defaultValue="0") @Min(0) int page,@RequestParam(defaultValue="20") @Min(1) @Max(100) int size){
        return queries.getTickets(new TicketFilter(search,null,null,currentUserProvider.get().getId(),null),PageRequest.of(page,size,Sort.by(Sort.Direction.DESC,"createdAt")));
    }
    @GetMapping("/statistics")
    public TicketStatisticsResponse statistics(@RequestParam(required=false) String search,
            @RequestParam(required=false) TicketStatus status,
            @RequestParam(required=false) TicketPriority priority,
            @RequestParam(required=false) UUID assignedTo,
            @RequestParam(required=false) UUID createdBy) {
        return queries.getStatistics(new TicketFilter(search,status,priority,assignedTo,createdBy));
    }
    @GetMapping("/{id}") public TicketResponse get(@PathVariable Long id){return queries.getTicket(id);}
    @GetMapping("/{id}/history")
    public java.util.List<TicketHistoryResponse> history(@PathVariable Long id) {
        var ticket = queries.getTicketEntity(id);
        accessPolicy.requireView(ticket, currentUserProvider.get());
        return historyService.list(ticket);
    }
    @PostMapping public ResponseEntity<TicketResponse> create(
            @RequestHeader("Idempotency-Key") @NotBlank @Size(max = 100) String key,
            @Valid @RequestBody CreateTicketRequest r){
        return ResponseEntity.status(HttpStatus.CREATED).body(
                idempotency.execute("TICKET_CREATE", key, r, TicketResponse.class, () -> commands.create(r)));
    }
    @PutMapping("/{id}") public TicketResponse update(@PathVariable Long id,@Valid @RequestBody UpdateTicketRequest r){return commands.update(id,r);}
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id){commands.delete(id);}
    @PatchMapping("/{id}/assign") public TicketResponse assign(@PathVariable Long id,@Valid @RequestBody AssignTicketRequest r){return commands.assign(id,r);}
    @PatchMapping("/{id}/status") public TicketResponse status(@PathVariable Long id,@Valid @RequestBody ChangeTicketStatusRequest r){return commands.changeStatus(id,r);}
    @PostMapping("/{id}/reopen") public TicketResponse reopen(@PathVariable Long id,@Valid @RequestBody ReopenTicketRequest r){return commands.reopen(id,r);}
}
