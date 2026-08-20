"use client";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import {
  ChevronLeft,
  ChevronRight,
  Eye,
  Pencil,
  Search,
  Ticket as TicketIcon,
  Trash2,
} from "lucide-react";
import Link from "next/link";
import { useState } from "react";
import {
  deleteTicket,
  getTickets,
  getMyAssignedTickets,
  getMyCreatedTickets,
} from "../ticket-api";
import {
  EmptyState,
  inputClass,
  PriorityBadge,
  StatusBadge,
} from "./ticket-ui";
import { useCurrentUser } from "@/features/users/current-user";
export function TicketList({
  mode = "all",
}: {
  mode?: "all" | "created" | "assigned";
}) {
  const [search, setSearch] = useState("");
  const [page, setPage] = useState(0);
  const [size, setSize] = useState(10);
  const qc = useQueryClient();
  const { data: currentUser } = useCurrentUser();
  const loader =
    mode === "created"
      ? getMyCreatedTickets
      : mode === "assigned"
        ? getMyAssignedTickets
        : getTickets;
  const query = useQuery({
    queryKey: ["tickets", mode, search, page, size],
    queryFn: () => loader({ search: search || undefined, page, size }),
    placeholderData: (previousData) => previousData,
  });
  const remove = useMutation({
    mutationFn: deleteTicket,
    onSuccess: () => qc.invalidateQueries({ queryKey: ["tickets"] }),
  });
  const askDelete = (id: number) => {
    if (
      window.confirm(
        "Bu talebi kalıcı olarak silmek istediğinize emin misiniz?",
      )
    )
      remove.mutate(id);
  };
  return (
    <section className="mt-5 rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
      <div className="relative max-w-sm">
        <Search className="absolute left-3 top-3 text-slate-400" size={18} />
        <input
          value={search}
          onChange={(e) => {
            setSearch(e.target.value);
            setPage(0);
          }}
          placeholder="Talep ara..."
          className={`${inputClass} pl-10`}
        />
      </div>
      {remove.isError && (
        <p className="mt-4 rounded-lg bg-red-50 p-3 text-sm text-red-700">
          Talep silinemedi. Yetkinizi ve talebin durumunu kontrol edin.
        </p>
      )}
      <div className="mt-5 overflow-x-auto">
        {query.isLoading ? (
          <EmptyState>Yükleniyor...</EmptyState>
        ) : query.isError ? (
          <EmptyState>Talepler alınamadı.</EmptyState>
        ) : !query.data?.content.length ? (
          <EmptyState>
            <div>
              <TicketIcon className="mx-auto mb-2 text-slate-300" />
              Henüz talep bulunmuyor.
            </div>
          </EmptyState>
        ) : (
          <table className="w-full min-w-[940px] text-left text-sm">
            <thead className="border-b border-slate-200 text-xs uppercase text-slate-500">
              <tr>
                <th className="px-3 py-3">Talep</th>
                <th>Durum</th>
                <th>Öncelik</th>
                <th>Atanan</th>
                <th>Oluşturma</th>
                <th className="text-right">İşlemler</th>
              </tr>
            </thead>
            <tbody>
              {query.data.content.map((ticket) => {
                const canManage =
                  !!currentUser &&
                  (currentUser.role === "ADMIN" ||
                    ticket.createdBy.id === currentUser.id);
                const closed = ticket.status === "CLOSED";
                return (
                  <tr
                    key={ticket.id}
                    className="border-b border-slate-100 hover:bg-slate-50"
                  >
                    <td className="px-3 py-4">
                      <Link
                        href={`/tickets/${ticket.id}`}
                        className="font-semibold text-slate-900 hover:text-blue-600"
                      >
                        TAL-{ticket.id} · {ticket.title}
                      </Link>
                      <p className="mt-1 max-w-xl truncate text-xs text-slate-500">
                        {ticket.description}
                      </p>
                    </td>
                    <td>
                      <StatusBadge status={ticket.status} />
                    </td>
                    <td>
                      <PriorityBadge priority={ticket.priority} />
                    </td>
                    <td>
                      {ticket.assignees.length
                        ? ticket.assignees.map((a) => `${a.name} ${a.surname}`).join(", ")
                        : "—"}
                    </td>
                    <td className="text-slate-500">
                      {new Intl.DateTimeFormat("tr-TR").format(
                        new Date(ticket.createdAt),
                      )}
                    </td>
                    <td>
                      <div className="flex justify-end gap-1">
                        <Link
                          title="Görüntüle"
                          aria-label="Talebi görüntüle"
                          href={`/tickets/${ticket.id}`}
                          className="rounded-lg p-2 text-blue-600 hover:bg-blue-50"
                        >
                          <Eye size={18} />
                        </Link>
                        {canManage && (
                          <Link
                            title={
                              closed
                                ? "Kapalı talep güncellenemez"
                                : "Güncelle"
                            }
                            aria-label="Talebi güncelle"
                            href={
                              closed
                                ? `/tickets/${ticket.id}`
                                : `/tickets/${ticket.id}/edit`
                            }
                            className={`rounded-lg p-2 ${closed ? "cursor-not-allowed text-slate-300" : "text-amber-600 hover:bg-amber-50"}`}
                          >
                            <Pencil size={18} />
                          </Link>
                        )}
                        {canManage && (
                          <button
                            title={closed ? "Kapalı talep silinemez" : "Sil"}
                            aria-label="Talebi sil"
                            disabled={closed || remove.isPending}
                            onClick={() => askDelete(ticket.id)}
                            className="rounded-lg p-2 text-red-600 hover:bg-red-50 disabled:cursor-not-allowed disabled:text-slate-300"
                          >
                            <Trash2 size={18} />
                          </button>
                        )}
                      </div>
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        )}
      </div>
      {query.data && query.data.totalElements > 0 && (
        <div className="mt-5 flex flex-col gap-4 border-t border-slate-100 pt-5 sm:flex-row sm:items-center sm:justify-between">
          <div className="flex items-center gap-3 text-sm text-slate-500">
            <span>
              Toplam <b className="text-slate-700">{query.data.totalElements}</b> talep
            </span>
            <label className="flex items-center gap-2">
              Sayfa başına
              <select
                value={size}
                onChange={(event) => {
                  setSize(Number(event.target.value));
                  setPage(0);
                }}
                className="rounded-lg border border-slate-200 bg-white px-2 py-1.5 text-sm text-slate-700"
              >
                <option value={10}>10</option>
                <option value={20}>20</option>
                <option value={50}>50</option>
              </select>
            </label>
          </div>
          <nav className="flex items-center gap-1" aria-label="Talep sayfaları">
            <button
              type="button"
              aria-label="Önceki sayfa"
              disabled={query.data.first || query.isFetching}
              onClick={() => setPage((current) => Math.max(0, current - 1))}
              className="grid size-9 place-items-center rounded-lg border border-slate-200 text-slate-600 hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-40"
            >
              <ChevronLeft size={17} />
            </button>
            {pageNumbers(page, query.data.totalPages).map((pageNumber) => (
              <button
                type="button"
                key={pageNumber}
                aria-current={pageNumber === page ? "page" : undefined}
                onClick={() => setPage(pageNumber)}
                className={`size-9 rounded-lg text-sm font-semibold ${pageNumber === page ? "bg-blue-600 text-white" : "border border-slate-200 text-slate-600 hover:bg-slate-50"}`}
              >
                {pageNumber + 1}
              </button>
            ))}
            <button
              type="button"
              aria-label="Sonraki sayfa"
              disabled={query.data.last || query.isFetching}
              onClick={() => setPage((current) => current + 1)}
              className="grid size-9 place-items-center rounded-lg border border-slate-200 text-slate-600 hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-40"
            >
              <ChevronRight size={17} />
            </button>
          </nav>
        </div>
      )}
    </section>
  );
}

function pageNumbers(currentPage: number, totalPages: number) {
  const start = Math.max(0, Math.min(currentPage - 2, totalPages - 5));
  const end = Math.min(totalPages, start + 5);
  return Array.from({ length: Math.max(0, end - start) }, (_, index) => start + index);
}
