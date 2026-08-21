"use client";

import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { KeyRound, Trash2 } from "lucide-react";
import { useState, type FormEvent } from "react";
import { hasPermission, useCurrentUser } from "@/features/users/current-user";
import { EmptyState, inputClass } from "@/features/tickets/components/ticket-ui";
import type { Permission } from "@/features/tickets/types";
import { getErrorMessage } from "@/lib/api-client";
import { createRole, deleteRole, getRoles, updateRole, type Role } from "./roles-api";
import { permissionGroups, permissionLabels } from "./permission-labels";

function PermissionPicker({ selected, onChange }: { selected: Set<Permission>; onChange: (next: Set<Permission>) => void }) {
  const toggle = (permission: Permission) => {
    const next = new Set(selected);
    next.has(permission) ? next.delete(permission) : next.add(permission);
    onChange(next);
  };
  return <div className="mt-2 grid gap-3 sm:grid-cols-2">
    {permissionGroups.map(group => <div key={group.label}>
      <p className="text-xs font-semibold uppercase tracking-wide text-slate-500">{group.label}</p>
      <div className="mt-1.5 space-y-1">
        {group.permissions.map(permission => <label key={permission} className="flex items-center gap-2 text-sm text-slate-700">
          <input type="checkbox" checked={selected.has(permission)} onChange={() => toggle(permission)} />
          {permissionLabels[permission]}
        </label>)}
      </div>
    </div>)}
  </div>;
}

function CreateRolePanel() {
  const queryClient = useQueryClient();
  const [name, setName] = useState("");
  const [description, setDescription] = useState("");
  const [permissions, setPermissions] = useState<Set<Permission>>(new Set());
  const create = useMutation({
    mutationFn: () => createRole({ name: name.trim(), description: description.trim(), permissions: [...permissions] }),
    onSuccess: async () => {
      setName(""); setDescription(""); setPermissions(new Set());
      await queryClient.invalidateQueries({ queryKey: ["roles"] });
    },
  });

  return <section className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">
    <div className="flex items-center gap-3">
      <span className="grid size-10 place-items-center rounded-lg bg-blue-50 text-blue-700"><KeyRound size={20} /></span>
      <div><h2 className="font-bold text-slate-900">Yeni rol oluştur</h2><p className="text-sm text-slate-500">Bu role verilecek yetkileri seçin</p></div>
    </div>
    <form onSubmit={(event: FormEvent) => { event.preventDefault(); if (name.trim()) create.mutate(); }} className="mt-5 space-y-4">
      <div className="flex gap-2">
        <input value={name} onChange={event => setName(event.target.value)} placeholder="Rol adı" maxLength={50} className={`${inputClass} flex-1`} />
        <input value={description} onChange={event => setDescription(event.target.value)} placeholder="Açıklama (opsiyonel)" maxLength={200} className={`${inputClass} flex-1`} />
      </div>
      <PermissionPicker selected={permissions} onChange={setPermissions} />
      <div className="flex items-center gap-3">
        <button disabled={create.isPending || !name.trim()} className="rounded-lg bg-blue-600 px-5 py-2.5 text-sm font-semibold text-white disabled:opacity-50">{create.isPending ? "Oluşturuluyor..." : "Rol oluştur"}</button>
        {create.isError && <span className="text-sm text-red-600">{getErrorMessage(create.error, "Rol oluşturulamadı.")}</span>}
      </div>
    </form>
  </section>;
}

function RoleCard({ role }: { role: Role }) {
  const queryClient = useQueryClient();
  const [name, setName] = useState(role.name);
  const [description, setDescription] = useState(role.description ?? "");
  const [permissions, setPermissions] = useState<Set<Permission>>(new Set(role.permissions));

  const update = useMutation({
    mutationFn: () => updateRole(role.id, { name: name.trim(), description: description.trim(), permissions: [...permissions] }),
    onSuccess: async () => { await queryClient.invalidateQueries({ queryKey: ["roles"] }); },
  });
  const remove = useMutation({
    mutationFn: () => deleteRole(role.id),
    onSuccess: async () => { await queryClient.invalidateQueries({ queryKey: ["roles"] }); },
  });

  return <article className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
    <div className="flex flex-wrap items-start justify-between gap-2">
      <div className="flex-1 min-w-[200px]">
        <div className="flex items-center gap-2">
          <input value={name} onChange={event => setName(event.target.value)} maxLength={50} className={`${inputClass} h-9 max-w-xs`} />
          {role.isDefault && <span className="rounded-full bg-slate-100 px-2.5 py-1 text-xs font-semibold text-slate-600">Varsayılan</span>}
        </div>
        <input value={description} onChange={event => setDescription(event.target.value)} placeholder="Açıklama" maxLength={200} className={`${inputClass} mt-2 h-9`} />
      </div>
      <button
        type="button" onClick={() => remove.mutate()}
        disabled={remove.isPending || role.isDefault}
        title={role.isDefault ? "Varsayılan rol silinemez" : "Rolü sil"}
        className="rounded-lg p-2 text-slate-400 hover:bg-red-50 hover:text-red-600 disabled:cursor-not-allowed disabled:opacity-40"
      ><Trash2 size={18} /></button>
    </div>

    <PermissionPicker selected={permissions} onChange={setPermissions} />

    <div className="mt-4 flex items-center gap-3 border-t border-slate-100 pt-4">
      <button
        onClick={() => update.mutate()}
        disabled={update.isPending || !name.trim()}
        className="rounded-lg bg-slate-800 px-4 py-2 text-sm font-semibold text-white disabled:opacity-50"
      >{update.isPending ? "Kaydediliyor..." : "Kaydet"}</button>
      {update.isSuccess && <span className="text-xs text-emerald-600">Rol güncellendi.</span>}
      {update.isError && <span className="text-xs text-red-600">{getErrorMessage(update.error, "Rol güncellenemedi.")}</span>}
      {remove.isError && <span className="text-xs text-red-600">{getErrorMessage(remove.error, "Rol silinemedi.")}</span>}
    </div>
  </article>;
}

export function RoleManagement() {
  const { data: currentUser, isLoading: userLoading } = useCurrentUser();
  const allowed = hasPermission(currentUser, "ROLE_MANAGE");
  const { data: roles, isLoading } = useQuery({ queryKey: ["roles"], queryFn: getRoles, enabled: allowed });

  if (userLoading) return <EmptyState>Kullanıcı bilgileri yükleniyor...</EmptyState>;
  if (!allowed) return <EmptyState>Bu alanı görüntüleme yetkiniz bulunmuyor.</EmptyState>;
  if (isLoading) return <EmptyState>Roller yükleniyor...</EmptyState>;

  return <div className="space-y-5">
    <CreateRolePanel />
    <div className="grid gap-4 xl:grid-cols-2">
      {roles?.map(role => <RoleCard key={role.id} role={role} />)}
    </div>
  </div>;
}
