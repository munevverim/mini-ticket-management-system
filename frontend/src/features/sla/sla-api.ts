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
  calendarId: number | null;
  calendarName: string | null;
};

export type UpdateSlaPolicyPayload = {
  name: string;
  responseTargetSeconds: number;
  resolutionTargetSeconds: number;
  calendarId: number | null;
};

export async function getSlaPolicies() {
  return (await apiClient.get<SlaPolicy[]>("/sla/policies")).data;
}

export async function updateSlaPolicy(priority: TicketPriority, payload: UpdateSlaPolicyPayload) {
  return (await apiClient.put<SlaPolicy>(`/sla/policies/${priority}`, payload)).data;
}

export type BusinessCalendarHour = { dayOfWeek: number; startTime: string; endTime: string };
export type BusinessCalendar = {
  id: number;
  name: string;
  timezone: string;
  holidayCalendarId: number | null;
  holidayCalendarName: string | null;
  hours: BusinessCalendarHour[];
};

export async function getBusinessCalendars() {
  return (await apiClient.get<BusinessCalendar[]>("/sla/business-calendars")).data;
}

export type SaveBusinessCalendarPayload = { name: string; timezone: string; holidayCalendarId: number | null };

export async function createBusinessCalendar(payload: SaveBusinessCalendarPayload) {
  return (await apiClient.post<BusinessCalendar>("/sla/business-calendars", payload)).data;
}

export async function updateBusinessCalendar(id: number, payload: SaveBusinessCalendarPayload) {
  return (await apiClient.put<BusinessCalendar>(`/sla/business-calendars/${id}`, payload)).data;
}

export async function updateBusinessCalendarHours(id: number, payload: { hours: BusinessCalendarHour[] }) {
  return (await apiClient.put<BusinessCalendar>(`/sla/business-calendars/${id}/hours`, payload)).data;
}

export type HolidayDate = { id: number; date: string; name: string | null };
export type HolidayCalendar = { id: number; name: string; dates: HolidayDate[] };

export async function getHolidayCalendars() {
  return (await apiClient.get<HolidayCalendar[]>("/sla/holiday-calendars")).data;
}

export async function createHolidayCalendar(payload: { name: string }) {
  return (await apiClient.post<HolidayCalendar>("/sla/holiday-calendars", payload)).data;
}

export async function addHolidayDate(calendarId: number, payload: { date: string; name: string }) {
  return (await apiClient.post<HolidayCalendar>(`/sla/holiday-calendars/${calendarId}/dates`, payload)).data;
}

export async function removeHolidayDate(calendarId: number, dateId: number) {
  await apiClient.delete(`/sla/holiday-calendars/${calendarId}/dates/${dateId}`);
}
