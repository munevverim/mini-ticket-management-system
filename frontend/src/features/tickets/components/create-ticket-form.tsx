"use client";

import { useMutation, useQuery } from "@tanstack/react-query";
import { useRouter } from "next/navigation";
import { useState } from "react";
import { useCurrentUser } from "@/features/users/current-user";
import { createTicket, getUsers } from "../ticket-api";
import type { TicketPriority } from "../types";
import { Field, inputClass } from "./ticket-ui";

export function CreateTicketForm() {
  const router = useRouter();
  const { data: currentUser } = useCurrentUser();
  const canAssign = currentUser?.role === "MANAGER" || currentUser?.role === "ADMIN";
  const users = useQuery({ queryKey: ["users"], queryFn: getUsers, enabled: canAssign });
  const [form, setForm] = useState({ category: "Teknik Destek", subcategory: "Sunucu", title: "", description: "", priority: "HIGH" as TicketPriority, assigneeId: "" });
  const mutation = useMutation({
    mutationFn: () => createTicket({ title: form.title, description: form.description, priority: form.priority, assigneeId: form.assigneeId ? Number(form.assigneeId) : undefined }),
    onSuccess: ticket => router.push(`/tickets/${ticket.id}`),
  });
  const set = (key: keyof typeof form, value: string) => setForm(current => ({ ...current, [key]: value }));

  return <form onSubmit={event => { event.preventDefault(); mutation.mutate(); }} className="mt-5 rounded-xl border border-slate-200 bg-white p-5 shadow-sm md:p-6">
    <div className="grid gap-5 md:grid-cols-2">
      <Field label="Kategori" required><select value={form.category} onChange={event => set("category", event.target.value)} className={inputClass}><option>Teknik Destek</option><option>Yazılım</option><option>Donanım</option><option>Diğer</option></select></Field>
      <Field label="Alt Kategori" required><select value={form.subcategory} onChange={event => set("subcategory", event.target.value)} className={inputClass}><option>Sunucu</option><option>E-posta</option><option>Ağ</option><option>Uygulama</option></select></Field>
    </div>
    <div className={`mt-5 grid gap-5 ${canAssign ? "md:grid-cols-2" : ""}`}>
      <Field label="Öncelik" required><select value={form.priority} onChange={event => set("priority", event.target.value)} className={inputClass}><option value="LOW">Düşük</option><option value="MEDIUM">Orta</option><option value="HIGH">Yüksek</option><option value="CRITICAL">Kritik</option></select></Field>
      {canAssign && <Field label="Atanacak Kişi"><select value={form.assigneeId} onChange={event => set("assigneeId", event.target.value)} disabled={users.isLoading} className={inputClass}><option value="">Atanmadan oluştur</option>{users.data?.content.map(user => <option key={user.id} value={user.id}>{user.name} {user.surname}</option>)}</select><span className="mt-1 block text-xs text-slate-400">İsteğe bağlıdır. Seçilmezse ticket açık ve atanmamış oluşturulur.</span></Field>}
    </div>
    <div className="mt-5"><Field label="Konu" required><input required maxLength={200} value={form.title} onChange={event => set("title", event.target.value)} placeholder="Talebinizin konusunu yazın" className={inputClass} /></Field></div>
    <div className="mt-5"><Field label="Açıklama" required><textarea required maxLength={10000} value={form.description} onChange={event => set("description", event.target.value)} placeholder="Sorunu ayrıntılı biçimde açıklayın..." className={`${inputClass} min-h-40 resize-y py-3`} /><span className="mt-1 block text-right text-xs text-slate-400">{form.description.length}/10000</span></Field></div>
    {mutation.isError && <p className="mt-4 rounded-lg bg-red-50 p-3 text-sm text-red-700">Talep oluşturulamadı. Alanları, atama yetkinizi ve seçilen kullanıcıyı kontrol edin.</p>}
    <div className="mt-6 flex justify-end gap-3"><button type="button" onClick={() => router.back()} className="h-11 rounded-lg border border-slate-200 px-6 text-sm font-semibold text-slate-700 hover:bg-slate-50">İptal</button><button disabled={mutation.isPending} className="h-11 rounded-lg bg-blue-600 px-7 text-sm font-semibold text-white hover:bg-blue-700 disabled:opacity-60">{mutation.isPending ? "Kaydediliyor..." : "Kaydet"}</button></div>
  </form>;
}
