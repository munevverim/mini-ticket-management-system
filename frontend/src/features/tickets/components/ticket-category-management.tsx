"use client";

import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { FolderPlus, Plus, Tags } from "lucide-react";
import { useState, type FormEvent, type ReactNode } from "react";
import { hasPermission, useCurrentUser } from "@/features/users/current-user";
import { createTicketCategory, createTicketSubcategory, getTicketCategories } from "../ticket-api";
import { EmptyState, inputClass } from "./ticket-ui";
import { getErrorMessage } from "@/lib/api-client";

type FormState = { code: string; name: string; sortOrder: number };
const emptyForm: FormState = { code: "", name: "", sortOrder: 0 };

export function TicketCategoryManagement() {
  const queryClient = useQueryClient();
  const { data: currentUser, isLoading: userLoading } = useCurrentUser();
  const [categoryForm, setCategoryForm] = useState<FormState>(emptyForm);
  const [subcategoryForm, setSubcategoryForm] = useState<FormState>(emptyForm);
  const [selectedCategoryId, setSelectedCategoryId] = useState<number | "">("");
  const canManageCategories = hasPermission(currentUser, "TICKET_CATEGORY_MANAGE");
  const categories = useQuery({ queryKey: ["ticket-categories"], queryFn: getTicketCategories, enabled: canManageCategories });
  const createCategory = useMutation({
    mutationFn: createTicketCategory,
    onSuccess: async () => { setCategoryForm(emptyForm); await queryClient.invalidateQueries({ queryKey: ["ticket-categories"] }); },
  });
  const createSubcategory = useMutation({
    mutationFn: () => createTicketSubcategory(Number(selectedCategoryId), subcategoryForm),
    onSuccess: async () => { setSubcategoryForm(emptyForm); await queryClient.invalidateQueries({ queryKey: ["ticket-categories"] }); },
  });

  if (userLoading) return <EmptyState>Kullanıcı bilgileri yükleniyor...</EmptyState>;
  if (!canManageCategories) return <EmptyState>Bu sayfayı yönetme yetkiniz bulunmuyor.</EmptyState>;

  return <div className="grid gap-5 xl:grid-cols-[minmax(0,1fr)_380px]">
    <section className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">
      <div className="flex items-center gap-3"><span className="grid size-10 place-items-center rounded-lg bg-blue-50 text-blue-700"><Tags size={20}/></span><div><h2 className="font-bold text-slate-900">Kategori kataloğu</h2><p className="text-sm text-slate-500">Talep oluşturma ekranında kullanılacak aktif seçenekler</p></div></div>
      {categories.isLoading ? <p className="py-10 text-center text-sm text-slate-400">Kategoriler yükleniyor...</p> : categories.data?.length ? <div className="mt-6 space-y-4">{categories.data.map(category => <div key={category.id} className="rounded-xl border border-slate-200 p-4"><div className="flex items-center justify-between gap-3"><div><h3 className="font-semibold text-slate-800">{category.name}</h3><p className="text-xs font-medium text-slate-400">{category.code}</p></div><span className="rounded-full bg-slate-100 px-3 py-1 text-xs text-slate-600">{category.subcategories.length} alt kategori</span></div><div className="mt-3 flex flex-wrap gap-2">{category.subcategories.length ? category.subcategories.map(item => <span key={item.id} className="rounded-lg bg-blue-50 px-3 py-2 text-sm text-blue-700">{item.name} <span className="text-xs text-blue-400">({item.code})</span></span>) : <span className="text-sm text-slate-400">Henüz alt kategori yok.</span>}</div></div>)}</div> : <p className="py-10 text-center text-sm text-slate-400">Henüz kategori bulunmuyor.</p>}
    </section>
    <div className="space-y-5">
      <CatalogForm title="Kategori ekle" icon={<FolderPlus size={18}/>} value={categoryForm} onChange={setCategoryForm} pending={createCategory.isPending} error={createCategory.error} onSubmit={event => { event.preventDefault(); createCategory.mutate(categoryForm); }}/>
      <CatalogForm title="Alt kategori ekle" icon={<Plus size={18}/>} value={subcategoryForm} onChange={setSubcategoryForm} pending={createSubcategory.isPending} error={createSubcategory.error} disabled={!selectedCategoryId} beforeFields={<label className="text-sm font-semibold text-slate-700">Üst kategori<select required value={selectedCategoryId} onChange={event => setSelectedCategoryId(event.target.value ? Number(event.target.value) : "")} className={`${inputClass} mt-2`}><option value="">Kategori seçin</option>{categories.data?.map(category => <option key={category.id} value={category.id}>{category.name}</option>)}</select></label>} onSubmit={event => { event.preventDefault(); if (selectedCategoryId) createSubcategory.mutate(); }}/>
    </div>
  </div>;
}

function CatalogForm({ title, icon, value, onChange, onSubmit, pending, error, disabled, beforeFields }: { title: string; icon: ReactNode; value: FormState; onChange: (value: FormState) => void; onSubmit: (event: FormEvent<HTMLFormElement>) => void; pending: boolean; error: unknown; disabled?: boolean; beforeFields?: ReactNode }) {
  return <form onSubmit={onSubmit} className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm"><h2 className="flex items-center gap-2 font-bold text-slate-900">{icon}{title}</h2><div className="mt-5 space-y-4">{beforeFields}<label className="block text-sm font-semibold text-slate-700">Kod<input required maxLength={50} pattern="[A-Za-z0-9_-]+" placeholder="Örn. NETWORK" value={value.code} onChange={event => onChange({ ...value, code: event.target.value.toUpperCase() })} className={`${inputClass} mt-2`}/></label><label className="block text-sm font-semibold text-slate-700">Ad<input required maxLength={100} placeholder="Örn. Ağ Problemi" value={value.name} onChange={event => onChange({ ...value, name: event.target.value })} className={`${inputClass} mt-2`}/></label><label className="block text-sm font-semibold text-slate-700">Sıra<input required type="number" min={0} value={value.sortOrder} onChange={event => onChange({ ...value, sortOrder: Number(event.target.value) })} className={`${inputClass} mt-2`}/></label></div>{error ? <p className="mt-3 text-sm text-red-600">{getErrorMessage(error, "Kayıt eklenemedi. Kod veya ad daha önce kullanılmış olabilir.")}</p> : null}<button disabled={disabled || pending} className="mt-5 w-full rounded-lg bg-blue-600 px-4 py-3 text-sm font-semibold text-white disabled:opacity-50">{pending ? "Ekleniyor..." : "Ekle"}</button></form>;
}
