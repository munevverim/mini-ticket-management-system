package com.essa.ticket_management.ticket.infrastructure.persistence;

import com.essa.ticket_management.ticket.domain.TicketSubcategory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TicketSubcategoryRepository extends JpaRepository<TicketSubcategory, Long> {
    List<TicketSubcategory> findByCategoryIdAndActiveTrueOrderBySortOrderAscNameAsc(Long categoryId);
    boolean existsByCategoryIdAndCodeIgnoreCase(Long categoryId, String code);
    boolean existsByCategoryIdAndNameIgnoreCase(Long categoryId, String name);
}
