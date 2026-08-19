package com.essa.ticket_management.ticket.application;

import com.essa.ticket_management.ticket.api.dto.CreateTicketCategoryRequest;
import com.essa.ticket_management.ticket.api.dto.CreateTicketSubcategoryRequest;
import com.essa.ticket_management.ticket.application.exception.InvalidTicketCategoryException;
import com.essa.ticket_management.ticket.application.exception.TicketCategoryConflictException;
import com.essa.ticket_management.ticket.domain.TicketCategory;
import com.essa.ticket_management.ticket.domain.TicketSubcategory;
import com.essa.ticket_management.ticket.infrastructure.persistence.TicketCategoryRepository;
import com.essa.ticket_management.ticket.infrastructure.persistence.TicketSubcategoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TicketCatalogServiceTest {
    @Mock TicketCategoryRepository categories;
    @Mock TicketSubcategoryRepository subcategories;
    @InjectMocks TicketCatalogService service;

    @Test
    void normalizesCategoryCodeAndTurkishNameBeforeSaving() {
        when(categories.save(any(TicketCategory.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.createCategory(new CreateTicketCategoryRequest(" insan_kaynaklari ", "  İNSAN   KAYNAKLARI ", 0));

        ArgumentCaptor<TicketCategory> captor = ArgumentCaptor.forClass(TicketCategory.class);
        verify(categories).save(captor.capture());
        assertEquals("INSAN_KAYNAKLARI", captor.getValue().getCode());
        assertEquals("İnsan Kaynakları", captor.getValue().getName());
    }

    @Test
    void normalizesSubcategoryNameBeforeSaving() {
        TicketCategory category = mock(TicketCategory.class);
        when(category.isActive()).thenReturn(true);
        when(categories.findById(5L)).thenReturn(Optional.of(category));
        when(subcategories.save(any(TicketSubcategory.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.createSubcategory(5L, new CreateTicketSubcategoryRequest("izin_talebi", "iZiN tAlEbİ", 1));

        ArgumentCaptor<TicketSubcategory> captor = ArgumentCaptor.forClass(TicketSubcategory.class);
        verify(subcategories).save(captor.capture());
        assertEquals("IZIN_TALEBI", captor.getValue().getCode());
        assertEquals("İzin Talebi", captor.getValue().getName());
    }
    @Test
    void rejectsDuplicateCategoryWithTypedApiException() {
        when(categories.existsByCodeIgnoreCase("TECHNICAL")).thenReturn(true);

        assertThrows(TicketCategoryConflictException.class,
                () -> service.createCategory(new CreateTicketCategoryRequest("technical", "Technical", 0)));
    }

    @Test
    void rejectsMissingCategorySelectionWithTypedApiException() {
        when(categories.findById(99L)).thenReturn(Optional.empty());

        assertThrows(InvalidTicketCategoryException.class,
                () -> service.requireActiveSelection(99L, 10L));
    }
}
