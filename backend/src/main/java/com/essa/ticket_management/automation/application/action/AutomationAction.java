package com.essa.ticket_management.automation.application.action;

import com.essa.ticket_management.ticket.domain.Ticket;
import com.essa.ticket_management.user.domain.User;

/**
 * One executable step type. Implementations are Spring beans auto-discovered by
 * {@link AutomationActionExecutor} and keyed by {@link #type()} — adding a new action type only
 * requires a new {@code @Component} implementing this interface, no registry edits.
 */
public interface AutomationAction {
    ActionType type();

    /** systemActor attributes the resulting history/comment/notification entries — the rule's creator. */
    void execute(Ticket ticket, ActionSpec spec, User systemActor);
}
