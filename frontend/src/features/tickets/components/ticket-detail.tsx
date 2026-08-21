"use client";

import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { AlertTriangle, CheckCircle2, Clock3, RotateCcw, Send, Timer, UserRound } from "lucide-react";
import { useRef, useState } from "react";
import { useCurrentUser } from "@/features/users/current-user";
import {
  assignTicket,
  createComment,
  getComments,
  getTicket,
  getTicketSla,
  getTicketHistory,
  getUsers,
  reopenTicket,
  newIdempotencyKey,
} from "../ticket-api";
import {
  EmptyState,
  inputClass,
  PriorityBadge,
  StatusBadge,
  UserMultiSelect,
} from "./ticket-ui";
import { SubtaskSection } from "./subtask-section";
import type { Ticket, TicketUser } from "../types";
import { getErrorMessage } from "@/lib/api-client";

export function TicketDetail({ id }: { id: string }) {
  const queryClient = useQueryClient();
  const [message, setMessage] = useState("");
  const commentIdempotencyKey = useRef(newIdempotencyKey());
  const [reopenReason, setReopenReason] = useState("");
  const [tab, setTab] = useState<"detail" | "comments" | "history">("detail");
  const { data: currentUser } = useCurrentUser();
  const canAssign =
    currentUser?.role === "ADMIN" || currentUser?.role === "MANAGER";

  const ticket = useQuery({
    queryKey: ["ticket", id],
    queryFn: () => getTicket(id),
  });
  const sla = useQuery({
    queryKey: ["ticket-sla", id],
    queryFn: () => getTicketSla(id),
    refetchInterval: 60_000,
  });
  const canViewActivity =
    !!currentUser &&
    !!ticket.data &&
    (canAssign ||
      currentUser.id === ticket.data.createdBy.id ||
      ticket.data.assignees.some((a) => a.id === currentUser.id));
  const comments = useQuery({
    queryKey: ["comments", id],
    queryFn: () => getComments(id),
    enabled: canViewActivity,
  });
  const history = useQuery({
    queryKey: ["ticket-history", id],
    queryFn: () => getTicketHistory(id),
    enabled: canViewActivity,
  });
  const users = useQuery({
    queryKey: ["users"],
    queryFn: getUsers,
    enabled: canAssign,
  });

  const addComment = useMutation({
    mutationFn: () => createComment(id, message, commentIdempotencyKey.current),
    onSuccess: () => {
      commentIdempotencyKey.current = newIdempotencyKey();
      setMessage("");
      queryClient.invalidateQueries({ queryKey: ["comments", id] });
      queryClient.invalidateQueries({ queryKey: ["ticket-history", id] });
    },
  });
  const assign = useMutation({
    mutationFn: (userIds: string[]) => assignTicket(id, userIds),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["ticket", id] });
      queryClient.invalidateQueries({ queryKey: ["ticket-history", id] });
    },
  });
  const reopen = useMutation({
    mutationFn: () => reopenTicket(id, reopenReason.trim()),
    onSuccess: () => {
      setReopenReason("");
      queryClient.invalidateQueries({ queryKey: ["ticket", id] });
      queryClient.invalidateQueries({ queryKey: ["ticket-history", id] });
      queryClient.invalidateQueries({ queryKey: ["ticket-sla", id] });
      queryClient.invalidateQueries({ queryKey: ["tickets"] });
    },
  });

  if (ticket.isLoading) return <EmptyState>Talep yükleniyor...</EmptyState>;
  if (!ticket.data) return <EmptyState>Talep bulunamadı.</EmptyState>;
  const currentTicket = ticket.data;
  const canReopen = currentTicket.status === "CLOSED" && !!currentUser &&
    (canAssign || currentUser.id === currentTicket.createdBy.id);

  return (
    <>
      <div className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">
        <div className="flex items-center gap-2">
          <span className="rounded bg-blue-50 px-2 py-1 text-xs font-bold text-blue-700">
            TAL-{currentTicket.id}
          </span>
          <StatusBadge status={currentTicket.status} />
        </div>
        <h2 className="mt-4 text-xl font-bold">{currentTicket.title}</h2>
        <p className="mt-2 text-sm text-slate-600">{currentTicket.description}</p>
        <div className="mt-6 grid gap-5 border-t border-slate-100 pt-5 sm:grid-cols-2 xl:grid-cols-4">
          <Info label="Oluşturan" value={`${currentTicket.createdBy.name} ${currentTicket.createdBy.surname}`} />
          <Info
            label="Atanan"
            value={currentTicket.assignees.length ? currentTicket.assignees.map((a) => `${a.name} ${a.surname}`).join(", ") : "Atanmadı"}
          />
          <Info label="Öncelik" value={<PriorityBadge priority={currentTicket.priority} />} />
          <Info label="Oluşturma" value={formatDate(currentTicket.createdAt)} />
          <Info label="Son Güncelleme" value={formatDate(currentTicket.updatedAt)} />
          <Info label="Kategori" value={currentTicket.category.name} />
          <Info label="Alt kategori" value={currentTicket.subcategory.name} />
        </div>
      </div>

      {canReopen && (
        <section className="mt-5 rounded-xl border border-blue-200 bg-blue-50 p-5">
          <div className="flex items-center gap-2 text-blue-800"><RotateCcw size={19} /><h3 className="font-bold">Ticket&apos;ı yeniden aç</h3></div>
          <p className="mt-1 text-sm text-blue-700">Sorun devam ediyorsa nedenini belirterek ticket&apos;ı tekrar OPEN durumuna getirebilirsiniz.</p>
          <textarea
            value={reopenReason}
            onChange={(event) => setReopenReason(event.target.value)}
            maxLength={1000}
            placeholder="Yeniden açma nedenini yazın..."
            className={`${inputClass} mt-4 min-h-24 bg-white py-3`}
          />
          <div className="mt-3 flex items-center justify-between gap-3">
            <span className="text-xs text-blue-600">{reopenReason.length}/1000</span>
            <button
              type="button"
              onClick={() => reopen.mutate()}
              disabled={!reopenReason.trim() || reopen.isPending}
              className="flex items-center gap-2 rounded-lg bg-blue-600 px-5 py-3 text-sm font-semibold text-white disabled:opacity-50"
            >
              <RotateCcw size={16} />
              {reopen.isPending ? "Yeniden açılıyor..." : "Yeniden aç"}
            </button>
          </div>
          {reopen.isError && <p className="mt-3 text-sm text-red-600">{getErrorMessage(reopen.error, "Ticket yeniden açılamadı. Yetkinizi ve ticket durumunu kontrol edin.")}</p>}
        </section>
      )}

      {sla.data && (
        <div className="mt-5 grid gap-4 md:grid-cols-2">
          <SlaCard
            title="İlk yanıt SLA"
            state={sla.data.responseState}
            dueAt={sla.data.responseDueAt}
            completedAt={sla.data.firstResponseAt}
            observedAt={sla.dataUpdatedAt}
          />
          <SlaCard
            title="Çözüm SLA"
            state={sla.data.resolutionState}
            dueAt={sla.data.resolutionDueAt}
            completedAt={sla.data.resolvedAt}
            observedAt={sla.dataUpdatedAt}
          />
        </div>
      )}

      {canViewActivity && <SubtaskSection ticket={currentTicket} currentUser={currentUser} users={users.data?.content ?? []} />}

      <div className="mt-5 rounded-xl border border-slate-200 bg-white shadow-sm">
        <div className="flex border-b border-slate-200 px-5">
          <Tab active={tab === "detail"} onClick={() => setTab("detail")}>Detaylar</Tab>
          {canViewActivity && (
            <>
              <Tab active={tab === "comments"} onClick={() => setTab("comments")}>
                Yorumlar ({comments.data?.totalElements ?? 0})
              </Tab>
              <Tab active={tab === "history"} onClick={() => setTab("history")}>
                Geçmiş ({history.data?.length ?? 0})
              </Tab>
            </>
          )}
        </div>

        {tab === "detail" ? (
          <div className="grid gap-7 p-5 lg:grid-cols-2">
            <div className="space-y-5">
              <Info label="Durum" value={<StatusBadge status={currentTicket.status} />} />
              <Info label="Öncelik" value={<PriorityBadge priority={currentTicket.priority} />} />
              <Info label="Kategori" value={`${currentTicket.category.name} / ${currentTicket.subcategory.name}`} />
              {canAssign ? (
                <div>
                  <p className="mb-2 text-xs text-slate-400">Atanacak Kişiler</p>
                  <AssigneeEditor
                    key={currentTicket.id}
                    ticket={currentTicket}
                    users={users.data?.content ?? []}
                    disabled={currentTicket.status === "CLOSED"}
                    pending={assign.isPending}
                    onSave={(userIds) => assign.mutate(userIds)}
                  />
                </div>
              ) : (
                <div className="rounded-lg border border-amber-200 bg-amber-50 p-3 text-sm text-amber-700">
                  Kişi atama yetkiniz yok. Yalnızca MANAGER veya ADMIN ticket atayabilir.
                </div>
              )}
            </div>
            <div>
              <p className="text-xs text-slate-400">Açıklama</p>
              <p className="mt-2 text-sm leading-6 text-slate-700">{currentTicket.description}</p>
            </div>
          </div>
        ) : tab === "comments" ? (
          <div className="p-5">
            <div className="space-y-3">
              {comments.isLoading ? (
                <p className="py-6 text-center text-sm text-slate-400">Yorumlar yükleniyor...</p>
              ) : comments.data?.content.length ? (
                comments.data.content.map((comment) => (
                  <div key={comment.id} className="rounded-lg border border-slate-200 p-4">
                    <div className="flex items-center gap-3">
                      <span className="grid size-9 place-items-center rounded-full bg-slate-900 text-white"><UserRound size={17} /></span>
                      <div>
                        <b className="text-sm">{comment.user.name} {comment.user.surname}</b>
                        <p className="text-xs text-slate-400">{formatDate(comment.createdAt)}</p>
                      </div>
                    </div>
                    <p className="mt-3 text-sm">{comment.message}</p>
                  </div>
                ))
              ) : (
                <p className="py-6 text-center text-sm text-slate-400">Henüz yorum eklenmemiş.</p>
              )}
            </div>
            {currentTicket.status === "CLOSED" ? (
              <p className="mt-6 rounded-lg border border-slate-200 bg-slate-50 p-3 text-sm text-slate-600">
                Kapalı taleplere yeni yorum eklenemez.
              </p>
            ) : (
              <form
                onSubmit={(event) => {
                  event.preventDefault();
                  if (message.trim()) addComment.mutate();
                }}
                className="mt-6"
              >
                <textarea
                  required
                  value={message}
                  onChange={(event) => { commentIdempotencyKey.current = newIdempotencyKey(); setMessage(event.target.value); }}
                  maxLength={2000}
                  placeholder="Yorumunuzu yazın..."
                  className={`${inputClass} min-h-28 py-3`}
                />
                <div className="mt-3 flex items-center justify-between">
                  <span className="text-xs text-slate-400">{message.length}/2000</span>
                  <button
                    disabled={!message.trim() || addComment.isPending}
                    className="flex items-center gap-2 rounded-lg bg-blue-600 px-5 py-3 text-sm font-semibold text-white disabled:opacity-50"
                  >
                    <Send size={16} />
                    {addComment.isPending ? "Gönderiliyor..." : "Gönder"}
                  </button>
                </div>
                {addComment.isError && (
                  <p className="mt-3 text-sm text-red-600">{getErrorMessage(addComment.error, "Yorum eklenemedi. Yetkinizi ve ticket durumunu kontrol edin.")}</p>
                )}
              </form>
            )}
          </div>
        ) : (
          <div className="p-5">
            {history.isLoading ? (
              <p className="py-6 text-center text-sm text-slate-400">Talep geçmişi yükleniyor...</p>
            ) : history.data?.length ? (
              <div>
                {history.data.map((event, index) => (
                  <div key={event.id} className="relative flex gap-4 pb-6 last:pb-0">
                    {index < history.data.length - 1 && (
                      <span className="absolute left-[17px] top-9 h-[calc(100%-1rem)] w-px bg-slate-200" />
                    )}
                    <span className="relative z-10 grid size-9 shrink-0 place-items-center rounded-full bg-blue-50 text-blue-700">
                      <Clock3 size={16} />
                    </span>
                    <div className="min-w-0 pt-0.5">
                      <p className="text-sm font-semibold text-slate-800">{historyLabel(event.eventType)}</p>
                      <p className="mt-1 text-xs text-slate-500">
                        {event.actor.name} {event.actor.surname} · {formatDate(event.occurredAt)}
                      </p>
                      {(event.oldValue || event.newValue) && (
                        <div className="mt-2 rounded-lg bg-slate-50 px-3 py-2 text-xs text-slate-600">
                          {event.oldValue && <p>Önce: {event.oldValue}</p>}
                          {event.newValue && <p>Sonra: {event.newValue}</p>}
                        </div>
                      )}
                      {event.details && <p className="mt-2 text-xs text-slate-600">Neden: {event.details}</p>}
                    </div>
                  </div>
                ))}
              </div>
            ) : (
              <p className="py-6 text-center text-sm text-slate-400">Bu talep için geçmiş kaydı bulunamadı.</p>
            )}
          </div>
        )}
      </div>
    </>
  );
}

function SlaCard({ title, state, dueAt, completedAt, observedAt }: {
  title: string;
  state: "PENDING" | "MET" | "BREACHED";
  dueAt: string;
  completedAt: string | null;
  observedAt: number;
}) {
  const effectiveState = state === "PENDING" && new Date(dueAt).getTime() < observedAt ? "BREACHED" : state;
  const styles = {
    PENDING: "border-amber-200 bg-amber-50 text-amber-700",
    MET: "border-emerald-200 bg-emerald-50 text-emerald-700",
    BREACHED: "border-red-200 bg-red-50 text-red-700",
  }[effectiveState];
  const Icon = effectiveState === "MET" ? CheckCircle2 : effectiveState === "BREACHED" ? AlertTriangle : Timer;
  const label = effectiveState === "MET" ? "Karşılandı" : effectiveState === "BREACHED" ? "İhlal edildi" : remainingLabel(dueAt, observedAt);

  return (
    <section className={`rounded-xl border p-5 ${styles}`}>
      <div className="flex items-center justify-between gap-3">
        <div className="flex items-center gap-3"><Icon size={21} /><h3 className="font-bold">{title}</h3></div>
        <span className="rounded-full bg-white/70 px-3 py-1 text-xs font-bold">{label}</span>
      </div>
      <p className="mt-3 text-xs">Hedef: {formatDate(dueAt)}</p>
      {completedAt && <p className="mt-1 text-xs">Gerçekleşme: {formatDate(completedAt)}</p>}
    </section>
  );
}

function remainingLabel(dueAt: string, observedAt: number) {
  const minutes = Math.max(0, Math.ceil((new Date(dueAt).getTime() - observedAt) / 60_000));
  if (minutes < 60) return `${minutes} dk kaldı`;
  const hours = Math.floor(minutes / 60);
  const rest = minutes % 60;
  return rest ? `${hours} sa ${rest} dk kaldı` : `${hours} sa kaldı`;
}

function AssigneeEditor({ ticket, users, disabled, pending, onSave }: {
  ticket: Ticket;
  users: TicketUser[];
  disabled: boolean;
  pending: boolean;
  onSave: (userIds: string[]) => void;
}) {
  const [selected, setSelected] = useState<string[]>(() => ticket.assignees.map((a) => a.id));
  return (
    <div>
      <UserMultiSelect users={users} selected={selected} onChange={setSelected} disabled={disabled} />
      <button
        type="button"
        disabled={disabled || pending}
        onClick={() => onSave(selected)}
        className="mt-3 h-10 rounded-lg bg-blue-600 px-4 text-sm font-semibold text-white disabled:opacity-50"
      >
        {pending ? "Kaydediliyor..." : "Kaydet"}
      </button>
    </div>
  );
}

function Info({ label, value }: { label: string; value: React.ReactNode }) {
  return (
    <div>
      <p className="text-xs text-slate-400">{label}</p>
      <div className="mt-1 text-sm font-semibold text-slate-700">{value}</div>
    </div>
  );
}

function Tab({ active, onClick, children }: { active: boolean; onClick: () => void; children: React.ReactNode }) {
  return (
    <button
      onClick={onClick}
      className={`border-b-2 px-4 py-4 text-sm font-semibold ${active ? "border-blue-600 text-blue-600" : "border-transparent text-slate-500"}`}
    >
      {children}
    </button>
  );
}

function formatDate(value: string) {
  return new Intl.DateTimeFormat("tr-TR", {
    dateStyle: "short",
    timeStyle: "short",
  }).format(new Date(value));
}

function historyLabel(eventType: string) {
  const labels: Record<string, string> = {
    CREATED: "Talep oluşturuldu",
    UPDATED: "Talep bilgileri güncellendi",
    ASSIGNED: "Talep atandı",
    STATUS_CHANGED: "Talep durumu değiştirildi",
    COMMENT_ADDED: "Yorum eklendi",
    REOPENED: "Talep yeniden açıldı",
    DELETED: "Talep silindi",
  };
  return labels[eventType] ?? eventType;
}
