package com.essa.ticket_management.ticket.api;

import com.essa.ticket_management.shared.api.PageResponse;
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
@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
@Validated
public class TicketController {
    private final TicketCommandService commands;
    private final TicketQueryService queries;
    private final CurrentUserProvider currentUserProvider;
    @GetMapping
    public PageResponse<TicketResponse> list(@RequestParam(required=false) String search,
            @RequestParam(required=false) TicketStatus status,
            @RequestParam(required=false) TicketPriority priority,@RequestParam(required=false) @Positive Long assignedTo,
            @RequestParam(required=false) @Positive Long createdBy,@RequestParam(defaultValue="0") @Min(0) int page,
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
            @RequestParam(required=false) @Positive Long assignedTo,
            @RequestParam(required=false) @Positive Long createdBy) {
        return queries.getStatistics(new TicketFilter(search,status,priority,assignedTo,createdBy));
    }
    @GetMapping("/{id}") public TicketResponse get(@PathVariable @Positive Long id){return queries.getTicket(id);}
    @PostMapping public ResponseEntity<TicketResponse> create(@Valid @RequestBody CreateTicketRequest r){return ResponseEntity.status(HttpStatus.CREATED).body(commands.create(r));}
    @PutMapping("/{id}") public TicketResponse update(@PathVariable @Positive Long id,@Valid @RequestBody UpdateTicketRequest r){return commands.update(id,r);}
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable @Positive Long id){commands.delete(id);}
    @PatchMapping("/{id}/assign") public TicketResponse assign(@PathVariable @Positive Long id,@Valid @RequestBody AssignTicketRequest r){return commands.assign(id,r);}
    @PatchMapping("/{id}/status") public TicketResponse status(@PathVariable @Positive Long id,@Valid @RequestBody ChangeTicketStatusRequest r){return commands.changeStatus(id,r);}
}
