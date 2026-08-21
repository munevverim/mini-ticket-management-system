"use client";

import { useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { ShieldCheck } from "lucide-react";
import { getUsers, updateUserRole } from "@/features/tickets/ticket-api";
import { getRoles } from "@/features/roles/roles-api";
import { EmptyState } from "@/features/tickets/components/ticket-ui";
import type { User } from "@/features/tickets/types";
import { hasPermission, roleLabels, useCurrentUser } from "./current-user";
import { getErrorMessage } from "@/lib/api-client";

function UserCard({ user, roles, canManage, isCurrentUser }: { user: User; roles: { id: number; name: string }[]; canManage: boolean; isCurrentUser: boolean }) {
  const queryClient = useQueryClient();
  const [selectedRoleId, setSelectedRoleId] = useState(user.role.id);
  const mutation = useMutation({
    mutationFn: () => updateUserRole(user.id, selectedRoleId),
    onSuccess: (updatedUser) => {
      setSelectedRoleId(updatedUser.role.id);
      queryClient.invalidateQueries({ queryKey: ["users"] });
    },
  });

  return <article className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
    <div className="flex items-center gap-4">
      <span className="grid size-12 shrink-0 place-items-center rounded-full bg-blue-600 font-bold text-white">{user.name[0]}{user.surname[0]}</span>
      <div className="min-w-0">
        <h2 className="font-semibold">{user.name} {user.surname}</h2>
        <p className="truncate text-sm text-slate-500">{user.email}</p>
        <span className="mt-2 inline-block rounded bg-slate-100 px-2 py-1 text-xs font-semibold">{roleLabels[user.role.name] ?? user.role.name}</span>
      </div>
    </div>

    {canManage && <div className="mt-5 border-t border-slate-100 pt-4">
      <label className="text-xs font-semibold uppercase tracking-wide text-slate-500" htmlFor={`role-${user.id}`}>Kullanıcı rolü</label>
      <div className="mt-2 flex gap-2">
        <select id={`role-${user.id}`} value={selectedRoleId} disabled={isCurrentUser || mutation.isPending} onChange={(event) => setSelectedRoleId(Number(event.target.value))} className="min-w-0 flex-1 rounded-lg border border-slate-200 bg-white px-3 py-2 text-sm outline-none focus:border-blue-500 disabled:bg-slate-100">
          {roles.map((role) => <option key={role.id} value={role.id}>{roleLabels[role.name] ?? role.name}</option>)}
        </select>
        <button type="button" disabled={isCurrentUser || mutation.isPending || selectedRoleId === user.role.id} onClick={() => mutation.mutate()} className="rounded-lg bg-blue-600 px-4 py-2 text-sm font-semibold text-white disabled:cursor-not-allowed disabled:opacity-50">
          {mutation.isPending ? "Kaydediliyor..." : "Kaydet"}
        </button>
      </div>
      {isCurrentUser && <p className="mt-2 text-xs text-amber-700">Kendi rolünüzü değiştiremezsiniz.</p>}
      {mutation.isSuccess && <p className="mt-2 text-xs text-emerald-600">Rol başarıyla güncellendi.</p>}
      {mutation.isError && <p className="mt-2 text-xs text-red-600">{getErrorMessage(mutation.error, "Rol güncellenemedi. Yetkinizi ve bağlantınızı kontrol edin.")}</p>}
    </div>}
  </article>;
}

export function UserList() {
  const { data: currentUser, isLoading: isCurrentUserLoading } = useCurrentUser();
  const canViewUsers = hasPermission(currentUser, "USER_VIEW");
  const canManageRoles = hasPermission(currentUser, "USER_MANAGE_ROLE");
  const { data, isLoading } = useQuery({ queryKey: ["users"], queryFn: getUsers, enabled: canViewUsers });
  const { data: roles } = useQuery({ queryKey: ["roles"], queryFn: getRoles, enabled: canManageRoles });

  if (isCurrentUserLoading || (canViewUsers && isLoading)) return <EmptyState>Kullanıcılar yükleniyor...</EmptyState>;
  if (!canViewUsers) return <EmptyState>Bu alanı görüntüleme yetkiniz bulunmuyor.</EmptyState>;
  return <>
    {canManageRoles && <div className="mb-4 flex items-center gap-2 rounded-xl border border-blue-100 bg-blue-50 px-4 py-3 text-sm text-blue-800"><ShieldCheck size={18} /><span>Yönetici olarak kullanıcı rollerini buradan değiştirebilirsiniz.</span></div>}
    <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
      {data?.content.map((user) => <UserCard key={user.id} user={user} roles={roles ?? []} canManage={canManageRoles} isCurrentUser={currentUser?.id === user.id} />)}
    </div>
  </>;
}
