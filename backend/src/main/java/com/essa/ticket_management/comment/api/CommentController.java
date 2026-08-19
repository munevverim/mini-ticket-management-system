package com.essa.ticket_management.comment.api;

import com.essa.ticket_management.comment.api.dto.*;
import com.essa.ticket_management.comment.application.*;
import com.essa.ticket_management.shared.api.PageResponse;
import com.essa.ticket_management.shared.idempotency.IdempotentCommandExecutor;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.*;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;
@RestController
@RequestMapping("/api/tickets/{ticketId}/comments")
@RequiredArgsConstructor @Validated
public class CommentController {
    private final CommentCommandService commands; private final CommentQueryService queries;
    private final IdempotentCommandExecutor idempotency;
    @GetMapping
    public PageResponse<CommentResponse> list(@PathVariable Long ticketId,
            @RequestParam(defaultValue="0") @Min(0) int page,@RequestParam(defaultValue="20") @Min(1) @Max(100) int size){
        return queries.getComments(ticketId,PageRequest.of(page,size,Sort.by(Sort.Direction.ASC,"createdAt")));
    }
    @PostMapping
    public ResponseEntity<CommentResponse> create(@PathVariable Long ticketId,
            @RequestHeader("Idempotency-Key") @NotBlank @Size(max = 100) String key,
            @Valid @RequestBody CreateCommentRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(idempotency.execute(
                "COMMENT_CREATE:" + ticketId, key, request, CommentResponse.class,
                () -> commands.create(ticketId,request)));
    }
}
