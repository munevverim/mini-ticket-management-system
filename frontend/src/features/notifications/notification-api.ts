import { apiClient } from "@/lib/api-client";
import type { PageResponse } from "@/features/tickets/types";

export type Notification = {
  id: number;
  type: "TICKET_CREATED" | "TICKET_ASSIGNED" | "TICKET_UPDATED" | "TICKET_REOPENED" | "TICKET_DELETED" | "COMMENT_ADDED" | "SUBTASK_ASSIGNED" | "SUBTASK_COMPLETED" | "SUBTASK_REOPENED" | "SLA_WARNING" | "SLA_BREACHED" | "SLA_RESOLUTION_APPROACHING" | "SLA_RESOLUTION_CRITICAL" | "SLA_RESOLUTION_BREACHED";
  title: string;
  message: string;
  ticketId: number | null;
  actorId: string | null;
  actorName: string;
  read: boolean;
  createdAt: string;
};

export function notificationAppearance(type: Notification["type"], read: boolean) {
  switch (type) {
    case "SLA_RESOLUTION_APPROACHING":
      return { item: "border-l-4 border-l-amber-400 bg-amber-50/80 hover:bg-amber-100/70", dot: read ? "bg-amber-300" : "bg-amber-500" };
    case "SLA_RESOLUTION_CRITICAL":
      return { item: "border-l-4 border-l-orange-500 bg-orange-50/80 hover:bg-orange-100/70", dot: read ? "bg-orange-300" : "bg-orange-600" };
    case "SLA_RESOLUTION_BREACHED":
      return { item: "border-l-4 border-l-red-600 bg-red-50/90 hover:bg-red-100/80", dot: read ? "bg-red-300" : "bg-red-600" };
    default:
      return { item: read ? "hover:bg-slate-50" : "bg-blue-50/60 hover:bg-slate-50", dot: read ? "bg-transparent" : "bg-blue-600" };
  }
}

export async function getNotifications(page = 0, size = 20) {
  return (await apiClient.get<PageResponse<Notification>>("/notifications", { params: { page, size } })).data;
}

export async function getUnreadNotificationCount() {
  return (await apiClient.get<number>("/notifications/unread-count")).data;
}

export async function markNotificationRead(id: number) {
  return (await apiClient.patch<Notification>(`/notifications/${id}/read`)).data;
}

export async function markAllNotificationsRead() {
  return (await apiClient.patch<{ updatedCount: number }>("/notifications/read-all")).data;
}

export type NotificationPreference = {
  type: Notification["type"];
  enabled: boolean;
  mandatory: boolean;
};

export async function getNotificationPreferences() {
  return (await apiClient.get<NotificationPreference[]>("/notification-preferences")).data;
}

export async function updateNotificationPreferences(preferences: Array<Pick<NotificationPreference, "type" | "enabled">>) {
  return (await apiClient.put<NotificationPreference[]>("/notification-preferences", { preferences })).data;
}
