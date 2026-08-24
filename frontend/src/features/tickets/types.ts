export type TicketStatus = "OPEN" | "IN_PROGRESS" | "RESOLVED" | "CLOSED";
export type TicketPriority = "LOW" | "MEDIUM" | "HIGH" | "CRITICAL";
export type UserRole = { id: number; name: string };
export type SubtaskStatus = "TODO" | "IN_PROGRESS" | "COMPLETED" | "CANCELLED";
export type Permission =
  | "TICKET_ASSIGN" | "TICKET_VIEW_ANY" | "TICKET_UPDATE_ANY" | "TICKET_DELETE_ANY"
  | "TICKET_STATUS_CHANGE_ANY" | "TICKET_REOPEN_ANY"
  | "SUBTASK_ASSIGN" | "SUBTASK_MANAGE_ANY"
  | "USER_VIEW" | "USER_MANAGE_ROLE"
  | "REPORT_VIEW" | "SLA_VIEW" | "SLA_POLICY_MANAGE" | "SLA_CALENDAR_MANAGE"
  | "TICKET_CATEGORY_MANAGE" | "ROLE_MANAGE" | "AUTOMATION_RULE_MANAGE";

export type TicketUser = { id: string; name: string; surname: string; email: string };
export type TicketSubcategory = { id: number; code: string; name: string };
export type TicketCategory = { id: number; code: string; name: string; subcategories: TicketSubcategory[] };
export type Ticket = {
  id: number; title: string; description: string; status: TicketStatus;
  priority: TicketPriority; category: Omit<TicketCategory, "subcategories">;
  subcategory: TicketSubcategory; createdBy: TicketUser; assignees: TicketUser[];
  createdAt: string; updatedAt: string;
};
export type SlaState = "PENDING" | "MET" | "BREACHED";
export type TicketSla = {
  responseState: SlaState;
  responseDueAt: string;
  firstResponseAt: string | null;
  resolutionState: SlaState;
  resolutionDueAt: string;
  resolvedAt: string | null;
};
export type Comment = { id: number; ticketId: number; user: TicketUser; message: string; createdAt: string };
export type PageResponse<T> = { content: T[]; page: number; size: number; totalElements: number; totalPages: number; first: boolean; last: boolean };
export type TicketStatistics = { total: number; byStatus: Partial<Record<TicketStatus, number>>; byPriority: Partial<Record<TicketPriority, { count: number; percentage: number }>> };
export type User = TicketUser & { role: UserRole; createdAt: string; updatedAt: string; permissions: Permission[] };
export type TicketHistoryEvent = {
  id: number;
  eventType: "CREATED" | "UPDATED" | "ASSIGNED" | "STATUS_CHANGED" | "COMMENT_ADDED" | "REOPENED" | "DELETED";
  actor: TicketUser;
  oldValue: string | null;
  newValue: string | null;
  details: string | null;
  occurredAt: string;
};
export type Subtask = {
  id: number;
  ticketId: number;
  title: string;
  description: string | null;
  status: SubtaskStatus;
  createdBy: TicketUser;
  assignedTo: TicketUser | null;
  completedAt: string | null;
  createdAt: string;
  updatedAt: string;
};
export type SubtaskHistoryEvent = {
  id: number;
  eventType: "CREATED" | "UPDATED" | "ASSIGNED" | "UNASSIGNED" | "STATUS_CHANGED" | "COMPLETED" | "REOPENED" | "CANCELLED" | "DELETED";
  actor: TicketUser | null;
  oldValue: string | null;
  newValue: string | null;
  occurredAt: string;
};
