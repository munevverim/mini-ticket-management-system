"use client";

import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { CalendarDays, Plus, Trash2 } from "lucide-react";
import { useState, type FormEvent } from "react";
import { hasPermission, useCurrentUser } from "@/features/users/current-user";
import { EmptyState, inputClass } from "@/features/tickets/components/ticket-ui";
import { getErrorMessage } from "@/lib/api-client";
import {
  addHolidayDate,
  createBusinessCalendar,
  createHolidayCalendar,
  getBusinessCalendars,
  getHolidayCalendars,
  removeHolidayDate,
  updateBusinessCalendar,
  updateBusinessCalendarHours,
  type BusinessCalendar,
  type HolidayCalendar,
} from "./sla-api";

const dayLabels: Record<number, string> = { 1: "Pzt", 2: "Sal", 3: "Çar", 4: "Per", 5: "Cum", 6: "Cmt", 7: "Paz" };
const dayOrder = [1, 2, 3, 4, 5, 6, 7];

export function BusinessCalendarManagement() {
  const { data: currentUser, isLoading: userLoading } = useCurrentUser();
  const allowed = hasPermission(currentUser, "SLA_CALENDAR_MANAGE");
  const holidayCalendars = useQuery({ queryKey: ["holiday-calendars"], queryFn: getHolidayCalendars, enabled: allowed });
  const businessCalendars = useQuery({ queryKey: ["business-calendars-admin"], queryFn: getBusinessCalendars, enabled: allowed });

  if (userLoading) return <EmptyState>Kullanıcı bilgileri yükleniyor...</EmptyState>;
  if (!allowed) return null;

  return <section className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">
    <div className="flex items-center gap-3">
      <span className="grid size-10 place-items-center rounded-lg bg-violet-50 text-violet-700"><CalendarDays size={20} /></span>
      <div><h2 className="font-bold text-slate-900">Mesai ve tatil takvimleri</h2><p className="text-sm text-slate-500">SLA politikalarına bağlanabilecek mesai saatlerini ve resmi tatilleri yönetin</p></div>
    </div>
    <div className="mt-6 grid gap-6 xl:grid-cols-2">
      <HolidayCalendarsPanel calendars={holidayCalendars.data ?? []} isLoading={holidayCalendars.isLoading} />
      <BusinessCalendarsPanel calendars={businessCalendars.data ?? []} holidayCalendars={holidayCalendars.data ?? []} isLoading={businessCalendars.isLoading} />
    </div>
  </section>;
}

function HolidayCalendarsPanel({ calendars, isLoading }: { calendars: HolidayCalendar[]; isLoading: boolean }) {
  const queryClient = useQueryClient();
  const [newName, setNewName] = useState("");
  const create = useMutation({
    mutationFn: () => createHolidayCalendar({ name: newName.trim() }),
    onSuccess: async () => { setNewName(""); await queryClient.invalidateQueries({ queryKey: ["holiday-calendars"] }); },
  });

  return <div>
    <h3 className="font-semibold text-slate-800">Tatil takvimleri</h3>
    <form onSubmit={(event: FormEvent) => { event.preventDefault(); if (newName.trim()) create.mutate(); }} className="mt-3 flex gap-2">
      <input value={newName} onChange={event => setNewName(event.target.value)} placeholder="Yeni tatil takvimi adı" maxLength={100} className={`${inputClass} flex-1`} />
      <button disabled={create.isPending || !newName.trim()} className="h-11 shrink-0 rounded-lg bg-blue-600 px-4 text-sm font-semibold text-white disabled:opacity-50">Ekle</button>
    </form>
    {create.isError && <p className="mt-2 text-sm text-red-600">{getErrorMessage(create.error, "Takvim oluşturulamadı.")}</p>}
    {isLoading ? <p className="mt-4 text-sm text-slate-400">Yükleniyor...</p> :
      <div className="mt-4 space-y-4">
        {calendars.length ? calendars.map(calendar => <HolidayCalendarCard key={calendar.id} calendar={calendar} />)
          : <p className="text-sm text-slate-400">Henüz tatil takvimi yok.</p>}
      </div>}
  </div>;
}

function HolidayCalendarCard({ calendar }: { calendar: HolidayCalendar }) {
  const queryClient = useQueryClient();
  const [date, setDate] = useState("");
  const [name, setName] = useState("");
  const addDate = useMutation({
    mutationFn: () => addHolidayDate(calendar.id, { date, name: name.trim() }),
    onSuccess: async () => { setDate(""); setName(""); await queryClient.invalidateQueries({ queryKey: ["holiday-calendars"] }); },
  });
  const removeDate = useMutation({
    mutationFn: (dateId: number) => removeHolidayDate(calendar.id, dateId),
    onSuccess: async () => { await queryClient.invalidateQueries({ queryKey: ["holiday-calendars"] }); },
  });

  return <div className="rounded-xl border border-slate-200 p-4">
    <p className="font-semibold text-slate-800">{calendar.name}</p>
    <div className="mt-3 flex flex-wrap gap-2">
      {calendar.dates.length ? calendar.dates.map(item => <span key={item.id} className="flex items-center gap-1.5 rounded-full bg-slate-100 py-1 pl-3 pr-1.5 text-xs text-slate-600">
        {new Intl.DateTimeFormat("tr-TR").format(new Date(item.date))}{item.name ? ` · ${item.name}` : ""}
        <button
          onClick={() => removeDate.mutate(item.id)}
          disabled={removeDate.isPending}
          aria-label="Tarihi kaldır"
          className="rounded-full p-0.5 text-slate-400 hover:bg-slate-200 hover:text-red-600 disabled:opacity-50"
        ><Trash2 size={12} /></button>
      </span>) : <span className="text-xs text-slate-400">Henüz tatil eklenmedi.</span>}
    </div>
    <form onSubmit={(event: FormEvent) => { event.preventDefault(); if (date) addDate.mutate(); }} className="mt-3 flex flex-wrap items-end gap-2">
      <label className="text-xs font-semibold text-slate-600">Tarih
        <input type="date" value={date} onChange={event => setDate(event.target.value)} className={`${inputClass} mt-1 h-9`} />
      </label>
      <label className="text-xs font-semibold text-slate-600">Ad (opsiyonel)
        <input value={name} onChange={event => setName(event.target.value)} maxLength={100} className={`${inputClass} mt-1 h-9`} />
      </label>
      <button disabled={addDate.isPending || !date} className="flex h-9 items-center gap-1 rounded-lg bg-slate-800 px-3 text-xs font-semibold text-white disabled:opacity-50">
        <Plus size={14} />Ekle
      </button>
    </form>
    {addDate.isError && <p className="mt-2 text-xs text-red-600">{getErrorMessage(addDate.error, "Tarih eklenemedi.")}</p>}
  </div>;
}

function BusinessCalendarsPanel({ calendars, holidayCalendars, isLoading }: {
  calendars: BusinessCalendar[]; holidayCalendars: HolidayCalendar[]; isLoading: boolean;
}) {
  const queryClient = useQueryClient();
  const [form, setForm] = useState({ name: "", timezone: "Europe/Istanbul", holidayCalendarId: "" });
  const create = useMutation({
    mutationFn: () => createBusinessCalendar({
      name: form.name.trim(), timezone: form.timezone.trim(),
      holidayCalendarId: form.holidayCalendarId ? Number(form.holidayCalendarId) : null,
    }),
    onSuccess: async () => {
      setForm({ name: "", timezone: "Europe/Istanbul", holidayCalendarId: "" });
      await queryClient.invalidateQueries({ queryKey: ["business-calendars-admin"] });
      await queryClient.invalidateQueries({ queryKey: ["business-calendars"] });
    },
  });

  return <div>
    <h3 className="font-semibold text-slate-800">Mesai takvimleri</h3>
    <form onSubmit={(event: FormEvent) => { event.preventDefault(); if (form.name.trim() && form.timezone.trim()) create.mutate(); }} className="mt-3 space-y-2 rounded-xl border border-dashed border-slate-300 p-3">
      <div className="flex gap-2">
        <input value={form.name} onChange={event => setForm({ ...form, name: event.target.value })} placeholder="Yeni mesai takvimi adı" maxLength={100} className={`${inputClass} flex-1`} />
        <input value={form.timezone} onChange={event => setForm({ ...form, timezone: event.target.value })} placeholder="Saat dilimi" className={`${inputClass} w-40`} />
      </div>
      <div className="flex gap-2">
        <select value={form.holidayCalendarId} onChange={event => setForm({ ...form, holidayCalendarId: event.target.value })} className={`${inputClass} flex-1`}>
          <option value="">Tatil takvimi yok</option>
          {holidayCalendars.map(item => <option key={item.id} value={item.id}>{item.name}</option>)}
        </select>
        <button disabled={create.isPending || !form.name.trim() || !form.timezone.trim()} className="h-11 shrink-0 rounded-lg bg-blue-600 px-4 text-sm font-semibold text-white disabled:opacity-50">Ekle</button>
      </div>
    </form>
    {create.isError && <p className="mt-2 text-sm text-red-600">{getErrorMessage(create.error, "Takvim oluşturulamadı.")}</p>}
    {isLoading ? <p className="mt-4 text-sm text-slate-400">Yükleniyor...</p> :
      <div className="mt-4 space-y-4">
        {calendars.length ? calendars.map(calendar => <BusinessCalendarCard key={calendar.id} calendar={calendar} holidayCalendars={holidayCalendars} />)
          : <p className="text-sm text-slate-400">Henüz mesai takvimi yok.</p>}
      </div>}
  </div>;
}

function buildDayState(calendar: BusinessCalendar) {
  const state: Record<number, { active: boolean; start: string; end: string }> = {};
  for (const day of dayOrder) {
    const existing = calendar.hours.find(item => item.dayOfWeek === day);
    state[day] = existing
      ? { active: true, start: existing.startTime.slice(0, 5), end: existing.endTime.slice(0, 5) }
      : { active: false, start: "09:00", end: "18:00" };
  }
  return state;
}

function BusinessCalendarCard({ calendar, holidayCalendars }: { calendar: BusinessCalendar; holidayCalendars: HolidayCalendar[] }) {
  const queryClient = useQueryClient();
  const [name, setName] = useState(calendar.name);
  const [timezone, setTimezone] = useState(calendar.timezone);
  const [holidayCalendarId, setHolidayCalendarId] = useState(calendar.holidayCalendarId ? String(calendar.holidayCalendarId) : "");
  const [days, setDays] = useState(() => buildDayState(calendar));

  const invalidateAll = async () => {
    await queryClient.invalidateQueries({ queryKey: ["business-calendars-admin"] });
    await queryClient.invalidateQueries({ queryKey: ["business-calendars"] });
  };
  const updateInfo = useMutation({
    mutationFn: () => updateBusinessCalendar(calendar.id, {
      name: name.trim(), timezone: timezone.trim(), holidayCalendarId: holidayCalendarId ? Number(holidayCalendarId) : null,
    }),
    onSuccess: invalidateAll,
  });
  const updateHours = useMutation({
    mutationFn: () => updateBusinessCalendarHours(calendar.id, {
      hours: dayOrder.filter(day => days[day].active).map(day => ({ dayOfWeek: day, startTime: days[day].start, endTime: days[day].end })),
    }),
    onSuccess: invalidateAll,
  });

  return <div className="rounded-xl border border-slate-200 p-4">
    <div className="flex flex-wrap items-end gap-2">
      <label className="text-xs font-semibold text-slate-600">Ad
        <input value={name} onChange={event => setName(event.target.value)} maxLength={100} className={`${inputClass} mt-1 h-9`} />
      </label>
      <label className="text-xs font-semibold text-slate-600">Saat dilimi
        <input value={timezone} onChange={event => setTimezone(event.target.value)} className={`${inputClass} mt-1 h-9 w-36`} />
      </label>
      <label className="text-xs font-semibold text-slate-600">Tatil takvimi
        <select value={holidayCalendarId} onChange={event => setHolidayCalendarId(event.target.value)} className={`${inputClass} mt-1 h-9`}>
          <option value="">Yok</option>
          {holidayCalendars.map(item => <option key={item.id} value={item.id}>{item.name}</option>)}
        </select>
      </label>
      <button
        onClick={() => updateInfo.mutate()}
        disabled={updateInfo.isPending || !name.trim() || !timezone.trim()}
        className="h-9 rounded-lg bg-slate-800 px-3 text-xs font-semibold text-white disabled:opacity-50"
      >{updateInfo.isPending ? "Kaydediliyor..." : "Bilgileri kaydet"}</button>
    </div>
    {updateInfo.isError && <p className="mt-2 text-xs text-red-600">{getErrorMessage(updateInfo.error, "Takvim güncellenemedi.")}</p>}

    <p className="mt-4 text-xs font-semibold text-slate-600">Çalışma saatleri</p>
    <div className="mt-2 space-y-1.5">
      {dayOrder.map(day => <div key={day} className="flex items-center gap-2">
        <label className="flex w-16 items-center gap-1.5 text-xs font-medium text-slate-600">
          <input type="checkbox" checked={days[day].active} onChange={event => setDays({ ...days, [day]: { ...days[day], active: event.target.checked } })} />
          {dayLabels[day]}
        </label>
        <input
          type="time" disabled={!days[day].active} value={days[day].start}
          onChange={event => setDays({ ...days, [day]: { ...days[day], start: event.target.value } })}
          className={`${inputClass} h-8 w-28 disabled:bg-slate-50 disabled:text-slate-300`}
        />
        <span className="text-xs text-slate-400">–</span>
        <input
          type="time" disabled={!days[day].active} value={days[day].end}
          onChange={event => setDays({ ...days, [day]: { ...days[day], end: event.target.value } })}
          className={`${inputClass} h-8 w-28 disabled:bg-slate-50 disabled:text-slate-300`}
        />
      </div>)}
    </div>
    <button
      onClick={() => updateHours.mutate()}
      disabled={updateHours.isPending}
      className="mt-3 h-9 rounded-lg bg-blue-600 px-4 text-xs font-semibold text-white disabled:opacity-50"
    >{updateHours.isPending ? "Kaydediliyor..." : "Saatleri kaydet"}</button>
    {updateHours.isError && <p className="mt-2 text-xs text-red-600">{getErrorMessage(updateHours.error, "Saatler güncellenemedi.")}</p>}
  </div>;
}
