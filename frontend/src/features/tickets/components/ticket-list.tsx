"use client";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import {
  AlertTriangle,
  ChevronLeft,
  ChevronRight,
  Eye,
  Info,
  Pencil,
  Search,
  Ticket as TicketIcon,
  Trash2,
} from "lucide-react";
import Link from "next/link";
import { usePathname, useRouter, useSearchParams } from "next/navigation";
import { useCallback, useState } from "react";
import {
  deleteTicket,
  getTickets,
  getMyAssignedTickets,
  getMyCreatedTickets,
  getUsers,
} from "../ticket-api";
import {
  EmptyState,
  inputClass,
  PriorityBadge,
  StatusBadge,
} from "./ticket-ui";
import { hasPermission, useCurrentUser } from "@/features/users/current-user";
import { getErrorMessage } from "@/lib/api-client";
import type { TicketPriority, TicketStatus } from "../types";

const PAGE_SIZES = [10, 20, 50] as const;
const STATUSES: TicketStatus[] = ["OPEN", "IN_PROGRESS", "RESOLVED", "CLOSED"];
const PRIORITIES: TicketPriority[] = ["LOW", "MEDIUM", "HIGH", "CRITICAL"];
const statusLabels: Record<TicketStatus, string> = { OPEN: "Açık", IN_PROGRESS: "İşlemde", RESOLVED: "Çözüldü", CLOSED: "Kapalı" };
const priorityLabels: Record<TicketPriority, string> = { LOW: "Düşük", MEDIUM: "Orta", HIGH: "Yüksek", CRITICAL: "Kritik" };

function enumParam<T extends string>(value: string | null, allowed: readonly T[]): T | "" {
  return value && allowed.includes(value as T) ? value as T : "";
}
export function TicketList({
  mode = "all",
}: {
  mode?: "all" | "created" | "assigned";
}) {
  const router = useRouter();
  const pathname = usePathname();
  const searchParams = useSearchParams();
  const search = searchParams.get("search")?.trim() ?? "";
  const status = enumParam(searchParams.get("status"), STATUSES);
  const priority = enumParam(searchParams.get("priority"), PRIORITIES);
  const assignedTo = searchParams.get("assignedTo") ?? "";
  const createdBy = searchParams.get("createdBy") ?? "";
  const requestedPage = Number(searchParams.get("page") ?? "1");
  const page = Number.isInteger(requestedPage) && requestedPage > 0 ? requestedPage - 1 : 0;
  const requestedSize = Number(searchParams.get("size") ?? "10");
  const size = PAGE_SIZES.includes(requestedSize as typeof PAGE_SIZES[number]) ? requestedSize : 10;
  const updateParams = useCallback((updates: Record<string, string | number | null>, push = false) => {
    const params = new URLSearchParams(searchParams.toString());
    Object.entries(updates).forEach(([key, value]) => {
      if (value === null || value === "") params.delete(key);
      else params.set(key, String(value));
    });
    const queryString = params.toString();
    const url = queryString ? `${pathname}?${queryString}` : pathname;
    const currentQuery = searchParams.toString();
    const currentUrl = currentQuery ? `${pathname}?${currentQuery}` : pathname;
    if (url === currentUrl) return;
    if (push) router.push(url, { scroll: false });
    else router.replace(url, { scroll: false });
  }, [pathname, router, searchParams]);

  const setPage = (newPage: number) => updateParams({ page: newPage > 0 ? newPage + 1 : null }, true);
  const nextPage = () => setPage(page + 1);
  const prevPage = () => setPage(Math.max(0, page - 1));
  const changeSize = (newSize: number) => updateParams({ size: newSize === 10 ? null : newSize, page: null }, true);
  const qc = useQueryClient();
  const { data: currentUser } = useCurrentUser();
  const canFilterUsers = mode === "all" && hasPermission(currentUser, "USER_VIEW");
  const users = useQuery({ queryKey: ["users", "ticket-filters"], queryFn: getUsers, enabled: canFilterUsers });
  const loader =
    mode === "created"
      ? getMyCreatedTickets
      : mode === "assigned"
        ? getMyAssignedTickets
        : getTickets;
  const query = useQuery({
    queryKey: ["tickets", mode, search, status, priority, assignedTo, createdBy, page, size],
    queryFn: () => loader({
      search: search || undefined,
      status: mode === "all" ? status || undefined : undefined,
      priority: mode === "all" ? priority || undefined : undefined,
      assignedTo: mode === "all" ? assignedTo || undefined : undefined,
      createdBy: mode === "all" ? createdBy || undefined : undefined,
      page,
      size,
    }),
    placeholderData: (previousData) => previousData,
  });
  const [confirmDeleteId, setConfirmDeleteId] = useState<number | null>(null);
  const [closedNoticeId, setClosedNoticeId] = useState<number | null>(null);
  const remove = useMutation({
    mutationFn: deleteTicket,
    onSuccess: () => qc.invalidateQueries({ queryKey: ["tickets"] }),
    onSettled: () => setConfirmDeleteId(null),
  });
  const confirmDeleteTicket = query.data?.content.find((t) => t.id === confirmDeleteId);
  const closedNoticeTicket = query.data?.content.find((t) => t.id === closedNoticeId);
  return (
    <section className="mt-5 rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
      <div className={`grid gap-3 ${mode === "all" ? "md:grid-cols-2 xl:grid-cols-5" : "max-w-sm"}`}>
        <div className="relative">
          <Search className="absolute left-3 top-3 text-slate-400" size={18} />
          <input value={search} onChange={(event) => updateParams({ search: event.target.value || null, page: null })} placeholder="Talep ara..." className={`${inputClass} pl-10`} />
        </div>
        {mode === "all" && <>
          <select value={status} onChange={(event) => updateParams({ status: event.target.value || null, page: null })} className={inputClass}>
            <option value="">Tüm durumlar</option>
            {STATUSES.map(value => <option key={value} value={value}>{statusLabels[value]}</option>)}
          </select>
          <select value={priority} onChange={(event) => updateParams({ priority: event.target.value || null, page: null })} className={inputClass}>
            <option value="">Tüm öncelikler</option>
            {PRIORITIES.map(value => <option key={value} value={value}>{priorityLabels[value]}</option>)}
          </select>
          {canFilterUsers && <>
            <select value={assignedTo} disabled={users.isLoading} onChange={(event) => updateParams({ assignedTo: event.target.value || null, page: null })} className={inputClass}>
              <option value="">Tüm atananlar</option>
              {users.data?.content.map(user => <option key={user.id} value={user.id}>{user.name} {user.surname}</option>)}
            </select>
            <select value={createdBy} disabled={users.isLoading} onChange={(event) => updateParams({ createdBy: event.target.value || null, page: null })} className={inputClass}>
              <option value="">Tüm oluşturanlar</option>
              {users.data?.content.map(user => <option key={user.id} value={user.id}>{user.name} {user.surname}</option>)}
            </select>
          </>}
        </>}
      </div>
      {(search || status || priority || assignedTo || createdBy) && <button type="button" onClick={() => router.replace(pathname, { scroll: false })} className="mt-3 text-sm font-semibold text-blue-600 hover:text-blue-700">Filtreleri temizle</button>}
      {remove.isError && (
        <p className="mt-4 rounded-lg bg-red-50 p-3 text-sm text-red-700">
          {getErrorMessage(remove.error, "Talep silinemedi. Yetkinizi ve talebin durumunu kontrol edin.")}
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
                  (hasPermission(currentUser, "TICKET_UPDATE_ANY") ||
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
                            disabled={remove.isPending}
                            onClick={() => closed ? setClosedNoticeId(ticket.id) : setConfirmDeleteId(ticket.id)}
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
                onChange={(event) => changeSize(Number(event.target.value))}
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
              onClick={prevPage}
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
              onClick={nextPage}
              className="grid size-9 place-items-center rounded-lg border border-slate-200 text-slate-600 hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-40"
            >
              <ChevronRight size={17} />
            </button>
          </nav>
        </div>
      )}
      {confirmDeleteId !== null && (
        <ConfirmDialog
          title="Talebi sil"
          message={
            confirmDeleteTicket
              ? `"TAL-${confirmDeleteTicket.id} · ${confirmDeleteTicket.title}" talebini kalıcı olarak silmek istediğinize emin misiniz? Bu işlem geri alınamaz.`
              : "Bu talebi kalıcı olarak silmek istediğinize emin misiniz? Bu işlem geri alınamaz."
          }
          confirmLabel="Sil"
          pending={remove.isPending}
          onConfirm={() => remove.mutate(confirmDeleteId)}
          onCancel={() => setConfirmDeleteId(null)}
        />
      )}
      {closedNoticeId !== null && (
        <InfoDialog
          title="Kapalı talep silinemez"
          message={
            closedNoticeTicket
              ? `"TAL-${closedNoticeTicket.id} · ${closedNoticeTicket.title}" kapalı olduğu için silinemez. Silmek için önce talebi yeniden açmanız gerekir.`
              : "Kapalı talepler silinemez. Silmek için önce talebi yeniden açmanız gerekir."
          }
          ticketId={closedNoticeId}
          onDismiss={() => setClosedNoticeId(null)}
        />
      )}
    </section>
  );
}

function pageNumbers(currentPage: number, totalPages: number) {
  const start = Math.max(0, Math.min(currentPage - 2, totalPages - 5));
  const end = Math.min(totalPages, start + 5);
  return Array.from({ length: Math.max(0, end - start) }, (_, index) => start + index);
}

function ConfirmDialog({ title, message, confirmLabel, pending, onConfirm, onCancel }: {
  title: string;
  message: string;
  confirmLabel: string;
  pending: boolean;
  onConfirm: () => void;
  onCancel: () => void;
}) {
  return (
    <div
      role="presentation"
      onClick={onCancel}
      className="fixed inset-0 z-50 grid place-items-center bg-slate-950/50 p-4"
    >
      <div
        role="alertdialog"
        aria-modal="true"
        aria-labelledby="confirm-dialog-title"
        aria-describedby="confirm-dialog-message"
        onClick={(event) => event.stopPropagation()}
        className="w-full max-w-sm rounded-xl bg-white p-6 shadow-2xl"
      >
        <div className="flex items-start gap-3">
          <span className="grid size-10 shrink-0 place-items-center rounded-full bg-red-50 text-red-600">
            <AlertTriangle size={20} />
          </span>
          <div>
            <h2 id="confirm-dialog-title" className="font-bold text-slate-900">{title}</h2>
            <p id="confirm-dialog-message" className="mt-1 text-sm text-slate-500">{message}</p>
          </div>
        </div>
        <div className="mt-6 flex justify-end gap-3">
          <button
            type="button"
            disabled={pending}
            onClick={onCancel}
            className="rounded-lg px-4 py-2.5 text-sm font-semibold text-slate-600 hover:bg-slate-100 disabled:cursor-not-allowed disabled:opacity-50"
          >
            Vazgeç
          </button>
          <button
            type="button"
            disabled={pending}
            onClick={onConfirm}
            className="rounded-lg bg-red-600 px-4 py-2.5 text-sm font-semibold text-white hover:bg-red-700 disabled:cursor-not-allowed disabled:opacity-50"
          >
            {pending ? "Siliniyor..." : confirmLabel}
          </button>
        </div>
      </div>
    </div>
  );
}

function InfoDialog({ title, message, ticketId, onDismiss }: {
  title: string;
  message: string;
  ticketId: number;
  onDismiss: () => void;
}) {
  return (
    <div
      role="presentation"
      onClick={onDismiss}
      className="fixed inset-0 z-50 grid place-items-center bg-slate-950/50 p-4"
    >
      <div
        role="alertdialog"
        aria-modal="true"
        aria-labelledby="info-dialog-title"
        aria-describedby="info-dialog-message"
        onClick={(event) => event.stopPropagation()}
        className="w-full max-w-sm rounded-xl bg-white p-6 shadow-2xl"
      >
        <div className="flex items-start gap-3">
          <span className="grid size-10 shrink-0 place-items-center rounded-full bg-amber-50 text-amber-600">
            <Info size={20} />
          </span>
          <div>
            <h2 id="info-dialog-title" className="font-bold text-slate-900">{title}</h2>
            <p id="info-dialog-message" className="mt-1 text-sm text-slate-500">{message}</p>
          </div>
        </div>
        <div className="mt-6 flex justify-end gap-3">
          <button
            type="button"
            onClick={onDismiss}
            className="rounded-lg px-4 py-2.5 text-sm font-semibold text-slate-600 hover:bg-slate-100"
          >
            Tamam
          </button>
          <Link
            href={`/tickets/${ticketId}`}
            onClick={onDismiss}
            className="rounded-lg bg-blue-600 px-4 py-2.5 text-sm font-semibold text-white hover:bg-blue-700"
          >
            Talebi görüntüle
          </Link>
        </div>
      </div>
    </div>
  );
}
