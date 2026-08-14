import { apiClient } from "@/lib/api-client";
import type { Comment, PageResponse, Ticket, TicketPriority, TicketStatistics, User, UserRole } from "./types";

export async function getTickets(params?: Record<string, string | number | undefined>) {
  return (await apiClient.get<PageResponse<Ticket>>("/tickets", { params })).data;
}
export async function getMyCreatedTickets(params?:Record<string,string|number|undefined>){return (await apiClient.get<PageResponse<Ticket>>("/tickets/mine/created",{params})).data}
export async function getMyAssignedTickets(params?:Record<string,string|number|undefined>){return (await apiClient.get<PageResponse<Ticket>>("/tickets/mine/assigned",{params})).data}
export async function getTicket(id: number) { return (await apiClient.get<Ticket>(`/tickets/${id}`)).data; }
export async function getStatistics() { return (await apiClient.get<TicketStatistics>("/tickets/statistics")).data; }
export async function createTicket(input: { title: string; description: string; priority: TicketPriority; assigneeId?: number }) {
  return (await apiClient.post<Ticket>("/tickets", input)).data;
}
export async function updateTicket(id:number,input:{title:string;description:string;priority:TicketPriority}){return (await apiClient.put<Ticket>(`/tickets/${id}`,input)).data}
export async function deleteTicket(id:number){await apiClient.delete(`/tickets/${id}`)}
export async function assignTicket(id: number, userId: number) { return (await apiClient.patch<Ticket>(`/tickets/${id}/assign`, { userId })).data; }
export async function changeTicketStatus(id:number,status:import("./types").TicketStatus){return (await apiClient.patch<Ticket>(`/tickets/${id}/status`,{status})).data}
export async function getComments(ticketId: number) { return (await apiClient.get<PageResponse<Comment>>(`/tickets/${ticketId}/comments`)).data; }
export async function createComment(ticketId: number, message: string) { return (await apiClient.post<Comment>(`/tickets/${ticketId}/comments`, { message })).data; }
export async function getUsers() { return (await apiClient.get<PageResponse<User>>("/users", { params: { size: 100 } })).data; }
export async function updateUserRole(userId: number, role: UserRole) {
  return (await apiClient.patch<User>(`/users/${userId}/role`, { role })).data;
}
export function getCurrentUserId() {
  if (typeof window === "undefined") return undefined;
  const token = sessionStorage.getItem("accessToken") ?? localStorage.getItem("accessToken");
  try { return token ? Number(JSON.parse(atob(token.split(".")[1].replace(/-/g, "+").replace(/_/g, "/"))).sub) : undefined; } catch { return undefined; }
}
