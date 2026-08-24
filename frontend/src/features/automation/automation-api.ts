"use client";
import { apiClient } from "@/lib/api-client";

export type AutomationTriggerType =
  | "TICKET_CREATED" | "TICKET_UPDATED" | "TICKET_STATUS_CHANGED"
  | "TICKET_ASSIGNED" | "TICKET_REOPENED" | "COMMENT_ADDED";

export type ConditionOperator = "EQUALS" | "NOT_EQUALS" | "IN" | "GREATER_THAN" | "LESS_THAN" | "CONTAINS";

export type ConditionNode = {
  all?: ConditionNode[] | null;
  any?: ConditionNode[] | null;
  field?: string | null;
  op?: ConditionOperator | null;
  value?: string | null;
};

export type ActionType = "ASSIGN_USER" | "ASSIGN_BY_ROLE" | "CHANGE_STATUS" | "ADD_COMMENT" | "SEND_NOTIFICATION";

export type ActionSpec = { type: ActionType; params: Record<string, string> };

export type AutomationRule = {
  id: number; name: string; description: string | null; triggerType: AutomationTriggerType;
  conditions: ConditionNode; actions: ActionSpec[];
  enabled: boolean; priority: number;
  createdById: string; createdByName: string; createdAt: string; updatedAt: string;
};

export type SaveAutomationRulePayload = {
  name: string; description: string; triggerType: AutomationTriggerType;
  conditions: ConditionNode; actions: ActionSpec[]; priority: number;
};

export type AutomationExecutionStatus = "SUCCESS" | "FAILED" | "SKIPPED";
export type AutomationExecutionLog = {
  id: number; ruleId: number; eventId: number; matched: boolean;
  status: AutomationExecutionStatus; errorMessage: string | null; executedAt: string;
};

export async function getAutomationRules() {
  return (await apiClient.get<AutomationRule[]>("/automation-rules")).data;
}
export async function createAutomationRule(payload: SaveAutomationRulePayload) {
  return (await apiClient.post<AutomationRule>("/automation-rules", payload)).data;
}
export async function updateAutomationRule(id: number, payload: SaveAutomationRulePayload) {
  return (await apiClient.put<AutomationRule>(`/automation-rules/${id}`, payload)).data;
}
export async function setAutomationRuleEnabled(id: number, enabled: boolean) {
  return (await apiClient.patch<AutomationRule>(`/automation-rules/${id}/enabled`, { enabled })).data;
}
export async function deleteAutomationRule(id: number) {
  await apiClient.delete(`/automation-rules/${id}`);
}
export async function getAutomationRuleLogs(id: number) {
  return (await apiClient.get<AutomationExecutionLog[]>(`/automation-rules/${id}/logs`, { params: { limit: 50 } })).data;
}
