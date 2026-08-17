export type TicketStatus = "OPEN" | "IN_PROGRESS" | "RESOLVED" | "CLOSED";
export type TicketPriority = "LOW" | "MEDIUM" | "HIGH" | "CRITICAL";
export type UserRole = "USER" | "MANAGER" | "ADMIN";

export type TicketUser = { id: string; name: string; surname: string; email: string };
export type TicketSubcategory = { id: number; code: string; name: string };
export type TicketCategory = { id: number; code: string; name: string; subcategories: TicketSubcategory[] };
export type Ticket = {
  id: number; title: string; description: string; status: TicketStatus;
  priority: TicketPriority; category: Omit<TicketCategory, "subcategories">;
  subcategory: TicketSubcategory; createdBy: TicketUser; assignedTo: TicketUser | null;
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
export type User = TicketUser & { role: UserRole; createdAt: string; updatedAt: string };
export type TicketHistoryEvent = {
  id: number;
  eventType: "CREATED" | "UPDATED" | "ASSIGNED" | "STATUS_CHANGED" | "COMMENT_ADDED" | "DELETED";
  actor: TicketUser;
  oldValue: string | null;
  newValue: string | null;
  occurredAt: string;
};
