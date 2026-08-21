"use client";

import { useMutation, useQuery } from "@tanstack/react-query";
import { useRouter } from "next/navigation";
import { useRef, useState } from "react";
import { useCurrentUser } from "@/features/users/current-user";
import { createTicket, getTicketCategories, getUsers, newIdempotencyKey } from "../ticket-api";
import type { TicketPriority } from "../types";
import { Field, inputClass, UserMultiSelect } from "./ticket-ui";
import { getErrorMessage } from "@/lib/api-client";

export function CreateTicketForm() {
  const router = useRouter();
  const { data: currentUser } = useCurrentUser();
  const canAssign = currentUser?.role === "MANAGER" || currentUser?.role === "ADMIN";
  const users = useQuery({ queryKey: ["users"], queryFn: getUsers, enabled: canAssign });
  const categories = useQuery({ queryKey: ["ticket-categories"], queryFn: getTicketCategories });
  const [form, setForm] = useState({ categoryId: "", subcategoryId: "", title: "", description: "", priority: "MEDIUM" as TicketPriority, assigneeIds: [] as string[] });
  const idempotencyKey = useRef(newIdempotencyKey());
  const selectedCategory = categories.data?.find(item => item.id === Number(form.categoryId));
  const mutation = useMutation({
    mutationFn: () => createTicket({
      title: form.title,
      description: form.description,
      priority: form.priority,
      categoryId: Number(form.categoryId),
      subcategoryId: Number(form.subcategoryId),
      assigneeIds: form.assigneeIds.length ? form.assigneeIds : undefined,
    }, idempotencyKey.current),
    onSuccess: ticket => router.push(`/tickets/${ticket.id}`),
  });
  const set = (key: keyof typeof form, value: string) => { idempotencyKey.current = newIdempotencyKey(); setForm(current => ({ ...current, [key]: value })); };

  return <form onSubmit={event => { event.preventDefault(); mutation.mutate(); }} className="mt-5 rounded-xl border border-slate-200 bg-white p-5 shadow-sm md:p-6">
    <div className="grid gap-5 md:grid-cols-2">
      <Field label="Kategori" required>
        <select required value={form.categoryId} disabled={categories.isLoading} onChange={event => { idempotencyKey.current = newIdempotencyKey(); setForm(current => ({ ...current, categoryId: event.target.value, subcategoryId: "" })); }} className={inputClass}>
          <option value="" disabled>Kategori seçin</option>
          {categories.data?.map(category => <option key={category.id} value={category.id}>{category.name}</option>)}
        </select>
      </Field>
      <Field label="Alt Kategori" required>
        <select required value={form.subcategoryId} disabled={!selectedCategory} onChange={event => set("subcategoryId", event.target.value)} className={inputClass}>
          <option value="" disabled>Alt kategori seçin</option>
          {selectedCategory?.subcategories.map(item => <option key={item.id} value={item.id}>{item.name}</option>)}
        </select>
      </Field>
    </div>
    <div className={`mt-5 grid gap-5 ${canAssign ? "md:grid-cols-2" : ""}`}>
      <Field label="Öncelik" required><select value={form.priority} onChange={event => set("priority", event.target.value)} className={inputClass}><option value="LOW">Düşük</option><option value="MEDIUM">Orta</option><option value="HIGH">Yüksek</option><option value="CRITICAL">Kritik</option></select></Field>
      {canAssign && <Field label="Atanacak Kişiler"><UserMultiSelect users={users.data?.content ?? []} selected={form.assigneeIds} disabled={users.isLoading} onChange={assigneeIds => { idempotencyKey.current = newIdempotencyKey(); setForm(current => ({ ...current, assigneeIds })); }} /><span className="mt-1 block text-xs text-slate-400">İsteğe bağlıdır. Seçilmezse ticket açık ve atanmamış oluşturulur.</span></Field>}
    </div>
    <div className="mt-5"><Field label="Konu" required><input required maxLength={200} value={form.title} onChange={event => set("title", event.target.value)} placeholder="Talebinizin konusunu yazın" className={inputClass} /></Field></div>
    <div className="mt-5"><Field label="Açıklama" required><textarea required maxLength={10000} value={form.description} onChange={event => set("description", event.target.value)} placeholder="Sorunu ayrıntılı biçimde açıklayın..." className={`${inputClass} min-h-40 resize-y py-3`} /><span className="mt-1 block text-right text-xs text-slate-400">{form.description.length}/10000</span></Field></div>
    {mutation.isError && <p className="mt-4 rounded-lg bg-red-50 p-3 text-sm text-red-700">{getErrorMessage(mutation.error, "Talep oluşturulamadı. Alanları, kategori seçimini ve atama yetkinizi kontrol edin.")}</p>}
    <div className="mt-6 flex justify-end gap-3"><button type="button" onClick={() => router.back()} className="h-11 rounded-lg border border-slate-200 px-6 text-sm font-semibold text-slate-700 hover:bg-slate-50">İptal</button><button disabled={mutation.isPending || !form.categoryId || !form.subcategoryId} className="h-11 rounded-lg bg-blue-600 px-7 text-sm font-semibold text-white hover:bg-blue-700 disabled:opacity-60">{mutation.isPending ? "Kaydediliyor..." : "Kaydet"}</button></div>
  </form>;
}
