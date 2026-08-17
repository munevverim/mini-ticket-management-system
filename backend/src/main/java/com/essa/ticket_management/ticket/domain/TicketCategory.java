package com.essa.ticket_management.ticket.domain;

import com.essa.ticket_management.shared.persistence.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "ticket_categories")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TicketCategory extends BaseEntity {
    @Column(nullable = false, unique = true, length = 50)
    private String code;
    @Column(nullable = false, length = 100)
    private String name;
    @Column(nullable = false)
    private boolean active;
    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    public TicketCategory(String code, String name, int sortOrder) {
        this.code = code;
        this.name = name;
        this.active = true;
        this.sortOrder = sortOrder;
    }
}
