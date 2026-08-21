"use client";

import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { Settings2 } from "lucide-react";
import { useState } from "react";
import { hasPermission, useCurrentUser } from "@/features/users/current-user";
import { EmptyState, inputClass, PriorityBadge } from "@/features/tickets/components/ticket-ui";
import { getErrorMessage } from "@/lib/api-client";
import { getBusinessCalendars, getSlaPolicies, updateSlaPolicy, type BusinessCalendar, type SlaPolicy, type UpdateSlaPolicyPayload } from "./sla-api";

type FormState = { name: string; responseMinutes: number; resolutionMinutes: number; calendarId: number | null };

function toForm(policy: SlaPolicy): FormState {
  return {
    name: policy.name,
    responseMinutes: Math.round(policy.responseTargetSeconds / 60),
    resolutionMinutes: Math.round(policy.resolutionTargetSeconds / 60),
    calendarId: policy.calendarId,
  };
}

function formatMinutes(minutes: number) {
  if (minutes < 60) return `${minutes} dk`;
  const hours = Math.floor(minutes / 60);
  const rest = minutes % 60;
  if (hours < 24) return rest ? `${hours} sa ${rest} dk` : `${hours} sa`;
  const days = Math.floor(hours / 24);
  const restHours = hours % 24;
  return restHours ? `${days} gün ${restHours} sa` : `${days} gün`;
}

export function SlaPolicyManagement() {
  const { data: currentUser, isLoading: userLoading } = useCurrentUser();
  const allowed = hasPermission(currentUser, "SLA_POLICY_MANAGE");
  const policies = useQuery({ queryKey: ["sla-policies"], queryFn: getSlaPolicies, enabled: allowed });
  const calendars = useQuery({ queryKey: ["business-calendars"], queryFn: getBusinessCalendars, enabled: allowed });

  if (userLoading) return <EmptyState>Kullanıcı bilgileri yükleniyor...</EmptyState>;
  if (!allowed) return null;

  return <section className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">
    <div className="flex items-center gap-3">
      <span className="grid size-10 place-items-center rounded-lg bg-blue-50 text-blue-700"><Settings2 size={20} /></span>
      <div><h2 className="font-bold text-slate-900">SLA politikaları</h2><p className="text-sm text-slate-500">Önceliğe göre ilk yanıt ve çözüm hedef sürelerini, mesai takvimini yönetin</p></div>
    </div>
    {policies.isLoading ? <p className="py-10 text-center text-sm text-slate-400">Politikalar yükleniyor...</p> :
      <div className="mt-6 space-y-4">
        {policies.data?.map(policy => <PolicyRow key={policy.priority} policy={policy} calendars={calendars.data ?? []} />)}
      </div>}
  </section>;
}

function PolicyRow({ policy, calendars }: { policy: SlaPolicy; calendars: BusinessCalendar[] }) {
  const queryClient = useQueryClient();
  const [form, setForm] = useState<FormState>(() => toForm(policy));
  const update = useMutation({
    mutationFn: (payload: UpdateSlaPolicyPayload) => updateSlaPolicy(policy.priority, payload),
    onSuccess: async () => { await queryClient.invalidateQueries({ queryKey: ["sla-policies"] }); },
  });
  const invalid = form.responseMinutes >= form.resolutionMinutes;

  return <div className="rounded-xl border border-slate-200 p-4">
    <div className="flex flex-wrap items-center justify-between gap-3">
      <div className="flex items-center gap-3"><PriorityBadge priority={policy.priority} /><span className="text-xs font-medium text-slate-400">v{policy.version}</span></div>
      <span className="text-xs text-slate-400">Mevcut: {formatMinutes(Math.round(policy.responseTargetSeconds / 60))} yanıt · {formatMinutes(Math.round(policy.resolutionTargetSeconds / 60))} çözüm · {policy.calendarName ?? "7/24 (Sürekli)"}</span>
    </div>
    <div className="mt-4 grid gap-3 sm:grid-cols-2 xl:grid-cols-[1fr_140px_140px_1fr_auto] xl:items-end">
      <label className="block text-sm font-semibold text-slate-700">Politika adı
        <input value={form.name} maxLength={100} onChange={event => setForm({ ...form, name: event.target.value })} className={`${inputClass} mt-2`} />
      </label>
      <label className="block text-sm font-semibold text-slate-700">İlk yanıt (dk)
        <input type="number" min={1} value={form.responseMinutes} onChange={event => setForm({ ...form, responseMinutes: Number(event.target.value) })} className={`${inputClass} mt-2`} />
      </label>
      <label className="block text-sm font-semibold text-slate-700">Çözüm (dk)
        <input type="number" min={1} value={form.resolutionMinutes} onChange={event => setForm({ ...form, resolutionMinutes: Number(event.target.value) })} className={`${inputClass} mt-2`} />
      </label>
      <label className="block text-sm font-semibold text-slate-700">Mesai takvimi
        <select
          value={form.calendarId ?? ""}
          onChange={event => setForm({ ...form, calendarId: event.target.value ? Number(event.target.value) : null })}
          className={`${inputClass} mt-2`}
        >
          <option value="">7/24 (Sürekli)</option>
          {calendars.map(calendar => <option key={calendar.id} value={calendar.id}>{calendar.name}</option>)}
        </select>
      </label>
      <button
        disabled={update.isPending || invalid || !form.name.trim()}
        onClick={() => update.mutate({ name: form.name, responseTargetSeconds: form.responseMinutes * 60, resolutionTargetSeconds: form.resolutionMinutes * 60, calendarId: form.calendarId })}
        className="h-11 rounded-lg bg-blue-600 px-4 text-sm font-semibold text-white disabled:opacity-50"
      >{update.isPending ? "Kaydediliyor..." : "Kaydet"}</button>
    </div>
    {invalid && <p className="mt-2 text-sm text-red-600">İlk yanıt süresi, çözüm süresinden kısa olmalıdır.</p>}
    {update.isError && <p className="mt-2 text-sm text-red-600">{getErrorMessage(update.error, "Politika güncellenemedi.")}</p>}
  </div>;
}
