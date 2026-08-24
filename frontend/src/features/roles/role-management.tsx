"use client";

import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { Check, ChevronDown, ChevronRight, KeyRound, Plus, Search, ShieldCheck, Trash2, X } from "lucide-react";
import { useEffect, useMemo, useState, type FormEvent } from "react";
import { EmptyState, inputClass } from "@/features/tickets/components/ticket-ui";
import type { Permission } from "@/features/tickets/types";
import { hasPermission, useCurrentUser } from "@/features/users/current-user";
import { getErrorMessage } from "@/lib/api-client";
import { permissionGroups, permissionLabels } from "./permission-labels";
import { createRole, deleteRole, getRoles, updateRole, type Role } from "./roles-api";

const primaryButton = "inline-flex h-10 items-center justify-center gap-2 rounded-lg bg-blue-600 px-4 text-sm font-semibold text-white shadow-sm hover:bg-blue-700 disabled:cursor-not-allowed disabled:opacity-50";
const secondaryButton = "inline-flex h-10 items-center justify-center gap-2 rounded-lg border border-slate-200 bg-white px-4 text-sm font-semibold text-slate-700 hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-50";

function setsEqual(left: Set<Permission>, right: Set<Permission>) {
  return left.size === right.size && [...left].every(permission => right.has(permission));
}

function PermissionPicker({ selected, onChange }: { selected: Set<Permission>; onChange: (next: Set<Permission>) => void }) {
  const [search, setSearch] = useState("");
  const [expanded, setExpanded] = useState<Set<string>>(() => new Set(permissionGroups.map(group => group.label)));
  const normalizedSearch = search.trim().toLocaleLowerCase("tr-TR");
  const visibleGroups = useMemo(() => permissionGroups.map(group => ({
    ...group,
    permissions: group.permissions.filter(permission => permissionLabels[permission].toLocaleLowerCase("tr-TR").includes(normalizedSearch)),
  })).filter(group => group.permissions.length), [normalizedSearch]);

  const togglePermission = (permission: Permission) => {
    const next = new Set(selected);
    if (next.has(permission)) next.delete(permission);
    else next.add(permission);
    onChange(next);
  };
  const toggleGroup = (permissions: Permission[]) => {
    const next = new Set(selected);
    const allSelected = permissions.every(permission => next.has(permission));
    permissions.forEach(permission => allSelected ? next.delete(permission) : next.add(permission));
    onChange(next);
  };
  const toggleExpanded = (label: string) => {
    const next = new Set(expanded);
    if (next.has(label)) next.delete(label);
    else next.add(label);
    setExpanded(next);
  };

  return <div>
    <div className="relative">
      <Search size={17} className="pointer-events-none absolute left-3 top-1/2 -translate-y-1/2 text-slate-400" />
      <input value={search} onChange={event => setSearch(event.target.value)} placeholder="Yetki ara..." className={`${inputClass} pl-10`} />
    </div>
    <div className="mt-4 space-y-3">
      {visibleGroups.map(group => {
        const selectedCount = group.permissions.filter(permission => selected.has(permission)).length;
        const isOpen = !!normalizedSearch || expanded.has(group.label);
        return <section key={group.label} className="overflow-hidden rounded-xl border border-slate-200 bg-white">
          <div className="flex items-center gap-3 bg-slate-50/80 px-4 py-3">
            <button type="button" onClick={() => toggleExpanded(group.label)} className="flex min-w-0 flex-1 items-center gap-2 text-left" aria-expanded={isOpen}>
              {isOpen ? <ChevronDown size={17} className="shrink-0 text-slate-400" /> : <ChevronRight size={17} className="shrink-0 text-slate-400" />}
              <span className="truncate text-sm font-bold text-slate-800">{group.label}</span>
              <span className="rounded-full bg-white px-2 py-0.5 text-xs font-semibold text-slate-500 ring-1 ring-slate-200">{selectedCount}/{group.permissions.length}</span>
            </button>
            <button type="button" onClick={() => toggleGroup(group.permissions)} className="text-xs font-semibold text-blue-600 hover:text-blue-700">
              {selectedCount === group.permissions.length ? "Tümünü kaldır" : "Tümünü seç"}
            </button>
          </div>
          {isOpen && <div className="grid gap-1 p-3 sm:grid-cols-2">
            {group.permissions.map(permission => <label key={permission} className="flex cursor-pointer items-start gap-3 rounded-lg px-3 py-2.5 text-sm text-slate-700 hover:bg-blue-50/70">
              <input type="checkbox" checked={selected.has(permission)} onChange={() => togglePermission(permission)} className="mt-0.5 size-4 rounded border-slate-300 accent-blue-600" />
              <span>{permissionLabels[permission]}</span>
            </label>)}
          </div>}
        </section>;
      })}
      {!visibleGroups.length && <div className="rounded-xl border border-dashed border-slate-200 py-8 text-center text-sm text-slate-500">Aramanızla eşleşen bir yetki bulunamadı.</div>}
    </div>
  </div>;
}

function RoleList({ roles, selectedId, onSelect }: { roles: Role[]; selectedId: number | null; onSelect: (id: number) => void }) {
  return <aside className="rounded-2xl border border-slate-200 bg-white p-3 shadow-sm lg:sticky lg:top-24 lg:self-start">
    <div className="px-2 pb-3 pt-1"><p className="text-xs font-bold uppercase tracking-wider text-slate-400">Tanımlı roller</p><p className="mt-1 text-sm text-slate-500">{roles.length} rol bulunuyor</p></div>
    <div className="space-y-1.5">{roles.map(role => {
      const active = role.id === selectedId;
      return <button key={role.id} type="button" onClick={() => onSelect(role.id)} className={`w-full rounded-xl border px-3.5 py-3 text-left ${active ? "border-blue-200 bg-blue-50 shadow-sm" : "border-transparent hover:border-slate-200 hover:bg-slate-50"}`}>
        <div className="flex items-center justify-between gap-2"><span className={`truncate text-sm font-bold ${active ? "text-blue-800" : "text-slate-800"}`}>{role.name}</span>{active && <Check size={16} className="shrink-0 text-blue-600" />}</div>
        <p className="mt-1 line-clamp-1 text-xs text-slate-500">{role.description || "Açıklama bulunmuyor"}</p>
        <div className="mt-2 flex flex-wrap gap-1.5">
          <span className="rounded-full bg-white px-2 py-0.5 text-[11px] font-semibold text-slate-500 ring-1 ring-slate-200">{role.permissions.length} yetki</span>
          {role.isDefault && <span className="rounded-full bg-slate-700 px-2 py-0.5 text-[11px] font-semibold text-white">Varsayılan</span>}
        </div>
      </button>;
    })}</div>
  </aside>;
}

function DeleteRoleDialog({ role, pending, error, onCancel, onConfirm }: { role: Role; pending: boolean; error: string | null; onCancel: () => void; onConfirm: () => void }) {
  return <div className="fixed inset-0 z-50 grid place-items-center bg-slate-950/45 p-4 backdrop-blur-sm" role="presentation" onMouseDown={onCancel}>
    <div className="w-full max-w-md rounded-2xl border border-slate-200 bg-white p-6 shadow-2xl" role="alertdialog" aria-modal="true" onMouseDown={event => event.stopPropagation()}>
      <span className="grid size-11 place-items-center rounded-full bg-red-50 text-red-600"><Trash2 size={20} /></span>
      <h3 className="mt-4 text-lg font-bold text-slate-900">Rol silinsin mi?</h3>
      <p className="mt-2 text-sm leading-6 text-slate-600"><strong>{role.name}</strong> rolü kalıcı olarak silinecek. Bu işlem geri alınamaz.</p>
      {error && <p className="mt-3 rounded-lg bg-red-50 px-3 py-2 text-sm text-red-700">{error}</p>}
      <div className="mt-6 flex justify-end gap-2">
        <button type="button" onClick={onCancel} disabled={pending} className={secondaryButton}>İptal</button>
        <button type="button" onClick={onConfirm} disabled={pending} className="inline-flex h-10 items-center rounded-lg bg-red-600 px-4 text-sm font-semibold text-white hover:bg-red-700 disabled:opacity-50">{pending ? "Siliniyor..." : "Rolü sil"}</button>
      </div>
    </div>
  </div>;
}

function RoleEditor({ role, onDeleted }: { role: Role; onDeleted: () => void }) {
  const queryClient = useQueryClient();
  const [name, setName] = useState(role.name);
  const [description, setDescription] = useState(role.description ?? "");
  const [permissions, setPermissions] = useState<Set<Permission>>(() => new Set(role.permissions));
  const [confirmDelete, setConfirmDelete] = useState(false);
  const dirty = name.trim() !== role.name || description.trim() !== (role.description ?? "") || !setsEqual(permissions, new Set(role.permissions));
  const reset = () => { setName(role.name); setDescription(role.description ?? ""); setPermissions(new Set(role.permissions)); };
  const update = useMutation({
    mutationFn: () => updateRole(role.id, { name: name.trim(), description: description.trim(), permissions: [...permissions] }),
    onSuccess: async () => { await queryClient.invalidateQueries({ queryKey: ["roles"] }); },
  });
  const remove = useMutation({
    mutationFn: () => deleteRole(role.id),
    onSuccess: async () => { setConfirmDelete(false); onDeleted(); await queryClient.invalidateQueries({ queryKey: ["roles"] }); },
  });

  return <article className="overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-sm">
    <div className="border-b border-slate-100 px-5 py-5 sm:px-6">
      <div className="flex flex-col justify-between gap-4 sm:flex-row sm:items-start">
        <div className="flex items-start gap-3">
          <span className="grid size-11 shrink-0 place-items-center rounded-xl bg-blue-50 text-blue-700"><ShieldCheck size={21} /></span>
          <div><div className="flex flex-wrap items-center gap-2"><h2 className="text-lg font-bold text-slate-900">{role.name}</h2>
            {role.isDefault && <span className="rounded-full bg-slate-100 px-2.5 py-1 text-xs font-semibold text-slate-600">Varsayılan rol</span>}
            {dirty && <span className="flex items-center gap-1.5 rounded-full bg-amber-50 px-2.5 py-1 text-xs font-semibold text-amber-700"><span className="size-1.5 rounded-full bg-amber-500" /> Değiştirildi</span>}
          </div><p className="mt-1 text-sm text-slate-500">Rol bilgilerini ve erişebileceği uygulama yetkilerini yönetin.</p></div>
        </div>
        <button type="button" onClick={() => setConfirmDelete(true)} disabled={role.isDefault} title={role.isDefault ? "Varsayılan rol silinemez" : "Rolü sil"} className="inline-flex h-9 items-center gap-2 self-start rounded-lg px-3 text-sm font-semibold text-slate-500 hover:bg-red-50 hover:text-red-600 disabled:cursor-not-allowed disabled:opacity-40"><Trash2 size={17} /> Sil</button>
      </div>
    </div>
    <div className="space-y-6 p-5 sm:p-6">
      <div className="grid gap-4 sm:grid-cols-2">
        <label><span className="mb-2 block text-sm font-semibold text-slate-700">Rol adı</span><input value={name} onChange={event => setName(event.target.value)} maxLength={50} className={inputClass} /></label>
        <label><span className="mb-2 block text-sm font-semibold text-slate-700">Açıklama</span><input value={description} onChange={event => setDescription(event.target.value)} placeholder="Rolün kullanım amacını yazın" maxLength={200} className={inputClass} /></label>
      </div>
      <div><div className="mb-3"><h3 className="font-bold text-slate-900">Yetkiler</h3><p className="mt-0.5 text-sm text-slate-500">Bu rol için {permissions.size} yetki seçildi.</p></div><PermissionPicker selected={permissions} onChange={setPermissions} /></div>
    </div>
    <div className="sticky bottom-0 flex flex-col gap-3 border-t border-slate-200 bg-white/95 px-5 py-4 backdrop-blur sm:flex-row sm:items-center sm:justify-between sm:px-6">
      <div className="min-h-5 text-sm">
        {update.isSuccess && !dirty && <span className="font-medium text-emerald-600">Rol başarıyla güncellendi.</span>}
        {update.isError && <span className="text-red-600">{getErrorMessage(update.error, "Rol güncellenemedi.")}</span>}
        {!update.isError && dirty && <span className="text-amber-700">Kaydedilmemiş değişiklikleriniz var.</span>}
      </div>
      <div className="flex gap-2"><button type="button" onClick={reset} disabled={!dirty || update.isPending} className={secondaryButton}>Değişiklikleri iptal et</button><button type="button" onClick={() => update.mutate()} disabled={!dirty || !name.trim() || update.isPending} className={primaryButton}>{update.isPending ? "Kaydediliyor..." : "Rolü kaydet"}</button></div>
    </div>
    {confirmDelete && <DeleteRoleDialog role={role} pending={remove.isPending} error={remove.isError ? getErrorMessage(remove.error, "Rol silinemedi. Rol kullanıcılara atanmış olabilir.") : null} onCancel={() => !remove.isPending && setConfirmDelete(false)} onConfirm={() => remove.mutate()} />}
  </article>;
}

function CreateRoleDrawer({ open, onClose, onCreated }: { open: boolean; onClose: () => void; onCreated: (role: Role) => void }) {
  const queryClient = useQueryClient();
  const [name, setName] = useState("");
  const [description, setDescription] = useState("");
  const [permissions, setPermissions] = useState<Set<Permission>>(new Set());
  const resetAndClose = () => { setName(""); setDescription(""); setPermissions(new Set()); onClose(); };
  const create = useMutation({
    mutationFn: () => createRole({ name: name.trim(), description: description.trim(), permissions: [...permissions] }),
    onSuccess: async role => { await queryClient.invalidateQueries({ queryKey: ["roles"] }); resetAndClose(); onCreated(role); },
  });
  useEffect(() => {
    if (!open) return;
    const handleEscape = (event: KeyboardEvent) => { if (event.key === "Escape") resetAndClose(); };
    document.addEventListener("keydown", handleEscape);
    return () => document.removeEventListener("keydown", handleEscape);
  });
  if (!open) return null;

  return <div className="fixed inset-0 z-50 bg-slate-950/35 backdrop-blur-sm" role="presentation" onMouseDown={resetAndClose}>
    <aside role="dialog" aria-modal="true" aria-label="Yeni rol oluştur" className="ml-auto flex h-full w-full max-w-2xl flex-col bg-slate-50 shadow-2xl" onMouseDown={event => event.stopPropagation()}>
      <div className="flex items-center justify-between border-b border-slate-200 bg-white px-5 py-4 sm:px-6">
        <div className="flex items-center gap-3"><span className="grid size-10 place-items-center rounded-xl bg-blue-50 text-blue-700"><KeyRound size={20} /></span><div><h2 className="font-bold text-slate-900">Yeni rol oluştur</h2><p className="text-sm text-slate-500">Rol bilgilerini ve yetkilerini tanımlayın.</p></div></div>
        <button type="button" onClick={resetAndClose} className="rounded-lg p-2 text-slate-400 hover:bg-slate-100 hover:text-slate-700" aria-label="Kapat"><X size={20} /></button>
      </div>
      <form onSubmit={(event: FormEvent) => { event.preventDefault(); if (name.trim()) create.mutate(); }} className="flex min-h-0 flex-1 flex-col">
        <div className="flex-1 space-y-6 overflow-y-auto p-5 sm:p-6">
          <div className="grid gap-4 sm:grid-cols-2">
            <label><span className="mb-2 block text-sm font-semibold text-slate-700">Rol adı <b className="text-red-500">*</b></span><input autoFocus value={name} onChange={event => setName(event.target.value)} placeholder="Örn. SUPPORT_AGENT" maxLength={50} className={inputClass} /></label>
            <label><span className="mb-2 block text-sm font-semibold text-slate-700">Açıklama</span><input value={description} onChange={event => setDescription(event.target.value)} placeholder="Rolün kullanım amacı" maxLength={200} className={inputClass} /></label>
          </div>
          <div><div className="mb-3"><h3 className="font-bold text-slate-900">Yetkiler</h3><p className="mt-0.5 text-sm text-slate-500">Bu rolün erişebileceği işlemleri seçin.</p></div><PermissionPicker selected={permissions} onChange={setPermissions} /></div>
          {create.isError && <p className="rounded-lg bg-red-50 px-3 py-2 text-sm text-red-700">{getErrorMessage(create.error, "Rol oluşturulamadı.")}</p>}
        </div>
        <div className="flex justify-end gap-2 border-t border-slate-200 bg-white px-5 py-4 sm:px-6"><button type="button" onClick={resetAndClose} disabled={create.isPending} className={secondaryButton}>İptal</button><button disabled={create.isPending || !name.trim()} className={primaryButton}>{create.isPending ? "Oluşturuluyor..." : "Rol oluştur"}</button></div>
      </form>
    </aside>
  </div>;
}

export function RoleManagement() {
  const { data: currentUser, isLoading: userLoading } = useCurrentUser();
  const allowed = hasPermission(currentUser, "ROLE_MANAGE");
  const { data: roles = [], isLoading } = useQuery({ queryKey: ["roles"], queryFn: getRoles, enabled: allowed });
  const [selectedId, setSelectedId] = useState<number | null>(null);
  const [drawerOpen, setDrawerOpen] = useState(false);

  if (userLoading) return <EmptyState>Kullanıcı bilgileri yükleniyor...</EmptyState>;
  if (!allowed) return <EmptyState>Bu alanı görüntüleme yetkiniz bulunmuyor.</EmptyState>;
  if (isLoading) return <EmptyState>Roller yükleniyor...</EmptyState>;
  const selectedRole = roles.find(role => role.id === selectedId) ?? roles[0] ?? null;

  return <>
    <div className="mb-5 flex justify-end"><button type="button" onClick={() => setDrawerOpen(true)} className={primaryButton}><Plus size={18} /> Yeni rol oluştur</button></div>
    {roles.length ? <div className="grid items-start gap-5 lg:grid-cols-[280px_minmax(0,1fr)]"><RoleList roles={roles} selectedId={selectedRole?.id ?? null} onSelect={setSelectedId} />{selectedRole && <RoleEditor key={selectedRole.id} role={selectedRole} onDeleted={() => setSelectedId(null)} />}</div> : <EmptyState><div><KeyRound className="mx-auto mb-3 text-slate-400" /><p>Henüz bir rol oluşturulmamış.</p></div></EmptyState>}
    <CreateRoleDrawer open={drawerOpen} onClose={() => setDrawerOpen(false)} onCreated={role => setSelectedId(role.id)} />
  </>;
}
