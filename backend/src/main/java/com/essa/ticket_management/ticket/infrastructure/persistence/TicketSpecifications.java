package com.essa.ticket_management.ticket.infrastructure.persistence;

import com.essa.ticket_management.ticket.api.dto.TicketFilter;
import com.essa.ticket_management.ticket.domain.Ticket;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;
import java.util.UUID;
public final class TicketSpecifications {
    private TicketSpecifications() {}
    public static Specification<Ticket> from(TicketFilter f) {
        return Specification.allOf(
                containsText(f.search()),
                equal("status", f.status()), equal("priority", f.priority()),
                assignedTo(f.assignedTo()), relatedId("createdBy", f.createdBy()));
    }
    private static Specification<Ticket> containsText(String search) {
        if (search == null || search.isBlank()) return Specification.unrestricted();
        String pattern = "%" + search.trim().toLowerCase(java.util.Locale.ROOT) + "%";
        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("title")), pattern),
                cb.like(cb.lower(root.get("description")), pattern));
    }
    private static Specification<Ticket> equal(String field,Object value) {
        return value == null ? Specification.unrestricted() : (root,q,cb)->cb.equal(root.get(field),value);
    }
    private static Specification<Ticket> relatedId(String field,UUID id) {
        return id == null ? Specification.unrestricted() : (root,q,cb)->cb.equal(root.get(field).get("id"),id);
    }
    private static Specification<Ticket> assignedTo(UUID id) {
        return id == null ? Specification.unrestricted() : (root,query,cb) -> {
            query.distinct(true);
            return cb.equal(root.join("assignees", JoinType.LEFT).get("id"), id);
        };
    }
}
