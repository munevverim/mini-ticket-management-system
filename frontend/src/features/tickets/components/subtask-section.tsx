"use client";

import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { ArrowRight, CheckCircle2, ChevronDown, Circle, Clock3, History, Pencil, PlayCircle, Plus, RotateCcw, Trash2, XCircle } from "lucide-react";
import { useRef, useState } from "react";
import type { SubtaskHistoryEvent, SubtaskStatus, Ticket, User } from "../types";
import { assignSubtask, changeSubtaskStatus, createSubtask, deleteSubtask, getSubtaskHistory, getSubtasks, newIdempotencyKey, unassignSubtask, updateSubtask } from "../ticket-api";
import { inputClass } from "./ticket-ui";
import { getErrorMessage } from "@/lib/api-client";
import { hasPermission } from "@/features/users/current-user";

const statusLabels: Record<SubtaskStatus, string> = {
  TODO: "Yapılacak",
  IN_PROGRESS: "Devam ediyor",
  COMPLETED: "Tamamlandı",
  CANCELLED: "İptal edildi",
};

export function SubtaskSection({ ticket, currentUser, users }: { ticket: Ticket; currentUser?: User; users: User[] }) {
  const queryClient = useQueryClient();
  const [title, setTitle] = useState("");
  const [description, setDescription] = useState("");
  const [assigneeId, setAssigneeId] = useState("");
  const createIdempotencyKey = useRef(newIdempotencyKey());
  const [historyId, setHistoryId] = useState<number | null>(null);
  const [editingId, setEditingId] = useState<number | null>(null);
  const [editTitle, setEditTitle] = useState("");
  const [editDescription, setEditDescription] = useState("");
  const [showAllHistory, setShowAllHistory] = useState(false);
  const [statusNotice, setStatusNotice] = useState<{ id: number; message: string } | null>(null);
  const canManageAny = hasPermission(currentUser, "SUBTASK_MANAGE_ANY");
  const canAssignSubtask = hasPermission(currentUser, "SUBTASK_ASSIGN");
  const ticketSubtasksEditable = ticket.status === "OPEN" || ticket.status === "IN_PROGRESS";
  const canCreate = ticketSubtasksEditable && !!currentUser && (canManageAny || ticket.assignees.some(a => a.id === currentUser.id));
  const queryKey = ["subtasks", String(ticket.id)];
  const subtasks = useQuery({ queryKey, queryFn: () => getSubtasks(ticket.id) });
  const history = useQuery({ queryKey: ["subtask-history", historyId], queryFn: () => getSubtaskHistory(historyId!), enabled: historyId !== null });
  const refresh = () => {
    queryClient.invalidateQueries({ queryKey });
    queryClient.invalidateQueries({ queryKey: ["ticket-history", String(ticket.id)] });
  };
  const create = useMutation({
    mutationFn: () => createSubtask(ticket.id, { title: title.trim(), description: description.trim() || undefined, assigneeId: assigneeId || undefined }, createIdempotencyKey.current),
    onSuccess: () => { createIdempotencyKey.current = newIdempotencyKey(); setTitle(""); setDescription(""); setAssigneeId(""); refresh(); },
  });
  const status = useMutation({ mutationFn: ({ id, value }: { id: number; value: SubtaskStatus }) => changeSubtaskStatus(id, value), onSuccess: refresh });
  const assign = useMutation({ mutationFn: ({ id, userId }: { id: number; userId: string }) => assignSubtask(id, userId), onSuccess: refresh });
  const unassign = useMutation({ mutationFn: unassignSubtask, onSuccess: refresh });
  const remove = useMutation({ mutationFn: deleteSubtask, onSuccess: refresh });
  const update = useMutation({ mutationFn: ({ id, title, description }: { id: number; title: string; description: string }) => updateSubtask(id, { title, description: description || undefined }), onSuccess: () => { setEditingId(null); refresh(); } });
  const completed = subtasks.data?.filter(item => item.status === "COMPLETED" || item.status === "CANCELLED").length ?? 0;

  return (
    <section className="mt-5 rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
      <div className="flex items-center justify-between gap-3">
        <div><h3 className="font-bold">Alt Görevler</h3><p className="mt-1 text-xs text-slate-500">{completed}/{subtasks.data?.length ?? 0} tamamlandı</p></div>
        {subtasks.data?.length ? <span className="text-sm font-semibold text-blue-600">%{Math.round(completed * 100 / subtasks.data.length)}</span> : null}
      </div>

      <div className="mt-4 space-y-3">
        {subtasks.isLoading && <p className="text-sm text-slate-400">Alt görevler yükleniyor...</p>}
        {subtasks.data?.map(item => {
          const targetStatus = nextStatus(item.status);
          const requiresTicketInProgress = (targetStatus === "IN_PROGRESS" || targetStatus === "COMPLETED") && ticket.status !== "IN_PROGRESS";
          const requiresAssignee = targetStatus === "IN_PROGRESS" && !item.assignedTo;
          const canChangeStatus = ticketSubtasksEditable && !!currentUser && (canManageAny || currentUser.id === item.assignedTo?.id);
          const canDelete = ticketSubtasksEditable && !!currentUser && (canManageAny || currentUser.id === item.createdBy.id);
          const canUpdate = ticketSubtasksEditable && !!currentUser && (canManageAny || currentUser.id === item.createdBy.id || currentUser.id === item.assignedTo?.id);
          return (
            <div key={item.id} className="rounded-lg border border-slate-200 p-4">
              <div className="flex items-start gap-3">
                {item.status === "COMPLETED" ? <CheckCircle2 className="mt-0.5 text-emerald-600" size={19} /> : <Circle className="mt-0.5 text-slate-400" size={19} />}
                <div className="min-w-0 flex-1"><p className="font-semibold">{item.title}</p>{item.description && <p className="mt-1 text-sm text-slate-500">{item.description}</p>}</div>
                {canUpdate && <button type="button" aria-label="Alt görevi düzenle" onClick={() => { setEditingId(item.id); setEditTitle(item.title); setEditDescription(item.description ?? ""); }} className="text-blue-600"><Pencil size={17} /></button>}
                <button type="button" aria-label="Alt görev geçmişi" onClick={() => { setHistoryId(historyId === item.id ? null : item.id); setShowAllHistory(false); }} className={`rounded p-1.5 ${historyId === item.id ? "bg-blue-50 text-blue-600" : "text-slate-500"}`}><History size={17} /></button>
                {canDelete && <button type="button" aria-label="Alt görevi sil" onClick={() => remove.mutate(item.id)} className="text-red-500"><Trash2 size={17} /></button>}
              </div>
              {editingId === item.id && (
                <form onSubmit={event => { event.preventDefault(); if (editTitle.trim()) update.mutate({ id: item.id, title: editTitle.trim(), description: editDescription.trim() }); }} className="mt-3 grid gap-2 border-t border-slate-100 pt-3">
                  <input value={editTitle} onChange={event => setEditTitle(event.target.value)} maxLength={200} required className={inputClass} />
                  <textarea value={editDescription} onChange={event => setEditDescription(event.target.value)} maxLength={1000} className={`${inputClass} min-h-16 py-2`} />
                  <div className="flex gap-2"><button disabled={!editTitle.trim() || update.isPending} className="rounded bg-blue-600 px-3 py-2 text-xs font-semibold text-white">Kaydet</button><button type="button" onClick={() => setEditingId(null)} className="rounded border border-slate-200 px-3 py-2 text-xs">Vazgeç</button></div>
                </form>
              )}
              <div className="mt-3 grid gap-3 sm:grid-cols-2">
                <div className="rounded-lg border border-slate-200 p-3">
                  <div className="flex items-center gap-2 text-xs font-semibold text-slate-600">
                    <span className="rounded bg-slate-100 px-2 py-1">{statusLabels[item.status]}</span>
                    {targetStatus && <><ArrowRight size={14} /><span>{statusLabels[targetStatus]}</span></>}
                  </div>
                  {canChangeStatus && (
                    <div className="mt-3 flex flex-wrap gap-2">
                      {targetStatus && (
                        <button type="button" disabled={status.isPending} title={requiresTicketInProgress ? "Önce ana ticket'ı işleme alın" : requiresAssignee ? "Önce alt görevi bir kullanıcıya atayın" : undefined} onClick={() => {
                          if (requiresTicketInProgress) {
                            setStatusNotice({ id: item.id, message: "Alt görevin durumunu değiştirmek için önce ana task'ı İşlemde durumuna almalısınız." });
                            return;
                          }
                          if (requiresAssignee) {
                            setStatusNotice({ id: item.id, message: "Alt görevi işleme almadan önce bir kullanıcıya atamalısınız." });
                            return;
                          }
                          setStatusNotice(null);
                          status.mutate({ id: item.id, value: targetStatus });
                        }} className={`flex items-center gap-1.5 rounded px-3 py-2 text-xs font-semibold disabled:cursor-not-allowed disabled:opacity-50 ${requiresTicketInProgress || requiresAssignee ? "border border-amber-300 bg-amber-50 text-amber-700" : "bg-blue-600 text-white"}`}>
                          {item.status === "TODO" ? <PlayCircle size={15} /> : item.status === "IN_PROGRESS" ? <CheckCircle2 size={15} /> : <RotateCcw size={15} />}
                          {nextActionLabel(item.status)}
                        </button>
                      )}
                      {(item.status === "TODO" || item.status === "IN_PROGRESS") && (
                        <button type="button" disabled={status.isPending} onClick={() => status.mutate({ id: item.id, value: "CANCELLED" })} className="flex items-center gap-1.5 rounded border border-red-200 px-3 py-2 text-xs font-semibold text-red-600 disabled:opacity-50">
                          <XCircle size={15} /> İptal et
                        </button>
                      )}
                    </div>
                  )}
                  {canChangeStatus && requiresTicketInProgress && <p className="mt-2 text-xs text-amber-600">Önce ana ticket&apos;ı işleme alın.</p>}
                  {canChangeStatus && !requiresTicketInProgress && requiresAssignee && <p className="mt-2 text-xs text-amber-600">Alt görevi başlatmadan önce bir sorumlu atayın.</p>}
                  {statusNotice?.id === item.id && <p role="alert" className="mt-2 rounded-md border border-amber-200 bg-amber-50 px-3 py-2 text-xs font-medium text-amber-800">{statusNotice.message}</p>}
                  {status.isError && status.variables?.id === item.id && <p className="mt-2 text-xs text-red-600">{getErrorMessage(status.error, "Alt görev durumu değiştirilemedi.")}</p>}
                </div>
                {canAssignSubtask ? (
                  <select value={item.assignedTo?.id ?? ""} disabled={!ticketSubtasksEditable || assign.isPending || unassign.isPending} onChange={event => event.target.value ? assign.mutate({ id: item.id, userId: event.target.value }) : unassign.mutate(item.id)} className={inputClass}>
                    <option value="">Atanmadı</option>
                    {users.map(user => <option key={user.id} value={user.id}>{user.name} {user.surname}</option>)}
                  </select>
                ) : <p className="self-center text-xs text-slate-500">Atanan: {item.assignedTo ? `${item.assignedTo.name} ${item.assignedTo.surname}` : "Atanmadı"}</p>}
              </div>
              {historyId === item.id && (
                <div className="mt-4 border-t border-slate-100 pt-4">
                  <h5 className="text-sm font-semibold text-slate-800">Alt görev geçmişi</h5>
                  {history.isLoading ? <p className="mt-3 text-xs text-slate-500">Geçmiş yükleniyor...</p> : history.data?.length ? (
                    <div className="mt-3 space-y-0">
                      {visibleHistory(history.data, showAllHistory).map((event, index, events) => (
                        <div key={event.id} className="relative flex gap-3 pb-4 last:pb-0">
                          {index < events.length - 1 && <span className="absolute left-[15px] top-8 h-[calc(100%-1rem)] w-px bg-slate-200" />}
                          <span className="relative z-10 grid size-8 shrink-0 place-items-center rounded-full bg-blue-50 text-blue-600"><Clock3 size={14} /></span>
                          <div className="min-w-0 pt-0.5">
                            <p className="text-xs font-semibold text-slate-800">{historyDescription(event)}</p>
                            <p className="mt-1 text-[11px] text-slate-500">{event.actor ? `${event.actor.name} ${event.actor.surname}` : "Sistem"} · {new Date(event.occurredAt).toLocaleString("tr-TR")}</p>
                            {showHistoryValues(event) && <p className="mt-1 rounded bg-slate-50 px-2 py-1 text-[11px] text-slate-600">{displayValue(event.oldValue)} → {displayValue(event.newValue)}</p>}
                          </div>
                        </div>
                      ))}
                      {history.data.length > 5 && <button type="button" onClick={() => setShowAllHistory(value => !value)} className="mt-3 flex items-center gap-1 text-xs font-semibold text-blue-600"><ChevronDown size={14} className={showAllHistory ? "rotate-180" : ""} />{showAllHistory ? "Son 5 hareketi göster" : `Tüm geçmişi göster (${history.data.length})`}</button>}
                    </div>
                  ) : <p className="mt-3 text-xs text-slate-500">Bu alt görev için geçmiş kaydı bulunamadı.</p>}
                </div>
              )}
            </div>
          );
        })}
        {!subtasks.isLoading && !subtasks.data?.length && <p className="rounded-lg bg-slate-50 p-4 text-sm text-slate-500">Henüz alt görev eklenmedi.</p>}
      </div>

      {!ticketSubtasksEditable && <p className="mt-4 rounded-lg border border-slate-200 bg-slate-50 p-3 text-sm text-slate-600">Çözülmüş veya kapatılmış ticket&apos;ların alt görevleri değiştirilemez.</p>}

      {canCreate && (
        <form onSubmit={event => { event.preventDefault(); if (title.trim()) create.mutate(); }} className="mt-5 border-t border-slate-100 pt-5">
          <h4 className="text-sm font-bold">Yeni alt görev</h4>
          <div className="mt-3 grid gap-3 sm:grid-cols-2">
            <input value={title} onChange={event => { createIdempotencyKey.current = newIdempotencyKey(); setTitle(event.target.value); }} maxLength={200} required placeholder="Alt görev başlığı" className={inputClass} />
            {canAssignSubtask && <select value={assigneeId} onChange={event => { createIdempotencyKey.current = newIdempotencyKey(); setAssigneeId(event.target.value); }} className={inputClass}><option value="">Ticket atanan kişisi</option>{users.map(user => <option key={user.id} value={user.id}>{user.name} {user.surname}</option>)}</select>}
          </div>
          <textarea value={description} onChange={event => { createIdempotencyKey.current = newIdempotencyKey(); setDescription(event.target.value); }} maxLength={1000} placeholder="Açıklama (isteğe bağlı)" className={`${inputClass} mt-3 min-h-20 py-3`} />
          <button disabled={!title.trim() || create.isPending} className="mt-3 flex items-center gap-2 rounded-lg bg-blue-600 px-4 py-2.5 text-sm font-semibold text-white disabled:opacity-50"><Plus size={16} />{create.isPending ? "Ekleniyor..." : "Alt görev ekle"}</button>
          {create.isError && <p className="mt-2 text-sm text-red-600">{getErrorMessage(create.error, "Alt görev eklenemedi.")}</p>}
        </form>
      )}
    </section>
  );
}

function nextStatus(current: SubtaskStatus): SubtaskStatus | null {
  return { TODO: "IN_PROGRESS", IN_PROGRESS: "COMPLETED", COMPLETED: "IN_PROGRESS", CANCELLED: "TODO" }[current] as SubtaskStatus;
}

function nextActionLabel(current: SubtaskStatus) {
  return { TODO: "İşleme al", IN_PROGRESS: "Tamamla", COMPLETED: "Yeniden aç", CANCELLED: "Yeniden aç" }[current];
}

function visibleHistory(events: SubtaskHistoryEvent[], showAll: boolean) {
  const newestFirst = [...events].reverse();
  return showAll ? newestFirst : newestFirst.slice(0, 5);
}

function historyDescription(event: SubtaskHistoryEvent) {
  const descriptions: Record<SubtaskHistoryEvent["eventType"], string> = {
    CREATED: "Alt görev oluşturuldu",
    UPDATED: "Alt görev bilgileri güncellendi",
    ASSIGNED: event.newValue ? `Alt görev ${event.newValue} kullanıcısına atandı` : "Alt görev atandı",
    UNASSIGNED: "Alt görev ataması kaldırıldı",
    STATUS_CHANGED: `Alt görev ${displayValue(event.newValue)} durumuna geçirildi`,
    COMPLETED: "Alt görev tamamlandı",
    REOPENED: "Alt görev yeniden açıldı",
    CANCELLED: "Alt görev iptal edildi",
    DELETED: "Alt görev silindi",
  };
  return descriptions[event.eventType];
}

function showHistoryValues(event: SubtaskHistoryEvent) {
  return ["UPDATED", "STATUS_CHANGED", "COMPLETED", "REOPENED", "CANCELLED"].includes(event.eventType)
    && (event.oldValue || event.newValue);
}

function displayValue(value: string | null) {
  if (!value) return "—";
  return statusLabels[value as SubtaskStatus] ?? value;
}
