import { apiClient } from "@/lib/api-client";
import type { PageResponse } from "@/features/tickets/types";

export type Notification = {
  id: number;
  type: "TICKET_CREATED" | "TICKET_ASSIGNED" | "TICKET_UPDATED" | "TICKET_DELETED" | "COMMENT_ADDED" | "SLA_WARNING" | "SLA_BREACHED";
  title: string;
  message: string;
  ticketId: number | null;
  actorId: string | null;
  actorName: string;
  read: boolean;
  createdAt: string;
};

export async function getNotifications() {
  return (await apiClient.get<PageResponse<Notification>>("/notifications", { params: { size: 20 } })).data;
}

export async function getUnreadNotificationCount() {
  return (await apiClient.get<number>("/notifications/unread-count")).data;
}

export async function markNotificationRead(id: number) {
  return (await apiClient.patch<Notification>(`/notifications/${id}/read`)).data;
}
