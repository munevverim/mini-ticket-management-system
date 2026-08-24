import type { ActionType, AutomationExecutionStatus, AutomationTriggerType, ConditionOperator } from "./automation-api";

export const triggerLabels: Record<AutomationTriggerType, string> = {
  TICKET_CREATED: "Talep oluşturulduğunda",
  TICKET_UPDATED: "Talep güncellendiğinde",
  TICKET_STATUS_CHANGED: "Talep durumu değiştiğinde",
  TICKET_ASSIGNED: "Talep atandığında",
  TICKET_REOPENED: "Talep yeniden açıldığında",
  COMMENT_ADDED: "Yorum eklendiğinde",
};

export const operatorLabels: Record<ConditionOperator, string> = {
  EQUALS: "eşittir",
  NOT_EQUALS: "eşit değildir",
  IN: "içinde (virgülle ayırın)",
  GREATER_THAN: "büyüktür",
  LESS_THAN: "küçüktür",
  CONTAINS: "içerir",
};

export const conditionFields: { value: string; label: string; options?: { value: string; label: string }[] }[] = [
  { value: "priority", label: "Öncelik", options: [
    { value: "LOW", label: "Düşük" }, { value: "MEDIUM", label: "Orta" },
    { value: "HIGH", label: "Yüksek" }, { value: "CRITICAL", label: "Kritik" },
  ] },
  { value: "status", label: "Durum", options: [
    { value: "OPEN", label: "Açık" }, { value: "IN_PROGRESS", label: "İşlemde" },
    { value: "RESOLVED", label: "Çözüldü" }, { value: "CLOSED", label: "Kapalı" },
  ] },
  { value: "categoryName", label: "Kategori adı" },
  { value: "subcategoryName", label: "Alt kategori adı" },
  { value: "assigneeCount", label: "Atanan kişi sayısı" },
  { value: "title", label: "Başlık" },
];

export const actionTypeLabels: Record<ActionType, string> = {
  ASSIGN_USER: "Belirli bir kullanıcıya ata",
  ASSIGN_BY_ROLE: "Belirli bir role sahip kullanıcılara ata",
  CHANGE_STATUS: "Talep durumunu değiştir",
  ADD_COMMENT: "Otomatik yorum ekle",
  SEND_NOTIFICATION: "Bildirim gönder",
};

export const statusOptions = [
  { value: "OPEN", label: "Açık" }, { value: "IN_PROGRESS", label: "İşlemde" },
  { value: "RESOLVED", label: "Çözüldü" }, { value: "CLOSED", label: "Kapalı" },
];

export const executionStatusLabels: Record<AutomationExecutionStatus, string> = {
  SUCCESS: "Başarılı", FAILED: "Hata", SKIPPED: "Koşul eşleşmedi",
};

export const executionStatusClass: Record<AutomationExecutionStatus, string> = {
  SUCCESS: "bg-emerald-50 text-emerald-700", FAILED: "bg-red-50 text-red-700", SKIPPED: "bg-slate-100 text-slate-600",
};
