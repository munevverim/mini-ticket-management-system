import { apiClient } from "@/lib/api-client";
import type { TicketPriority, TicketStatus, TicketUser } from "@/features/tickets/types";

export type SlaPhase = "RESPONSE" | "RESOLUTION";
export type SlaOperationalState = "BREACHED" | "WARNING" | "ON_TRACK" | "MET";

export type SlaOperation = {
  ticketId: number;
  title: string;
  priority: TicketPriority;
  ticketStatus: TicketStatus;
  categoryName: string;
  assignee: TicketUser | null;
  slaPhase: SlaPhase;
  operationalState: SlaOperationalState;
  dueAt: string;
  completedAt: string | null;
  remainingSeconds: number;
};

export type SlaOperationsResponse = {
  summary: { breached: number; warning: number; onTrack: number; met: number };
  content: SlaOperation[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
};

export type SlaOperationParams = {
  search?: string;
  state?: SlaOperationalState;
  phase?: SlaPhase;
  priority?: TicketPriority;
  ticketStatus?: TicketStatus;
  assigneeId?: string;
  unassigned?: boolean;
  categoryId?: number;
  page: number;
  size: number;
};

export async function getSlaOperations(params: SlaOperationParams) {
  return (await apiClient.get<SlaOperationsResponse>("/sla/operations", { params })).data;
}
