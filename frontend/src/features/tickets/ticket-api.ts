import { apiClient } from "@/lib/api-client";
import type { Comment, PageResponse, Subtask, SubtaskHistoryEvent, SubtaskStatus, Ticket, TicketCategory, TicketHistoryEvent, TicketPriority, TicketSla, TicketStatistics, User, UserRole } from "./types";

export function newIdempotencyKey() { return crypto.randomUUID(); }

export async function getTickets(params?: Record<string, string | number | undefined>) {
  return (await apiClient.get<PageResponse<Ticket>>("/tickets", { params })).data;
}
export async function getMyCreatedTickets(params?: Record<string, string | number | undefined>) {
  return (await apiClient.get<PageResponse<Ticket>>("/tickets/mine/created", { params })).data;
}
export async function getMyAssignedTickets(params?: Record<string, string | number | undefined>) {
  return (await apiClient.get<PageResponse<Ticket>>("/tickets/mine/assigned", { params })).data;
}
export async function getTicket(id: string | number) { return (await apiClient.get<Ticket>(`/tickets/${id}`)).data; }
export async function getTicketSla(id: string | number) { return (await apiClient.get<TicketSla>(`/tickets/${id}/sla`)).data; }
export async function getStatistics() { return (await apiClient.get<TicketStatistics>("/tickets/statistics")).data; }
export async function createTicket(input: { title: string; description: string; priority: TicketPriority; categoryId: number; subcategoryId: number; assigneeIds?: string[] }, idempotencyKey: string) {
  return (await apiClient.post<Ticket>("/tickets", input, { headers: { "Idempotency-Key": idempotencyKey } })).data;
}
export async function updateTicket(id: string | number, input: { title: string; description: string; priority: TicketPriority; categoryId: number; subcategoryId: number }) {
  return (await apiClient.put<Ticket>(`/tickets/${id}`, input)).data;
}
export async function deleteTicket(id: string | number) {
  await apiClient.delete(`/tickets/${id}`);
}
export async function assignTicket(id: string | number, userIds: string[]) { return (await apiClient.patch<Ticket>(`/tickets/${id}/assign`, { userIds })).data; }
export async function changeTicketStatus(id: string | number, status: import("./types").TicketStatus) {
  return (await apiClient.patch<Ticket>(`/tickets/${id}/status`, { status })).data;
}
export async function reopenTicket(id: string | number, reason: string) { return (await apiClient.post<Ticket>(`/tickets/${id}/reopen`, { reason })).data; }
export async function getComments(ticketId: string | number) { return (await apiClient.get<PageResponse<Comment>>(`/tickets/${ticketId}/comments`)).data; }
export async function createComment(ticketId: string | number, message: string, idempotencyKey: string) { return (await apiClient.post<Comment>(`/tickets/${ticketId}/comments`, { message }, { headers: { "Idempotency-Key": idempotencyKey } })).data; }
export async function getUsers() { return (await apiClient.get<PageResponse<User>>("/users", { params: { size: 100 } })).data; }
export async function getTicketCategories() { return (await apiClient.get<TicketCategory[]>("/ticket-categories")).data; }
export async function createTicketCategory(input: { code: string; name: string; sortOrder: number }) {
  return (await apiClient.post<TicketCategory>("/ticket-categories", input)).data;
}
export async function createTicketSubcategory(categoryId: number, input: { code: string; name: string; sortOrder: number }) {
  return (await apiClient.post<TicketCategory["subcategories"][number]>(`/ticket-categories/${categoryId}/subcategories`, input)).data;
}
export async function getTicketHistory(ticketId: string | number) { return (await apiClient.get<TicketHistoryEvent[]>(`/tickets/${ticketId}/history`)).data; }
export async function getSubtasks(ticketId: string | number) { return (await apiClient.get<Subtask[]>(`/tickets/${ticketId}/subtasks`)).data; }
export async function createSubtask(ticketId: string | number, input: { title: string; description?: string; assigneeId?: string }, idempotencyKey: string) { return (await apiClient.post<Subtask>(`/tickets/${ticketId}/subtasks`, input, { headers: { "Idempotency-Key": idempotencyKey } })).data; }
export async function updateSubtask(id: number, input: { title: string; description?: string }) { return (await apiClient.put<Subtask>(`/subtasks/${id}`, input)).data; }
export async function assignSubtask(id: number, userId: string) { return (await apiClient.patch<Subtask>(`/subtasks/${id}/assign`, { userId })).data; }
export async function unassignSubtask(id: number) { return (await apiClient.delete<Subtask>(`/subtasks/${id}/assignment`)).data; }
export async function changeSubtaskStatus(id: number, status: SubtaskStatus) { return (await apiClient.patch<Subtask>(`/subtasks/${id}/status`, { status })).data; }
export async function deleteSubtask(id: number) { await apiClient.delete(`/subtasks/${id}`); }
export async function getSubtaskHistory(id: number) { return (await apiClient.get<SubtaskHistoryEvent[]>(`/subtasks/${id}/history`)).data; }
export async function updateUserRole(userId: string, role: UserRole) {
  return (await apiClient.patch<User>(`/users/${userId}/role`, { role })).data;
}
export function getCurrentUserId() {
  if (typeof window === "undefined") return undefined;
  const token = sessionStorage.getItem("accessToken") ?? localStorage.getItem("accessToken");
  try {
    return token ? String(JSON.parse(atob(token.split(".")[1].replace(/-/g, "+").replace(/_/g, "/"))).sub) : undefined;
  } catch {
    return undefined;
  }
}
