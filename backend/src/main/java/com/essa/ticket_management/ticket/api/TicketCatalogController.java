package com.essa.ticket_management.ticket.api;

import com.essa.ticket_management.ticket.api.dto.*;
import com.essa.ticket_management.ticket.application.TicketCatalogService;
import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/ticket-categories")
@RequiredArgsConstructor
public class TicketCatalogController {
    private final TicketCatalogService catalog;
    @GetMapping
    public List<TicketCategoryResponse> list() { return catalog.activeCatalog(); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TicketCategoryResponse create(@Valid @RequestBody CreateTicketCategoryRequest request) {
        return catalog.createCategory(request);
    }

    @PostMapping("/{categoryId}/subcategories")
    @ResponseStatus(HttpStatus.CREATED)
    public TicketSubcategoryResponse createSubcategory(
            @PathVariable Long categoryId,
            @Valid @RequestBody CreateTicketSubcategoryRequest request) {
        return catalog.createSubcategory(categoryId, request);
    }
}
