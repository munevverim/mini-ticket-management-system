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
  assignees: TicketUser[];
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

export type SlaPolicy = {
  id: number;
  name: string;
  priority: TicketPriority;
  version: number;
  responseTargetSeconds: number;
  resolutionTargetSeconds: number;
  effectiveFrom: string;
};

export type UpdateSlaPolicyPayload = {
  name: string;
  responseTargetSeconds: number;
  resolutionTargetSeconds: number;
};

export async function getSlaPolicies() {
  return (await apiClient.get<SlaPolicy[]>("/sla/policies")).data;
}

export async function updateSlaPolicy(priority: TicketPriority, payload: UpdateSlaPolicyPayload) {
  return (await apiClient.put<SlaPolicy>(`/sla/policies/${priority}`, payload)).data;
}
