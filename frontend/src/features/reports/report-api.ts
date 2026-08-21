import { apiClient } from "@/lib/api-client";

export type ReportDistribution = { key: string; count: number; percentage: number };
export type TicketReport = {
  from: string;
  to: string;
  summary: {
    total: number; open: number; inProgress: number; resolved: number; closed: number;
    unassigned: number; highPriority: number; closureRate: number;
    averageFirstResponseHours: number | null; averageResolutionHours: number | null;
    responseSlaMeasured: number; responseSlaMet: number; responseSlaRate: number;
    resolutionSlaMeasured: number; resolutionSlaMet: number; resolutionSlaRate: number;
    activeSlaBreached: number;
  };
  byStatus: ReportDistribution[];
  byPriority: ReportDistribution[];
  dailyTrend: { date: string; created: number; closed: number }[];
  aging: { key: string; count: number }[];
  oldestOpenTickets: { id: number; title: string; priority: string; status: string; assigneeName: string | null; createdAt: string; ageDays: number }[];
};

export async function getTicketReport(params: { from: string; to: string; assigneeId?: string }) {
  return (await apiClient.get<TicketReport>("/reports/tickets", { params })).data;
}

export type WorkloadReport = {
  from: string;
  to: string;
  workload: {
    userId: string; name: string;
    currentTotal: number; currentOpen: number; currentInProgress: number; currentResolved: number; currentClosed: number;
    assignedInRange: number; closedInRange: number; avgAssignmentHours: number | null;
  }[];
};

export async function getWorkloadReport(params: { from: string; to: string }) {
  return (await apiClient.get<WorkloadReport>("/reports/workload", { params })).data;
}

export type PerformanceReport = {
  from: string;
  to: string;
  performance: {
    userId: string; name: string;
    responsesGiven: number; avgResponseHours: number | null; responseMet: number; responseMetRate: number;
    resolutionsGiven: number; avgResolutionHours: number | null; resolutionMet: number; resolutionMetRate: number;
  }[];
};

export async function getPerformanceReport(params: { from: string; to: string }) {
  return (await apiClient.get<PerformanceReport>("/reports/performance", { params })).data;
}
