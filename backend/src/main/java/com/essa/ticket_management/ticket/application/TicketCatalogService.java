package com.essa.ticket_management.ticket.application;

import com.essa.ticket_management.ticket.api.dto.*;
import com.essa.ticket_management.ticket.application.exception.*;
import com.essa.ticket_management.ticket.domain.*;
import com.essa.ticket_management.ticket.infrastructure.persistence.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Arrays;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TicketCatalogService {
    private final TicketCategoryRepository categories;
    private final TicketSubcategoryRepository subcategories;

    @Transactional(readOnly = true)
    public List<TicketCategoryResponse> activeCatalog() {
        return categories.findByActiveTrueOrderBySortOrderAscNameAsc().stream()
                .map(category -> new TicketCategoryResponse(category.getId(), category.getCode(), category.getName(),
                        subcategories.findByCategoryIdAndActiveTrueOrderBySortOrderAscNameAsc(category.getId()).stream()
                                .map(item -> new TicketSubcategoryResponse(item.getId(), item.getCode(), item.getName()))
                                .toList()))
                .toList();
    }

    @Transactional
    public TicketCategoryResponse createCategory(CreateTicketCategoryRequest request) {
        String code = normalizeCode(request.code());
        String name = normalizeName(request.name());
        if (categories.existsByCodeIgnoreCase(code) || categories.existsByNameIgnoreCase(name)) {
            throw new TicketCategoryConflictException();
        }
        TicketCategory category = categories.save(new TicketCategory(code, name, request.sortOrder()));
        return new TicketCategoryResponse(category.getId(), category.getCode(), category.getName(), List.of());
    }

    @Transactional
    public TicketSubcategoryResponse createSubcategory(Long categoryId, CreateTicketSubcategoryRequest request) {
        TicketCategory category = categories.findById(categoryId)
                .filter(TicketCategory::isActive)
                .orElseThrow(() -> new TicketCategoryNotFoundException(categoryId));
        String code = normalizeCode(request.code());
        String name = normalizeName(request.name());
        if (subcategories.existsByCategoryIdAndCodeIgnoreCase(categoryId, code)
                || subcategories.existsByCategoryIdAndNameIgnoreCase(categoryId, name)) {
            throw new TicketSubcategoryConflictException(categoryId);
        }
        TicketSubcategory item = subcategories.save(new TicketSubcategory(category, code, name, request.sortOrder()));
        return new TicketSubcategoryResponse(item.getId(), item.getCode(), item.getName());
    }

    @Transactional(readOnly = true)
    public Selection requireActiveSelection(Long categoryId, Long subcategoryId) {
        TicketCategory category = categories.findById(categoryId)
                .filter(TicketCategory::isActive)
                .orElseThrow(() -> new InvalidTicketCategoryException(categoryId));
        TicketSubcategory subcategory = subcategories.findById(subcategoryId)
                .filter(TicketSubcategory::isActive)
                .orElseThrow(() -> new InvalidTicketSubcategoryException(subcategoryId));
        if (!subcategory.getCategory().getId().equals(category.getId())) {
            throw new TicketSubcategoryCategoryMismatchException(categoryId, subcategoryId);
        }
        return new Selection(category, subcategory);
    }

    public record Selection(TicketCategory category, TicketSubcategory subcategory) {}

    private String normalizeCode(String code) {
        return code.trim().toUpperCase(Locale.ROOT);
    }

    private String normalizeName(String value) {
        Locale turkish = Locale.forLanguageTag("tr-TR");
        return Arrays.stream(value.trim().replaceAll("\\s+", " ").split(" "))
                .map(word -> word.substring(0, 1).toUpperCase(turkish)
                        + word.substring(1).toLowerCase(turkish))
                .collect(Collectors.joining(" "));
    }
}
