package com.essa.ticket_management.ticket.domain;

public enum SubtaskStatus {
    TODO,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED;

    public boolean canTransitionTo(SubtaskStatus target) {
        if (target == null) return false;

        return switch (this) {
            case TODO -> target == IN_PROGRESS || target == CANCELLED;
            case IN_PROGRESS -> target == COMPLETED || target == CANCELLED;
            case COMPLETED -> target == IN_PROGRESS;
            case CANCELLED -> target == TODO;
        };
    }

    public boolean blocksTicketClosure() {
        return this == TODO || this == IN_PROGRESS;
    }
}
