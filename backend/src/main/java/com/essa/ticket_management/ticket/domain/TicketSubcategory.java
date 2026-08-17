package com.essa.ticket_management.ticket.domain;

import com.essa.ticket_management.shared.persistence.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "ticket_subcategories", uniqueConstraints = @UniqueConstraint(name = "uk_ticket_subcategory_category_code", columnNames = {"category_id", "code"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TicketSubcategory extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private TicketCategory category;
    @Column(nullable = false, length = 50)
    private String code;
    @Column(nullable = false, length = 100)
    private String name;
    @Column(nullable = false)
    private boolean active;
    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    public TicketSubcategory(TicketCategory category, String code, String name, int sortOrder) {
        this.category = category;
        this.code = code;
        this.name = name;
        this.active = true;
        this.sortOrder = sortOrder;
    }
}
