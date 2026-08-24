import type { Permission } from "@/features/tickets/types";

export const permissionLabels: Record<Permission, string> = {
  TICKET_ASSIGN: "Talep atama",
  TICKET_VIEW_ANY: "Tüm talepleri görüntüleme",
  TICKET_UPDATE_ANY: "Tüm talepleri düzenleme",
  TICKET_DELETE_ANY: "Tüm talepleri silme",
  TICKET_STATUS_CHANGE_ANY: "Tüm taleplerin durumunu değiştirme",
  TICKET_REOPEN_ANY: "Tüm talepleri yeniden açma",
  SUBTASK_ASSIGN: "Alt görev atama",
  SUBTASK_MANAGE_ANY: "Tüm alt görevleri yönetme",
  USER_VIEW: "Kullanıcıları görüntüleme",
  USER_MANAGE_ROLE: "Kullanıcı rolü atama",
  ROLE_MANAGE: "Rolleri yönetme",
  REPORT_VIEW: "Raporları görüntüleme",
  SLA_VIEW: "SLA takibini görüntüleme",
  SLA_POLICY_MANAGE: "SLA politikalarını yönetme",
  SLA_CALENDAR_MANAGE: "SLA takvimlerini yönetme",
  TICKET_CATEGORY_MANAGE: "Kategorileri yönetme",
  AUTOMATION_RULE_MANAGE: "Otomasyon kurallarını yönetme",
};

export const permissionGroups: { label: string; permissions: Permission[] }[] = [
  { label: "Talepler", permissions: ["TICKET_ASSIGN", "TICKET_VIEW_ANY", "TICKET_UPDATE_ANY", "TICKET_DELETE_ANY", "TICKET_STATUS_CHANGE_ANY", "TICKET_REOPEN_ANY"] },
  { label: "Alt görevler", permissions: ["SUBTASK_ASSIGN", "SUBTASK_MANAGE_ANY"] },
  { label: "Kullanıcılar ve roller", permissions: ["USER_VIEW", "USER_MANAGE_ROLE", "ROLE_MANAGE"] },
  { label: "Raporlama ve SLA", permissions: ["REPORT_VIEW", "SLA_VIEW", "SLA_POLICY_MANAGE", "SLA_CALENDAR_MANAGE"] },
  { label: "Diğer", permissions: ["TICKET_CATEGORY_MANAGE"] },
  { label: "Otomasyon", permissions: ["AUTOMATION_RULE_MANAGE"] },
];
