"use client";

import { keepPreviousData, useQuery } from "@tanstack/react-query";
import Link from "next/link";
import { ChevronLeft, ChevronRight, CircleCheck, CircleX, Clock3, Plus, Ticket } from "lucide-react";
import { useState } from "react";
import { getStatistics, getTickets } from "@/features/tickets/ticket-api";
import { EmptyState, PriorityBadge, StatusBadge } from "@/features/tickets/components/ticket-ui";
import { StatCard } from "./stat-card";

const PAGE_SIZE = 10;

export function DashboardContent() {
  const [page, setPage] = useState(0);
  const stats = useQuery({
    queryKey: ["ticket-statistics"],
    queryFn: getStatistics,
  });
  const tickets = useQuery({
    queryKey: ["dashboard-tickets", page],
    queryFn: () => getTickets({ page, size: PAGE_SIZE }),
    placeholderData: keepPreviousData,
  });

  return (
    <div className="mx-auto max-w-[1500px]">
      <div className="flex flex-col justify-between gap-4 sm:flex-row sm:items-center">
        <div>
          <h1 className="text-2xl font-bold text-slate-900 md:text-3xl">Gösterge Paneli</h1>
          <p className="mt-1 text-slate-500">Taleplerinizin genel özeti</p>
        </div>
        <Link
          href="/tickets/new"
          className="flex h-11 items-center justify-center gap-2 rounded-lg bg-blue-600 px-6 text-sm font-semibold text-white"
        >
          <Plus size={19} /> Yeni Talep Oluştur
        </Link>
      </div>

      <section className="mt-6 grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        <StatCard title="Toplam Talep" value={String(stats.data?.total ?? "—")} icon={Ticket} tone="blue" />
        <StatCard title="Açık Talepler" value={String(stats.data?.byStatus.OPEN ?? "—")} icon={CircleCheck} tone="green" />
        <StatCard title="İşlemde" value={String(stats.data?.byStatus.IN_PROGRESS ?? "—")} icon={Clock3} tone="amber" />
        <StatCard title="Kapalı Talepler" value={String(stats.data?.byStatus.CLOSED ?? "—")} icon={CircleX} tone="red" />
      </section>

      <section className="mt-6 rounded-xl border border-slate-200 bg-white p-6 shadow-sm">
        <div className="flex flex-col justify-between gap-2 sm:flex-row sm:items-center">
          <div>
            <h2 className="text-lg font-semibold">Tüm Talepler</h2>
            <p className="mt-1 text-sm text-slate-500">
              {tickets.data ? `${tickets.data.totalElements} talep, en yeniden eskiye` : "Talepler yükleniyor"}
            </p>
          </div>
          <Link href="/tickets" className="text-sm font-semibold text-blue-600 hover:text-blue-700">
            Detaylı listeye git
          </Link>
        </div>

        <div className={`mt-4 divide-y divide-slate-100 ${tickets.isFetching ? "opacity-60" : ""}`}>
          {tickets.isLoading ? (
            <EmptyState>Talepler yükleniyor...</EmptyState>
          ) : tickets.isError ? (
            <EmptyState>Talepler alınamadı.</EmptyState>
          ) : tickets.data?.content.length ? (
            tickets.data.content.map((ticket) => (
              <Link
                href={`/tickets/${ticket.id}`}
                key={ticket.id}
                className="flex flex-col gap-3 py-4 hover:bg-slate-50 sm:flex-row sm:items-center"
              >
                <div className="min-w-0 flex-1">
                  <b className="text-sm text-slate-900">TAL-{ticket.id} · {ticket.title}</b>
                  <p className="mt-1 truncate text-xs text-slate-500">{ticket.description}</p>
                </div>
                <StatusBadge status={ticket.status} />
                <PriorityBadge priority={ticket.priority} />
              </Link>
            ))
          ) : (
            <EmptyState>Henüz talep bulunmuyor.</EmptyState>
          )}
        </div>

        {tickets.data && tickets.data.totalPages > 1 && (
          <div className="mt-5 flex flex-col items-center justify-between gap-3 border-t border-slate-100 pt-4 sm:flex-row">
            <p className="text-sm text-slate-500">
              Sayfa {tickets.data.page + 1} / {tickets.data.totalPages}
            </p>
            <div className="flex gap-2">
              <button
                type="button"
                disabled={tickets.data.first || tickets.isFetching}
                onClick={() => setPage((current) => Math.max(0, current - 1))}
                className="flex h-10 items-center gap-2 rounded-lg border border-slate-200 px-4 text-sm font-semibold text-slate-700 hover:border-blue-400 hover:text-blue-600 disabled:cursor-not-allowed disabled:opacity-40"
              >
                <ChevronLeft size={17} /> Önceki
              </button>
              <button
                type="button"
                disabled={tickets.data.last || tickets.isFetching}
                onClick={() => setPage((current) => current + 1)}
                className="flex h-10 items-center gap-2 rounded-lg border border-slate-200 px-4 text-sm font-semibold text-slate-700 hover:border-blue-400 hover:text-blue-600 disabled:cursor-not-allowed disabled:opacity-40"
              >
                Sonraki <ChevronRight size={17} />
              </button>
            </div>
          </div>
        )}
      </section>
    </div>
  );
}
