package com.essa.ticket_management.ticket.application;

import com.essa.ticket_management.ticket.api.dto.*;
import com.essa.ticket_management.ticket.domain.*;
import com.essa.ticket_management.ticket.infrastructure.persistence.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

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
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Kategori kodu veya adı zaten kullanılıyor");
        }
        TicketCategory category = categories.save(new TicketCategory(code, name, request.sortOrder()));
        return new TicketCategoryResponse(category.getId(), category.getCode(), category.getName(), List.of());
    }

    @Transactional
    public TicketSubcategoryResponse createSubcategory(Long categoryId, CreateTicketSubcategoryRequest request) {
        TicketCategory category = categories.findById(categoryId)
                .filter(TicketCategory::isActive)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Aktif kategori bulunamadı"));
        String code = normalizeCode(request.code());
        String name = normalizeName(request.name());
        if (subcategories.existsByCategoryIdAndCodeIgnoreCase(categoryId, code)
                || subcategories.existsByCategoryIdAndNameIgnoreCase(categoryId, name)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Alt kategori kodu veya adı bu kategoride zaten kullanılıyor");
        }
        TicketSubcategory item = subcategories.save(new TicketSubcategory(category, code, name, request.sortOrder()));
        return new TicketSubcategoryResponse(item.getId(), item.getCode(), item.getName());
    }

    @Transactional(readOnly = true)
    public Selection requireActiveSelection(Long categoryId, Long subcategoryId) {
        TicketCategory category = categories.findById(categoryId)
                .filter(TicketCategory::isActive)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Geçersiz veya pasif kategori"));
        TicketSubcategory subcategory = subcategories.findById(subcategoryId)
                .filter(TicketSubcategory::isActive)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Geçersiz veya pasif alt kategori"));
        if (!subcategory.getCategory().getId().equals(category.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Alt kategori seçilen kategoriye ait değil");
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
