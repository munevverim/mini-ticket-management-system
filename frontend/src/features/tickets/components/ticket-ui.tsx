import type { ReactNode } from "react";
import type { TicketPriority, TicketStatus } from "../types";

const statusText: Record<TicketStatus, string> = { OPEN: "Açık", IN_PROGRESS: "İşlemde", RESOLVED: "Çözüldü", CLOSED: "Kapalı" };
const priorityText: Record<TicketPriority, string> = { LOW: "Düşük", MEDIUM: "Orta", HIGH: "Yüksek", CRITICAL: "Kritik" };
const statusClass: Record<TicketStatus, string> = { OPEN: "bg-emerald-50 text-emerald-700", IN_PROGRESS: "bg-amber-50 text-amber-700", RESOLVED: "bg-blue-50 text-blue-700", CLOSED: "bg-slate-100 text-slate-600" };
const priorityClass: Record<TicketPriority, string> = { LOW: "bg-emerald-50 text-emerald-700", MEDIUM: "bg-blue-50 text-blue-700", HIGH: "bg-orange-50 text-orange-700", CRITICAL: "bg-red-50 text-red-700" };

export function StatusBadge({ status }: { status: TicketStatus }) { return <span className={`rounded-md px-2 py-1 text-xs font-bold ${statusClass[status]}`}>{statusText[status]}</span>; }
export function PriorityBadge({ priority }: { priority: TicketPriority }) { return <span className={`rounded-md px-2 py-1 text-xs font-bold ${priorityClass[priority]}`}>{priorityText[priority]}</span>; }
export function PageHeading({ title, description, action }: { title: string; description?: string; action?: ReactNode }) { return <div className="flex flex-col justify-between gap-3 sm:flex-row sm:items-center"><div><h1 className="text-2xl font-bold text-slate-950">{title}</h1>{description && <p className="mt-1 text-sm text-slate-500">{description}</p>}</div>{action}</div>; }
export function Field({ label, required, children }: { label: string; required?: boolean; children: ReactNode }) { return <label className="block"><span className="mb-2 block text-sm font-semibold text-slate-700">{label}{required && <b className="ml-1 text-red-500">*</b>}</span>{children}</label>; }
export const inputClass = "h-11 w-full rounded-lg border border-slate-200 bg-white px-3 text-sm text-slate-800 outline-none placeholder:text-slate-400 focus:border-blue-500 focus:ring-2 focus:ring-blue-100";
export function EmptyState({ children }: { children: ReactNode }) { return <div className="grid min-h-48 place-items-center rounded-lg border border-dashed border-slate-200 bg-slate-50 text-center text-sm text-slate-500">{children}</div>; }

