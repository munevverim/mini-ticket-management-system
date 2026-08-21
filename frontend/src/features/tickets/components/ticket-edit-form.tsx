"use client";

import { useEffect, useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useRouter } from "next/navigation";
import { getTicket, getTicketCategories, updateTicket } from "../ticket-api";
import type { TicketPriority } from "../types";
import { EmptyState, inputClass } from "./ticket-ui";
import { hasPermission, useCurrentUser } from "@/features/users/current-user";
import { getErrorMessage } from "@/lib/api-client";

export function TicketEditForm({ id }: { id: string }) {
  const router = useRouter();
  const queryClient = useQueryClient();
  const ticket = useQuery({ queryKey: ["ticket", id], queryFn: () => getTicket(id) });
  const categories = useQuery({ queryKey: ["ticket-categories"], queryFn: getTicketCategories });
  const { data: user, isLoading: userLoading } = useCurrentUser();
  const [title, setTitle] = useState("");
  const [description, setDescription] = useState("");
  const [priority, setPriority] = useState<TicketPriority>("MEDIUM");
  const [categoryId, setCategoryId] = useState("");
  const [subcategoryId, setSubcategoryId] = useState("");
  const selectedCategory = categories.data?.find(item => item.id === Number(categoryId));

  useEffect(() => {
    if (!ticket.data) return;
    setTitle(ticket.data.title);
    setDescription(ticket.data.description);
    setPriority(ticket.data.priority);
    setCategoryId(String(ticket.data.category.id));
    setSubcategoryId(String(ticket.data.subcategory.id));
  }, [ticket.data]);

  const mutation = useMutation({
    mutationFn: () => updateTicket(id, { title, description, priority, categoryId: Number(categoryId), subcategoryId: Number(subcategoryId) }),
    onSuccess: data => {
      queryClient.setQueryData(["ticket", id], data);
      queryClient.invalidateQueries({ queryKey: ["tickets"] });
      queryClient.invalidateQueries({ queryKey: ["ticket-history", id] });
      router.push(`/tickets/${id}`);
    },
  });

  if (ticket.isLoading || userLoading || categories.isLoading) return <EmptyState>Talep yükleniyor...</EmptyState>;
  if (!ticket.data) return <EmptyState>Talep bulunamadı.</EmptyState>;
  const allowed = user && (hasPermission(user, "TICKET_UPDATE_ANY") || user.id === ticket.data.createdBy.id);
  if (!allowed) return <EmptyState>Bu talebi güncelleme yetkiniz yok.</EmptyState>;
  if (ticket.data.status === "CLOSED") return <EmptyState>Kapalı talepler güncellenemez.</EmptyState>;

  return <form onSubmit={event => { event.preventDefault(); mutation.mutate(); }} className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">
    <div className="space-y-5">
      <label className="block text-sm font-semibold">Başlık<input required maxLength={200} value={title} onChange={event => setTitle(event.target.value)} className={`${inputClass} mt-2`} /></label>
      <label className="block text-sm font-semibold">Açıklama<textarea required maxLength={10000} value={description} onChange={event => setDescription(event.target.value)} className={`${inputClass} mt-2 min-h-40 py-3`} /></label>
      <div className="grid gap-5 md:grid-cols-2">
        <label className="block text-sm font-semibold">Kategori<select required value={categoryId} onChange={event => { setCategoryId(event.target.value); setSubcategoryId(""); }} className={`${inputClass} mt-2`}><option value="">Kategori seçin</option>{categories.data?.map(category => <option key={category.id} value={category.id}>{category.name}</option>)}</select></label>
        <label className="block text-sm font-semibold">Alt Kategori<select required value={subcategoryId} disabled={!selectedCategory} onChange={event => setSubcategoryId(event.target.value)} className={`${inputClass} mt-2`}><option value="">Alt kategori seçin</option>{selectedCategory?.subcategories.map(item => <option key={item.id} value={item.id}>{item.name}</option>)}</select></label>
      </div>
      <label className="block text-sm font-semibold">Öncelik<select value={priority} onChange={event => setPriority(event.target.value as TicketPriority)} className={`${inputClass} mt-2`}><option value="LOW">Düşük</option><option value="MEDIUM">Orta</option><option value="HIGH">Yüksek</option><option value="CRITICAL">Kritik</option></select></label>
    </div>
    {mutation.isError && <p className="mt-5 rounded-lg bg-red-50 p-3 text-sm text-red-700">{getErrorMessage(mutation.error, "Talep güncellenemedi.")}</p>}
    <div className="mt-6 flex justify-end gap-3"><button type="button" onClick={() => router.back()} className="rounded-lg border border-slate-200 px-5 py-3 text-sm font-semibold">İptal</button><button disabled={mutation.isPending || !title.trim() || !description.trim() || !categoryId || !subcategoryId} className="rounded-lg bg-blue-600 px-5 py-3 text-sm font-semibold text-white disabled:opacity-50">{mutation.isPending ? "Kaydediliyor..." : "Değişiklikleri Kaydet"}</button></div>
  </form>;
}
