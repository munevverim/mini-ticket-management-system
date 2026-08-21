"use client";

import Link from "next/link";
import { useMemo, useState } from "react";
import { useQuery } from "@tanstack/react-query";
import { AlertTriangle, CheckCircle2, Clock3, Download, Filter, ShieldCheck, Ticket as TicketIcon, UserX } from "lucide-react";
import { Bar, BarChart, CartesianGrid, Cell, Legend, Line, LineChart, Pie, PieChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from "recharts";
import { getUsers } from "@/features/tickets/ticket-api";
import { PageHeading, PriorityBadge, StatusBadge } from "@/features/tickets/components/ticket-ui";
import type { TicketPriority, TicketStatus } from "@/features/tickets/types";
import { getPerformanceReport, getTicketReport, getWorkloadReport } from "./report-api";
import { exportFullReport } from "./export-ticket-report";

const statusLabels: Record<string, string> = { OPEN: "Açık", IN_PROGRESS: "İşlemde", RESOLVED: "Çözüldü", CLOSED: "Kapalı" };
const priorityLabels: Record<string, string> = { LOW: "Düşük", MEDIUM: "Orta", HIGH: "Yüksek", CRITICAL: "Kritik" };
const agingLabels: Record<string, string> = { "0_1_DAYS": "0–1 gün", "2_3_DAYS": "2–3 gün", "4_7_DAYS": "4–7 gün", OVER_7_DAYS: "7+ gün" };
const chartColors = ["#2563eb", "#f59e0b", "#10b981", "#64748b"];

function dateInput(date: Date) { return date.toISOString().slice(0, 10); }
function range(days: number) { const to = new Date(); const from = new Date(); from.setDate(to.getDate() - days + 1); return { from: dateInput(from), to: dateInput(to) }; }
function hours(value: number | null) { if (value == null) return "—"; return value < 24 ? `${value.toFixed(1)} sa` : `${(value / 24).toFixed(1)} gün`; }

export function ReportContent() {
  const initial = useMemo(() => range(30), []);
  const [from, setFrom] = useState(initial.from);
  const [to, setTo] = useState(initial.to);
  const [assigneeId, setAssigneeId] = useState("");
  const [tab, setTab] = useState<"tickets" | "workload" | "performance">("tickets");
  const [isExporting, setIsExporting] = useState(false);
  const enabled = !!from && !!to && from <= to;
  const report = useQuery({ queryKey: ["ticket-report", from, to, assigneeId], queryFn: () => getTicketReport({ from, to, assigneeId: assigneeId || undefined }), enabled });
  const workloadReport = useQuery({ queryKey: ["workload-report", from, to], queryFn: () => getWorkloadReport({ from, to }), enabled });
  const performanceReport = useQuery({ queryKey: ["performance-report", from, to], queryFn: () => getPerformanceReport({ from, to }), enabled });
  const users = useQuery({ queryKey: ["users"], queryFn: getUsers });
  const data = report.data;
  const statusData = data?.byStatus.map(item => ({ ...item, name: statusLabels[item.key] })) ?? [];
  const priorityData = data?.byPriority.map(item => ({ ...item, name: priorityLabels[item.key] })) ?? [];
  const agingData = Object.keys(agingLabels).map(key => ({ name: agingLabels[key], count: data?.aging.find(item => item.key === key)?.count ?? 0 }));

  const exportExcel = async () => {
    if (!data || !workloadReport.data || !performanceReport.data) return;
    setIsExporting(true);
    try { await exportFullReport(data, workloadReport.data, performanceReport.data, users.data?.content.find(user => user.id === assigneeId)?.name); }
    finally { setIsExporting(false); }
  };

  return <div className="mx-auto max-w-[1500px]">
    <div className="flex flex-col justify-between gap-4 lg:flex-row lg:items-end">
      <PageHeading title="Raporlar" description="Operasyon performansını, ticket iş yükünü ve kişi bazlı performansı analiz edin" />
      <button onClick={exportExcel} disabled={!data || !workloadReport.data || !performanceReport.data || isExporting} className="flex h-11 items-center justify-center gap-2 rounded-lg bg-emerald-600 px-4 text-sm font-semibold text-white shadow-sm hover:bg-emerald-700 disabled:opacity-50"><Download size={17} />{isExporting ? "Excel hazırlanıyor..." : "Excel İndir"}</button>
    </div>

    <section className="mt-5 rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
      <div className="flex items-center gap-2 font-semibold"><Filter size={18} className="text-blue-600" />Rapor filtreleri</div>
      <div className="mt-4 grid gap-4 sm:grid-cols-2 xl:grid-cols-[1fr_1fr_1.5fr_auto] xl:items-end">
        <label className="text-sm font-medium text-slate-600">Başlangıç<input type="date" value={from} max={to} onChange={event => setFrom(event.target.value)} className="mt-2 h-11 w-full rounded-lg border border-slate-200 px-3" /></label>
        <label className="text-sm font-medium text-slate-600">Bitiş<input type="date" value={to} min={from} onChange={event => setTo(event.target.value)} className="mt-2 h-11 w-full rounded-lg border border-slate-200 px-3" /></label>
        <label className="text-sm font-medium text-slate-600">Atanan kullanıcı<select value={assigneeId} disabled={tab !== "tickets"} onChange={event => setAssigneeId(event.target.value)} className="mt-2 h-11 w-full rounded-lg border border-slate-200 bg-white px-3 disabled:bg-slate-50 disabled:text-slate-400"><option value="">Tüm kullanıcılar</option>{users.data?.content.map(user => <option key={user.id} value={user.id}>{user.name} {user.surname}</option>)}</select></label>
        <div className="flex gap-2">{[7, 30, 90].map(days => <button key={days} onClick={() => { const value = range(days); setFrom(value.from); setTo(value.to); }} className="h-11 rounded-lg border border-slate-200 px-3 text-sm font-semibold hover:border-blue-400 hover:text-blue-600">{days} gün</button>)}</div>
      </div>
    </section>

    <div className="mt-5 flex border-b border-slate-200">
      <ReportTab active={tab === "tickets"} onClick={() => setTab("tickets")}>Ticket SLA Raporu</ReportTab>
      <ReportTab active={tab === "workload"} onClick={() => setTab("workload")}>Kişi İş Yükü</ReportTab>
      <ReportTab active={tab === "performance"} onClick={() => setTab("performance")}>Kişi Performansı</ReportTab>
    </div>

    {tab === "tickets" && (
      report.isLoading ? <div className="mt-5 rounded-xl border border-slate-200 bg-white py-24 text-center text-slate-400">Rapor hazırlanıyor...</div> : report.isError ? <div className="mt-5 rounded-xl border border-red-200 bg-red-50 py-16 text-center text-red-700">Rapor alınamadı. Tarih aralığını ve yetkinizi kontrol edin.</div> : data && <>
        <section className="mt-5 grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
          <Kpi title="Toplam ticket" value={data.summary.total} detail={`${data.from} – ${data.to}`} icon={TicketIcon} tone="blue" />
          <Kpi title="Kapanma oranı" value={`%${data.summary.closureRate}`} detail={`${data.summary.closed} ticket kapatıldı`} icon={CheckCircle2} tone="green" />
          <Kpi title="Ortalama çözüm" value={hours(data.summary.averageResolutionHours)} detail="Kapanmış ticket'lar" icon={Clock3} tone="violet" />
          <Kpi title="Atanmamış" value={data.summary.unassigned} detail={`${data.summary.highPriority} yüksek/kritik ticket`} icon={UserX} tone="amber" />
        </section>

        <section className="mt-5 grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
          <Kpi title="İlk yanıt SLA" value={`%${data.summary.responseSlaRate}`} detail={`${data.summary.responseSlaMet}/${data.summary.responseSlaMeasured} ölçülen ticket hedefte`} icon={ShieldCheck} tone="green" />
          <Kpi title="Çözüm SLA" value={`%${data.summary.resolutionSlaRate}`} detail={`${data.summary.resolutionSlaMet}/${data.summary.resolutionSlaMeasured} ölçülen ticket hedefte`} icon={ShieldCheck} tone="blue" />
          <Kpi title="Ortalama ilk yanıt" value={hours(data.summary.averageFirstResponseHours)} detail="İşleme alınan ticket'lar" icon={Clock3} tone="violet" />
          <Kpi title="Aktif SLA ihlali" value={data.summary.activeSlaBreached} detail="Yanıt veya çözüm hedefi aşılmış açık ticket" icon={AlertTriangle} tone="amber" />
        </section>

        <section className="mt-5 grid gap-5 xl:grid-cols-2">
          <ChartCard title="Açılan ve kapanan ticket trendi" subtitle="Seçili dönem içerisindeki günlük hareket">
            <ResponsiveContainer width="100%" height={300}><LineChart data={data.dailyTrend}><CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" /><XAxis dataKey="date" tick={{ fontSize: 11 }} /><YAxis allowDecimals={false} /><Tooltip /><Legend /><Line type="monotone" dataKey="created" name="Açılan" stroke="#2563eb" strokeWidth={3} dot={false} /><Line type="monotone" dataKey="closed" name="Kapanan" stroke="#10b981" strokeWidth={3} dot={false} /></LineChart></ResponsiveContainer>
          </ChartCard>
          <ChartCard title="Durum dağılımı" subtitle="Ticket'ların mevcut iş akışı durumu">
            <ResponsiveContainer width="100%" height={300}><PieChart><Pie data={statusData} dataKey="count" nameKey="name" innerRadius={65} outerRadius={100} paddingAngle={3}>{statusData.map((item, index) => <Cell key={item.key} fill={chartColors[index]} />)}</Pie><Tooltip /><Legend /></PieChart></ResponsiveContainer>
          </ChartCard>
          <ChartCard title="Öncelik dağılımı" subtitle="Düşükten kritiğe ticket yoğunluğu">
            <ResponsiveContainer width="100%" height={280}><BarChart data={priorityData} layout="vertical"><CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" /><XAxis type="number" allowDecimals={false} /><YAxis type="category" dataKey="name" width={70} /><Tooltip /><Bar dataKey="count" name="Ticket" fill="#2563eb" radius={[0, 6, 6, 0]} /></BarChart></ResponsiveContainer>
          </ChartCard>
          <ChartCard title="Açık ticket yaşlandırması" subtitle="Çözülmeyi bekleyen ticket'ların yaşı">
            <ResponsiveContainer width="100%" height={280}><BarChart data={agingData}><CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" /><XAxis dataKey="name" /><YAxis allowDecimals={false} /><Tooltip /><Bar dataKey="count" name="Ticket" fill="#f59e0b" radius={[6, 6, 0, 0]} /></BarChart></ResponsiveContainer>
          </ChartCard>
        </section>

        <section className="mt-5">
          <TableCard title="En eski açık ticket'lar" subtitle="Öncelikli aksiyon gerektiren kayıtlar">
            <div className="divide-y divide-slate-100">{data.oldestOpenTickets.length ? data.oldestOpenTickets.map(ticket => <Link href={`/tickets/${ticket.id}`} key={ticket.id} className="flex items-center gap-3 py-3 hover:bg-slate-50"><AlertTriangle size={18} className={ticket.ageDays > 7 ? "text-red-500" : "text-amber-500"} /><div className="min-w-0 flex-1"><p className="truncate text-sm font-semibold">TAL-{ticket.id} · {ticket.title}</p><p className="text-xs text-slate-500">{ticket.assigneeName ?? "Atanmamış"} · {ticket.ageDays} gündür açık</p></div><PriorityBadge priority={ticket.priority as TicketPriority} /><StatusBadge status={ticket.status as TicketStatus} /></Link>) : <p className="py-10 text-center text-sm text-slate-400">Açık ticket bulunmuyor.</p>}</div>
          </TableCard>
        </section>
      </>
    )}

    {tab === "workload" && (
      workloadReport.isLoading ? <div className="mt-5 rounded-xl border border-slate-200 bg-white py-24 text-center text-slate-400">Rapor hazırlanıyor...</div> : workloadReport.isError ? <div className="mt-5 rounded-xl border border-red-200 bg-red-50 py-16 text-center text-red-700">Rapor alınamadı.</div> : workloadReport.data && (
        <section className="mt-5">
          <TableCard title="Kişi iş yükü" subtitle="Şu an üzerlerinde açık olan ticket'lar ve seçili dönemdeki atama hareketi">
            <table className="w-full min-w-[820px] text-left text-sm">
              <thead className="border-b border-slate-200 text-xs uppercase text-slate-500">
                <tr>
                  <th className="py-3">Kullanıcı</th>
                  <th>Şu An Toplam</th><th>Açık</th><th>İşlemde</th><th>Çözüldü</th><th>Kapalı</th>
                  <th className="border-l border-slate-200 pl-3">Dönemde Atanan</th><th>Dönemde Kapanan</th><th>Ort. Elde Tutma</th>
                </tr>
              </thead>
              <tbody>{workloadReport.data.workload.length ? workloadReport.data.workload.map(item => <tr key={item.userId} className="border-b border-slate-100">
                <td className="py-3 font-semibold">{item.name}</td>
                <td>{item.currentTotal}</td><td>{item.currentOpen}</td><td>{item.currentInProgress}</td><td>{item.currentResolved}</td><td>{item.currentClosed}</td>
                <td className="border-l border-slate-100 pl-3">{item.assignedInRange}</td><td>{item.closedInRange}</td><td>{hours(item.avgAssignmentHours)}</td>
              </tr>) : <tr><td colSpan={9} className="py-10 text-center text-sm text-slate-400">Seçili dönemde veri bulunmuyor.</td></tr>}</tbody>
            </table>
          </TableCard>
        </section>
      )
    )}

    {tab === "performance" && (
      performanceReport.isLoading ? <div className="mt-5 rounded-xl border border-slate-200 bg-white py-24 text-center text-slate-400">Rapor hazırlanıyor...</div> : performanceReport.isError ? <div className="mt-5 rounded-xl border border-red-200 bg-red-50 py-16 text-center text-red-700">Rapor alınamadı.</div> : performanceReport.data && (
        <section className="mt-5">
          <TableCard title="Kişi performansı" subtitle="İlk yanıtı ve çözümü kimin verdiğine göre SLA performansı">
            <table className="w-full min-w-[760px] text-left text-sm">
              <thead className="border-b border-slate-200 text-xs uppercase text-slate-500">
                <tr>
                  <th className="py-3">Kullanıcı</th>
                  <th>Yanıt Verilen</th><th>Ort. Yanıt Süresi</th><th>Yanıt SLA</th>
                  <th className="border-l border-slate-200 pl-3">Çözülen</th><th>Ort. Çözüm Süresi</th><th>Çözüm SLA</th>
                </tr>
              </thead>
              <tbody>{performanceReport.data.performance.length ? performanceReport.data.performance.map(item => <tr key={item.userId} className="border-b border-slate-100">
                <td className="py-3 font-semibold">{item.name}</td>
                <td>{item.responsesGiven}</td><td>{hours(item.avgResponseHours)}</td><td>%{item.responseMetRate}</td>
                <td className="border-l border-slate-100 pl-3">{item.resolutionsGiven}</td><td>{hours(item.avgResolutionHours)}</td><td>%{item.resolutionMetRate}</td>
              </tr>) : <tr><td colSpan={7} className="py-10 text-center text-sm text-slate-400">Seçili dönemde veri bulunmuyor.</td></tr>}</tbody>
            </table>
          </TableCard>
        </section>
      )
    )}
  </div>;
}

function ReportTab({ active, onClick, children }: { active: boolean; onClick: () => void; children: React.ReactNode }) {
  return (
    <button
      onClick={onClick}
      className={`border-b-2 px-4 py-3 text-sm font-semibold ${active ? "border-blue-600 text-blue-600" : "border-transparent text-slate-500 hover:text-slate-700"}`}
    >
      {children}
    </button>
  );
}

function Kpi({ title, value, detail, icon: Icon, tone }: { title: string; value: string | number; detail: string; icon: typeof TicketIcon; tone: "blue" | "green" | "violet" | "amber" }) { const tones = { blue: "bg-blue-50 text-blue-600", green: "bg-emerald-50 text-emerald-600", violet: "bg-violet-50 text-violet-600", amber: "bg-amber-50 text-amber-600" }; return <article className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm"><div className="flex items-start justify-between"><div><p className="text-sm text-slate-500">{title}</p><p className="mt-2 text-3xl font-bold text-slate-900">{value}</p></div><span className={`rounded-xl p-3 ${tones[tone]}`}><Icon size={22} /></span></div><p className="mt-3 text-xs text-slate-400">{detail}</p></article>; }
function ChartCard({ title, subtitle, children }: { title: string; subtitle: string; children: React.ReactNode }) { return <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm"><h2 className="font-bold">{title}</h2><p className="mt-1 text-sm text-slate-500">{subtitle}</p><div className="mt-5">{children}</div></section>; }
function TableCard({ title, subtitle, children }: { title: string; subtitle: string; children: React.ReactNode }) { return <section className="overflow-hidden rounded-xl border border-slate-200 bg-white p-5 shadow-sm"><h2 className="font-bold">{title}</h2><p className="mt-1 text-sm text-slate-500">{subtitle}</p><div className="mt-4 overflow-x-auto">{children}</div></section>; }
