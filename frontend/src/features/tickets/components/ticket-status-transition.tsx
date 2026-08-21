"use client";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import {
  ArrowRight,
  CheckCircle2,
  Clock3,
  Lock,
  PlayCircle,
} from "lucide-react";
import { changeTicketStatus, getSubtasks, getTicket } from "../ticket-api";
import type { TicketStatus } from "../types";
import { hasPermission, useCurrentUser } from "@/features/users/current-user";
import { StatusBadge } from "./ticket-ui";
import { getErrorMessage } from "@/lib/api-client";
const next: Partial<Record<TicketStatus, TicketStatus>> = {
  OPEN: "IN_PROGRESS",
  IN_PROGRESS: "RESOLVED",
  RESOLVED: "CLOSED",
};
const labels: Record<TicketStatus, string> = {
  OPEN: "Açık",
  IN_PROGRESS: "İşleme Al",
  RESOLVED: "Çözüldü Olarak İşaretle",
  CLOSED: "Kapalı",
};
const steps: [TicketStatus, string, typeof Clock3][] = [
  ["OPEN", "Açık", Clock3],
  ["IN_PROGRESS", "İşlemde", PlayCircle],
  ["RESOLVED", "Çözüldü", CheckCircle2],
  ["CLOSED", "Kapalı", Lock],
];
export function TicketStatusTransition({ id }: { id: string }) {
  const qc = useQueryClient();
  const { data: user } = useCurrentUser();
  const { data: ticket } = useQuery({
    queryKey: ["ticket", id],
    queryFn: () => getTicket(id),
  });
  const { data: subtasks = [] } = useQuery({
    queryKey: ["subtasks", id],
    queryFn: () => getSubtasks(id),
  });
  const mutation = useMutation({
    mutationFn: (status: TicketStatus) => changeTicketStatus(id, status),
    onSuccess: (data) => {
      qc.setQueryData(["ticket", id], data);
      qc.invalidateQueries({ queryKey: ["tickets"] });
      qc.invalidateQueries({ queryKey: ["ticket-statistics"] });
    },
  });
  if (!ticket || !user) return null;
  const target = next[ticket.status];
  const privileged = hasPermission(user, "TICKET_STATUS_CHANGE_ANY");
  const creator = user.id === ticket.createdBy.id;
  const assignee = ticket.assignees.some(a => a.id === user.id);
  const hasAssignee = ticket.assignees.length > 0;
  const blockingSubtasks = subtasks.filter(item => item.status === "TODO" || item.status === "IN_PROGRESS");
  const blockedBySubtasks = (target === "RESOLVED" || target === "CLOSED") && blockingSubtasks.length > 0;
  const allowed =
    ticket.status === "RESOLVED"
      ? privileged || creator
      : ticket.status === "OPEN" || ticket.status === "IN_PROGRESS"
        ? hasAssignee && (privileged || assignee)
        : false;
  return (
    <section className="mb-5 rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
      <div className="flex flex-col justify-between gap-4 lg:flex-row lg:items-center">
        <div>
          <h2 className="font-bold text-slate-900">Talep Durumu</h2>
          <p className="mt-1 text-sm text-slate-500">
            Talebin iş akışındaki mevcut aşaması ve izin verilen sonraki adım.
          </p>
        </div>
        <div className="flex items-center gap-3">
          <StatusBadge status={ticket.status} />
          {target && (
            <>
              <ArrowRight size={17} className="text-slate-400" />
              <span className="text-sm font-semibold">{labels[target]}</span>
            </>
          )}
        </div>
      </div>
      <div className="mt-5 grid grid-cols-4 gap-2">
        {steps.map(([status, label, Icon], index) => {
          const current = steps.findIndex((x) => x[0] === ticket.status);
          const done = index <= current;
          return (
            <div
              key={status}
              className={`rounded-lg border p-3 text-center ${done ? "border-blue-200 bg-blue-50 text-blue-700" : "border-slate-200 text-slate-400"}`}
            >
              <Icon className="mx-auto" size={19} />
              <p className="mt-2 text-xs font-semibold">{label}</p>
            </div>
          );
        })}
      </div>
      {ticket.status === "CLOSED" ? (
        <p className="mt-4 rounded-lg bg-slate-100 p-3 text-sm text-slate-600">
          Bu talep kapatılmıştır; başka durum geçişi yapılamaz.
        </p>
      ) : !hasAssignee ? (
        <p className="mt-4 rounded-lg border border-amber-200 bg-amber-50 p-3 text-sm text-amber-700">
          Ticket işleme alınmadan önce bir kullanıcıya atanmalıdır.
        </p>
      ) : blockedBySubtasks ? (
        <div className="mt-4 rounded-lg border border-amber-200 bg-amber-50 p-4 text-sm text-amber-800">
          <p className="font-semibold">Ticket ilerletilemez.</p>
          <p className="mt-1">Önce {blockingSubtasks.length} aktif alt görevi tamamlayın veya iptal edin.</p>
        </div>
      ) : allowed && target ? (
        <div className="mt-5 flex flex-col justify-between gap-3 rounded-lg border border-blue-200 bg-blue-50 p-4 sm:flex-row sm:items-center">
          <p className="text-sm text-blue-800">
            <b>Sonraki adım:</b> {labels[target]}
          </p>
          <button
            disabled={mutation.isPending}
            onClick={() => mutation.mutate(target)}
            className="rounded-lg bg-blue-600 px-5 py-2.5 text-sm font-semibold text-white disabled:opacity-50"
          >
            {mutation.isPending ? "Güncelleniyor..." : labels[target]}
          </button>
        </div>
      ) : (
        <p className="mt-4 rounded-lg border border-amber-200 bg-amber-50 p-3 text-sm text-amber-700">
          Bu durum geçişini yapma yetkiniz yok.{" "}
          {ticket.status === "RESOLVED"
            ? "Yalnızca talebi açan kullanıcı, MANAGER veya ADMIN kapatabilir."
            : "Yalnızca atanan kullanıcı, MANAGER veya ADMIN ilerletebilir."}
        </p>
      )}
      {mutation.isError && (
        <p className="mt-3 rounded-lg bg-red-50 p-3 text-sm text-red-700">
          {getErrorMessage(mutation.error, "Durum değiştirilemedi. Yetkiyi, mevcut durumu ve atanan kullanıcıyı kontrol edin.")}
        </p>
      )}
    </section>
  );
}
