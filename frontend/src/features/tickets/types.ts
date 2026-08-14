export type TicketStatus = "OPEN" | "IN_PROGRESS" | "RESOLVED" | "CLOSED";
export type TicketPriority = "LOW" | "MEDIUM" | "HIGH" | "CRITICAL";
export type UserRole = "USER" | "MANAGER" | "ADMIN";

export type TicketUser = { id: number; name: string; surname: string; email: string };
export type Ticket = {
  id: number; title: string; description: string; status: TicketStatus;
  priority: TicketPriority; createdBy: TicketUser; assignedTo: TicketUser | null;
  createdAt: string; updatedAt: string;
};
export type Comment = { id: number; ticketId: number; user: TicketUser; message: string; createdAt: string };
export type PageResponse<T> = { content: T[]; page: number; size: number; totalElements: number; totalPages: number; first: boolean; last: boolean };
export type TicketStatistics = { total: number; byStatus: Partial<Record<TicketStatus, number>>; byPriority: Partial<Record<TicketPriority, { count: number; percentage: number }>> };
export type User = TicketUser & { role: UserRole; createdAt: string; updatedAt: string };
