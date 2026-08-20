"use client";

import { useQuery } from "@tanstack/react-query";
import { AlertTriangle, CheckCircle2, ChevronLeft, ChevronRight, Clock3, Search, Timer } from "lucide-react";
import Link from "next/link";
import { useState } from "react";
import { useCurrentUser } from "@/features/users/current-user";
import { getTicketCategories, getUsers } from "@/features/tickets/ticket-api";
import { EmptyState, inputClass, PriorityBadge, StatusBadge } from "@/features/tickets/components/ticket-ui";
import type { TicketPriority, TicketStatus } from "@/features/tickets/types";
import { getSlaOperations, type SlaOperationalState, type SlaPhase } from "./sla-api";

const tabs: Array<{ value: SlaOperationalState | ""; label: string }> = [
  { value: "BREACHED", label: "İhlal Edilenler" },
  { value: "WARNING", label: "Yaklaşanlar" },
  { value: "ON_TRACK", label: "Zamanında" },
  { value: "MET", label: "Karşılananlar" },
  { value: "", label: "Tümü" },
];

export function SlaOperationsContent() {
  const { data: currentUser, isLoading: userLoading } = useCurrentUser();
  const [search, setSearch] = useState("");
  const [state, setState] = useState<SlaOperationalState | "">("BREACHED");
  const [phase, setPhase] = useState<SlaPhase | "">("");
  const [priority, setPriority] = useState<TicketPriority | "">("");
  const [ticketStatus, setTicketStatus] = useState<TicketStatus | "">("");
  const [assigneeId, setAssigneeId] = useState("");
  const [categoryId, setCategoryId] = useState("");
  const [page, setPage] = useState(0);
  const [size, setSize] = useState(20);
  const allowed = currentUser?.role === "ADMIN" || currentUser?.role === "MANAGER";
  const users = useQuery({ queryKey: ["users"], queryFn: getUsers, enabled: allowed });
  const categories = useQuery({ queryKey: ["ticket-categories"], queryFn: getTicketCategories, enabled: allowed });
  const query = useQuery({
    queryKey: ["sla-operations", search, state, phase, priority, ticketStatus, assigneeId, categoryId, page, size],
    queryFn: () => getSlaOperations({
      search: search || undefined, state: state || undefined, phase: phase || undefined,
      priority: priority || undefined, ticketStatus: ticketStatus || undefined,
      assigneeId: assigneeId && assigneeId !== "UNASSIGNED" ? assigneeId : undefined,
      unassigned: assigneeId === "UNASSIGNED" || undefined,
      categoryId: categoryId ? Number(categoryId) : undefined, page, size,
    }),
    enabled: allowed,
    placeholderData: previous => previous,
    refetchInterval: 60_000,
  });

  if (userLoading) return <EmptyState>Yetki kontrol ediliyor...</EmptyState>;
  if (!allowed) return <EmptyState>Bu sayfayı yalnızca Manager ve Admin kullanıcıları görüntüleyebilir.</EmptyState>;
  const resetPage = () => setPage(0);

  return <>
    <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
      <SummaryCard label="İhlal Edilen" value={query.data?.summary.breached} tone="red" icon={AlertTriangle} onClick={() => { setState("BREACHED"); resetPage(); }} />
      <SummaryCard label="Yaklaşan" value={query.data?.summary.warning} tone="amber" icon={Timer} onClick={() => { setState("WARNING"); resetPage(); }} />
      <SummaryCard label="Zamanında" value={query.data?.summary.onTrack} tone="blue" icon={Clock3} onClick={() => { setState("ON_TRACK"); resetPage(); }} />
      <SummaryCard label="Karşılanan" value={query.data?.summary.met} tone="green" icon={CheckCircle2} onClick={() => { setState("MET"); resetPage(); }} />
    </div>

    <section className="mt-5 rounded-xl border border-slate-200 bg-white shadow-sm">
      <div className="flex overflow-x-auto border-b border-slate-200 px-4">
        {tabs.map(tab => <button key={tab.label} onClick={() => { setState(tab.value); resetPage(); }} className={`whitespace-nowrap border-b-2 px-4 py-4 text-sm font-semibold ${state === tab.value ? "border-blue-600 text-blue-600" : "border-transparent text-slate-500"}`}>{tab.label}</button>)}
      </div>

      <div className="grid gap-3 p-5 md:grid-cols-2 xl:grid-cols-6">
        <div className="relative xl:col-span-2"><Search className="absolute left-3 top-3 text-slate-400" size={18}/><input value={search} onChange={event => { setSearch(event.target.value); resetPage(); }} placeholder="Talep no veya başlık ara" className={`${inputClass} pl-10`}/></div>
        <Filter value={phase} onChange={value => { setPhase(value as SlaPhase | ""); resetPage(); }} label="Tüm SLA türleri" options={[["RESPONSE","İlk yanıt"],["RESOLUTION","Çözüm"]]}/>
        <Filter value={priority} onChange={value => { setPriority(value as TicketPriority | ""); resetPage(); }} label="Tüm öncelikler" options={[["LOW","Düşük"],["MEDIUM","Orta"],["HIGH","Yüksek"],["CRITICAL","Kritik"]]}/>
        <Filter value={ticketStatus} onChange={value => { setTicketStatus(value as TicketStatus | ""); resetPage(); }} label="Tüm durumlar" options={[["OPEN","Açık"],["IN_PROGRESS","İşlemde"],["RESOLVED","Çözüldü"],["CLOSED","Kapalı"]]}/>
        <Filter value={assigneeId} onChange={value => { setAssigneeId(value); resetPage(); }} label="Tüm atananlar" options={[["UNASSIGNED","Atanmamış"], ...(users.data?.content.map(user => [user.id, `${user.name} ${user.surname}`]) ?? [])]}/>
        <Filter value={categoryId} onChange={value => { setCategoryId(value); resetPage(); }} label="Tüm kategoriler" options={categories.data?.map(category => [String(category.id), category.name]) ?? []}/>
      </div>

      <div className="overflow-x-auto px-5 pb-5">
        {query.isLoading ? <EmptyState>SLA kayıtları yükleniyor...</EmptyState> : query.isError ? <EmptyState>SLA kayıtları alınamadı.</EmptyState> : !query.data?.content.length ? <EmptyState>Seçili filtrelere uygun SLA kaydı bulunamadı.</EmptyState> :
          <table className="w-full min-w-[1050px] text-left text-sm">
            <thead className="border-b border-slate-200 text-xs uppercase text-slate-500"><tr><th className="px-3 py-3">Talep</th><th>Durum</th><th>Öncelik</th><th>Atanan</th><th>SLA türü</th><th>Hedef</th><th>SLA durumu</th></tr></thead>
            <tbody>{query.data.content.map(item => <tr key={`${item.ticketId}-${item.slaPhase}`} className="border-b border-slate-100 hover:bg-slate-50">
              <td className="px-3 py-4"><Link href={`/tickets/${item.ticketId}`} className="font-semibold text-slate-900 hover:text-blue-600">TAL-{item.ticketId} · {item.title}</Link><p className="mt-1 text-xs text-slate-400">{item.categoryName}</p></td>
              <td><StatusBadge status={item.ticketStatus}/></td><td><PriorityBadge priority={item.priority}/></td>
              <td>{item.assignees.length ? item.assignees.map(a => `${a.name} ${a.surname}`).join(", ") : "Atanmadı"}</td>
              <td>{item.slaPhase === "RESPONSE" ? "İlk yanıt" : "Çözüm"}</td>
              <td><p>{formatDate(item.dueAt)}</p>{item.completedAt && <p className="mt-1 text-xs text-slate-400">Tamamlanma: {formatDate(item.completedAt)}</p>}</td>
              <td><SlaStateBadge state={item.operationalState} seconds={item.remainingSeconds}/></td>
            </tr>)}</tbody>
          </table>}
        {query.data && query.data.totalElements > 0 && <div className="mt-5 flex flex-col gap-3 border-t border-slate-100 pt-5 sm:flex-row sm:items-center sm:justify-between"><div className="flex items-center gap-3 text-sm text-slate-500"><span>Toplam <b>{query.data.totalElements}</b> kayıt</span><select value={size} onChange={event => { setSize(Number(event.target.value)); resetPage(); }} className="rounded-lg border border-slate-200 px-2 py-1.5"><option value={10}>10</option><option value={20}>20</option><option value={50}>50</option></select></div><div className="flex items-center gap-2"><button aria-label="Önceki sayfa" disabled={query.data.first || query.isFetching} onClick={() => setPage(value => Math.max(0,value-1))} className="grid size-9 place-items-center rounded-lg border border-slate-200 disabled:opacity-40"><ChevronLeft size={17}/></button><span className="text-sm text-slate-500">{page + 1} / {Math.max(1,query.data.totalPages)}</span><button aria-label="Sonraki sayfa" disabled={query.data.last || query.isFetching} onClick={() => setPage(value => value+1)} className="grid size-9 place-items-center rounded-lg border border-slate-200 disabled:opacity-40"><ChevronRight size={17}/></button></div></div>}
      </div>
    </section>
  </>;
}

function Filter({ value, onChange, label, options }: { value: string; onChange: (value: string) => void; label: string; options: string[][] }) {
  return <select value={value} onChange={event => onChange(event.target.value)} className={inputClass}><option value="">{label}</option>{options.map(([value,label]) => <option key={value} value={value}>{label}</option>)}</select>;
}

function SummaryCard({ label, value, tone, icon: Icon, onClick }: { label: string; value?: number; tone: "red"|"amber"|"blue"|"green"; icon: typeof AlertTriangle; onClick: () => void }) {
  const colors={red:"bg-red-500",amber:"bg-amber-500",blue:"bg-blue-500",green:"bg-emerald-500"};
  return <button onClick={onClick} className="flex items-center gap-4 rounded-xl border border-slate-200 bg-white p-5 text-left shadow-sm hover:border-blue-300"><span className={`grid size-12 place-items-center rounded-xl text-white ${colors[tone]}`}><Icon size={23}/></span><span><span className="block text-sm text-slate-500">{label}</span><b className="text-2xl text-slate-900">{value ?? "—"}</b></span></button>;
}

function SlaStateBadge({ state, seconds }: { state: SlaOperationalState; seconds: number }) {
  const config={BREACHED:["İhlal", "bg-red-50 text-red-700"],WARNING:["Yaklaşıyor", "bg-amber-50 text-amber-700"],ON_TRACK:["Zamanında", "bg-blue-50 text-blue-700"],MET:["Karşılandı", "bg-emerald-50 text-emerald-700"]}[state];
  const time=state === "MET" ? "" : seconds < 0 ? `${duration(-seconds)} gecikti` : `${duration(seconds)} kaldı`;
  return <div><span className={`inline-block rounded-full px-3 py-1 text-xs font-bold ${config[1]}`}>{config[0]}</span>{time && <p className="mt-1 text-xs text-slate-500">{time}</p>}</div>;
}
function duration(seconds:number){const minutes=Math.ceil(seconds/60);if(minutes<60)return `${minutes} dk`;const hours=Math.floor(minutes/60);const rest=minutes%60;return rest?`${hours} sa ${rest} dk`:`${hours} sa`;}
function formatDate(value:string){return new Intl.DateTimeFormat("tr-TR",{dateStyle:"short",timeStyle:"short"}).format(new Date(value));}
