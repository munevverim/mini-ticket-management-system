package com.essa.ticket_management.ticket.api.dto;
import java.util.List;
public record TicketCategoryResponse(Long id, String code, String name, List<TicketSubcategoryResponse> subcategories) {}
