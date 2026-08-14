"use client";

import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { Send, UserRound } from "lucide-react";
import { useState } from "react";
import { useCurrentUser } from "@/features/users/current-user";
import { assignTicket, createComment, getComments, getTicket, getUsers } from "../ticket-api";
import { EmptyState, inputClass, PriorityBadge, StatusBadge } from "./ticket-ui";

export function TicketDetail({ id }: { id: number }) {
  const queryClient = useQueryClient();
  const [message, setMessage] = useState("");
  const [tab, setTab] = useState<"detail" | "comments">("detail");
  const { data: currentUser } = useCurrentUser();
  const canAssign = currentUser?.role === "ADMIN" || currentUser?.role === "MANAGER";
  const ticket = useQuery({ queryKey: ["ticket", id], queryFn: () => getTicket(id) });
  const canViewComments = !!currentUser && !!ticket.data && (canAssign || currentUser.id === ticket.data.createdBy.id || currentUser.id === ticket.data.assignedTo?.id);
  const comments = useQuery({ queryKey: ["comments", id], queryFn: () => getComments(id), enabled: canViewComments });
  const users = useQuery({ queryKey: ["users"], queryFn: getUsers, enabled: canAssign });
  const addComment = useMutation({ mutationFn: () => createComment(id, message), onSuccess: () => { setMessage(""); queryClient.invalidateQueries({ queryKey: ["comments", id] }); } });
  const assign = useMutation({ mutationFn: (userId: number) => assignTicket(id, userId), onSuccess: () => queryClient.invalidateQueries({ queryKey: ["ticket", id] }) });

  if (ticket.isLoading) return <EmptyState>Talep yükleniyor...</EmptyState>;
  if (!ticket.data) return <EmptyState>Talep bulunamadı.</EmptyState>;
  const currentTicket = ticket.data;

  return <>
    <div className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">
      <div className="flex items-center gap-2"><span className="rounded bg-blue-50 px-2 py-1 text-xs font-bold text-blue-700">TAL-{currentTicket.id}</span><StatusBadge status={currentTicket.status} /></div>
      <h2 className="mt-4 text-xl font-bold">{currentTicket.title}</h2><p className="mt-2 text-sm text-slate-600">{currentTicket.description}</p>
      <div className="mt-6 grid gap-5 border-t border-slate-100 pt-5 sm:grid-cols-2 xl:grid-cols-5"><Info label="Oluşturan" value={`${currentTicket.createdBy.name} ${currentTicket.createdBy.surname}`} /><Info label="Atanan" value={currentTicket.assignedTo ? `${currentTicket.assignedTo.name} ${currentTicket.assignedTo.surname}` : "Atanmadı"} /><Info label="Öncelik" value={<PriorityBadge priority={currentTicket.priority} />} /><Info label="Oluşturma" value={formatDate(currentTicket.createdAt)} /><Info label="Son Güncelleme" value={formatDate(currentTicket.updatedAt)} /></div>
    </div>
    <div className="mt-5 rounded-xl border border-slate-200 bg-white shadow-sm">
      <div className="flex border-b border-slate-200 px-5"><Tab active={tab === "detail"} onClick={() => setTab("detail")}>Detaylar</Tab>{canViewComments && <Tab active={tab === "comments"} onClick={() => setTab("comments")}>Yorumlar ({comments.data?.totalElements ?? 0})</Tab>}</div>
      {tab === "detail" ? <div className="grid gap-7 p-5 lg:grid-cols-2"><div className="space-y-5"><Info label="Durum" value={<StatusBadge status={currentTicket.status} />} /><Info label="Öncelik" value={<PriorityBadge priority={currentTicket.priority} />} />{canAssign ? <div><p className="mb-2 text-xs text-slate-400">Atanacak Kişi</p><select value={currentTicket.assignedTo?.id ?? ""} disabled={currentTicket.status === "CLOSED" || assign.isPending} onChange={event => assign.mutate(Number(event.target.value))} className={inputClass}><option value="" disabled>Kişi seçin</option>{users.data?.content.map(user => <option key={user.id} value={user.id}>{user.name} {user.surname}</option>)}</select></div> : <div className="rounded-lg border border-amber-200 bg-amber-50 p-3 text-sm text-amber-700">Kişi atama yetkiniz yok. Yalnızca MANAGER veya ADMIN ticket atayabilir.</div>}</div><div><p className="text-xs text-slate-400">Açıklama</p><p className="mt-2 text-sm leading-6 text-slate-700">{currentTicket.description}</p></div></div> : <div className="p-5">
        <div className="space-y-3">{comments.isLoading ? <p className="py-6 text-center text-sm text-slate-400">Yorumlar yükleniyor...</p> : comments.data?.content.length ? comments.data.content.map(comment => <div key={comment.id} className="rounded-lg border border-slate-200 p-4"><div className="flex items-center gap-3"><span className="grid size-9 place-items-center rounded-full bg-slate-900 text-white"><UserRound size={17} /></span><div><b className="text-sm">{comment.user.name} {comment.user.surname}</b><p className="text-xs text-slate-400">{formatDate(comment.createdAt)}</p></div></div><p className="mt-3 text-sm">{comment.message}</p></div>) : <p className="py-6 text-center text-sm text-slate-400">Henüz yorum eklenmemiş.</p>}</div>
        {currentTicket.status === "CLOSED" ? <p className="mt-6 rounded-lg border border-slate-200 bg-slate-50 p-3 text-sm text-slate-600">Kapalı taleplere yeni yorum eklenemez.</p> : <form onSubmit={event => { event.preventDefault(); if (message.trim()) addComment.mutate(); }} className="mt-6"><textarea required value={message} onChange={event => setMessage(event.target.value)} maxLength={2000} placeholder="Yorumunuzu yazın..." className={`${inputClass} min-h-28 py-3`} /><div className="mt-3 flex items-center justify-between"><span className="text-xs text-slate-400">{message.length}/2000</span><button disabled={!message.trim() || addComment.isPending} className="flex items-center gap-2 rounded-lg bg-blue-600 px-5 py-3 text-sm font-semibold text-white disabled:opacity-50"><Send size={16} />{addComment.isPending ? "Gönderiliyor..." : "Gönder"}</button></div>{addComment.isError && <p className="mt-3 text-sm text-red-600">Yorum eklenemedi. Yetkinizi ve ticket durumunu kontrol edin.</p>}</form>}
      </div>}
    </div>
  </>;
}

function Info({ label, value }: { label: string; value: React.ReactNode }) { return <div><p className="text-xs text-slate-400">{label}</p><div className="mt-1 text-sm font-semibold text-slate-700">{value}</div></div>; }
function Tab({ active, onClick, children }: { active: boolean; onClick: () => void; children: React.ReactNode }) { return <button onClick={onClick} className={`border-b-2 px-4 py-4 text-sm font-semibold ${active ? "border-blue-600 text-blue-600" : "border-transparent text-slate-500"}`}>{children}</button>; }
function formatDate(value: string) { return new Intl.DateTimeFormat("tr-TR", { dateStyle: "short", timeStyle: "short" }).format(new Date(value)); }
