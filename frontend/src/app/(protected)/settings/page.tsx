"use client";

import { useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { Bell, LoaderCircle } from "lucide-react";
import { PageHeading, inputClass } from "@/features/tickets/components/ticket-ui";
import {
  getNotificationPreferences,
  updateNotificationPreferences,
  type Notification,
} from "@/features/notifications/notification-api";
import { usePreferences } from "@/providers/preferences-provider";
import { getErrorMessage } from "@/lib/api-client";

type NotificationType = Notification["type"];

const labels: Record<"tr" | "en", Record<NotificationType, string>> = {
  tr: {
    TICKET_CREATED: "Yeni bir ticket oluşturulduğunda",
    TICKET_ASSIGNED: "Bana bir ticket atandığında",
    TICKET_UPDATED: "İlgili olduğum ticket güncellendiğinde",
    TICKET_REOPENED: "Ticket yeniden açıldığında",
    TICKET_DELETED: "Ticket silindiğinde",
    COMMENT_ADDED: "Ticket'a yorum eklendiğinde",
    SUBTASK_ASSIGNED: "Bana bir alt görev atandığında",
    SUBTASK_COMPLETED: "Alt görev tamamlandığında",
    SUBTASK_REOPENED: "Alt görev yeniden açıldığında",
    SLA_WARNING: "İlk yanıt SLA süresi yaklaşırken",
    SLA_BREACHED: "İlk yanıt SLA süresi ihlal edildiğinde",
    SLA_RESOLUTION_APPROACHING: "Çözüm SLA süresi yaklaşırken",
    SLA_RESOLUTION_CRITICAL: "Çözüm SLA kritik seviyeye geldiğinde",
    SLA_RESOLUTION_BREACHED: "Çözüm SLA süresi ihlal edildiğinde",
  },
  en: {
    TICKET_CREATED: "When a new ticket is created",
    TICKET_ASSIGNED: "When a ticket is assigned to me",
    TICKET_UPDATED: "When a relevant ticket is updated",
    TICKET_REOPENED: "When a ticket is reopened",
    TICKET_DELETED: "When a ticket is deleted",
    COMMENT_ADDED: "When a comment is added to a ticket",
    SUBTASK_ASSIGNED: "When a subtask is assigned to me",
    SUBTASK_COMPLETED: "When a subtask is completed",
    SUBTASK_REOPENED: "When a subtask is reopened",
    SLA_WARNING: "When the first-response SLA is approaching",
    SLA_BREACHED: "When the first-response SLA is breached",
    SLA_RESOLUTION_APPROACHING: "When the resolution SLA is approaching",
    SLA_RESOLUTION_CRITICAL: "When the resolution SLA becomes critical",
    SLA_RESOLUTION_BREACHED: "When the resolution SLA is breached",
  },
};

export default function SettingsPage() {
  const { language, setLanguage, theme, setTheme, t } = usePreferences();
  const queryClient = useQueryClient();
  const preferenceQuery = useQuery({
    queryKey: ["notification-preferences"],
    queryFn: getNotificationPreferences,
  });
  const [draft, setDraft] = useState<Partial<Record<NotificationType, boolean>>>({});

  const savePreferences = useMutation({
    mutationFn: () => updateNotificationPreferences(
      (preferenceQuery.data ?? []).map(item => ({ type: item.type, enabled: draft[item.type] ?? item.enabled })),
    ),
    onSuccess: data => {
      queryClient.setQueryData(["notification-preferences"], data);
      setDraft({});
      queryClient.invalidateQueries({ queryKey: ["notifications"] });
    },
  });

  return <div className="mx-auto max-w-[900px]">
    <PageHeading title={t("settings")} description={`Sistem › ${t("settings")}`}/>

    <section className="mt-5 rounded-xl border border-slate-200 bg-white p-6 shadow-sm">
      <h2 className="font-bold">{t("general")}</h2>
      <div className="mt-6 grid gap-5 sm:grid-cols-2">
        <label className="text-sm font-semibold">{t("language")}
          <select value={language} onChange={event => setLanguage(event.target.value as "tr" | "en")} className={`${inputClass} mt-2`}>
            <option value="tr">Türkçe</option><option value="en">English</option>
          </select>
        </label>
        <label className="text-sm font-semibold">{t("theme")}
          <select value={theme} onChange={event => setTheme(event.target.value as "light" | "dark")} className={`${inputClass} mt-2`}>
            <option value="light">{t("light")}</option><option value="dark">{t("dark")}</option>
          </select>
        </label>
      </div>
      <p className="mt-6 rounded-lg bg-blue-50 p-3 text-sm text-blue-700">Tercihler bu tarayıcıda otomatik olarak kaydedilir.</p>
    </section>

    <section className="mt-5 rounded-xl border border-slate-200 bg-white p-6 shadow-sm">
      <div className="flex items-center gap-3">
        <Bell className="size-5 text-blue-600"/>
        <div>
          <h2 className="font-bold">{language === "tr" ? "Bildirim tercihleri" : "Notification preferences"}</h2>
          <p className="text-sm text-slate-500">{language === "tr" ? "Almak istediğiniz uygulama içi bildirimleri seçin." : "Choose the in-app notifications you want to receive."}</p>
        </div>
      </div>

      {preferenceQuery.isLoading ? <div className="flex justify-center py-10"><LoaderCircle className="size-6 animate-spin text-blue-600"/></div>
        : preferenceQuery.isError ? <p className="mt-6 rounded-lg bg-red-50 p-3 text-sm text-red-700">{language === "tr" ? "Bildirim tercihleri yüklenemedi." : "Notification preferences could not be loaded."}</p>
          : <div className="mt-6 divide-y divide-slate-100">
            {preferenceQuery.data?.map(item => <label key={item.type} className={`flex items-center justify-between gap-4 py-4 ${item.mandatory ? "cursor-not-allowed" : "cursor-pointer"}`}>
              <span>
                <span className="block text-sm font-medium text-slate-800">{labels[language][item.type]}</span>
                {item.mandatory && <span className="mt-1 block text-xs text-amber-700">{language === "tr" ? "Kritik bildirim, kapatılamaz" : "Critical notification, cannot be disabled"}</span>}
              </span>
              <input
                type="checkbox"
                checked={draft[item.type] ?? item.enabled}
                disabled={item.mandatory}
                onChange={event => setDraft(current => ({ ...current, [item.type]: event.target.checked }))}
                className="size-5 accent-blue-600"
              />
            </label>)}
          </div>}

      {savePreferences.isError && <p className="mt-4 text-sm text-red-600">{getErrorMessage(savePreferences.error, language === "tr" ? "Tercihler kaydedilemedi. Lütfen tekrar deneyin." : "Preferences could not be saved. Please try again.")}</p>}
      {savePreferences.isSuccess && <p className="mt-4 text-sm text-emerald-700">{language === "tr" ? "Bildirim tercihleri kaydedildi." : "Notification preferences saved."}</p>}
      <div className="mt-6 flex justify-end">
        <button
          type="button"
          disabled={!preferenceQuery.data || savePreferences.isPending}
          onClick={() => savePreferences.mutate()}
          className="rounded-lg bg-blue-600 px-5 py-2.5 text-sm font-semibold text-white hover:bg-blue-700 disabled:cursor-not-allowed disabled:opacity-50"
        >
          {savePreferences.isPending ? (language === "tr" ? "Kaydediliyor..." : "Saving...") : t("save")}
        </button>
      </div>
    </section>
  </div>;
}
