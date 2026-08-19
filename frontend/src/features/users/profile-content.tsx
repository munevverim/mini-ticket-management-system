"use client";

import { useState } from "react";
import { useMutation, useQueryClient } from "@tanstack/react-query";
import { AxiosError } from "axios";
import { apiClient } from "@/lib/api-client";
import { PasswordRequirements, isStrongPassword } from "@/features/auth/password-policy";
import { inputClass } from "@/features/tickets/components/ticket-ui";
import { initials, roleLabels, useCurrentUser } from "./current-user";
import type { User } from "@/features/tickets/types";

type ApiError = { message?: string };

export function ProfileContent() {
  const { data } = useCurrentUser();
  if (!data) return <div className="mt-5 rounded-xl border border-slate-200 bg-white p-6 text-sm text-slate-500 shadow-sm">Profil yükleniyor...</div>;
  return <ProfileForm key={data.id} user={data}/>;
}

function ProfileForm({ user }: { user: User }) {
  const queryClient = useQueryClient();
  const [name, setName] = useState(user.name);
  const [surname, setSurname] = useState(user.surname);
  const [currentPassword, setCurrentPassword] = useState("");
  const [newPassword, setNewPassword] = useState("");
  const [confirmPassword, setConfirmPassword] = useState("");

  const profileMutation = useMutation({
    mutationFn: async () => (await apiClient.patch<User>("/users/me", { name, surname })).data,
    onSuccess: user => queryClient.setQueryData(["current-user"], user),
  });

  const passwordMutation = useMutation({
    mutationFn: async () => {
      await apiClient.patch("/users/me/password", { currentPassword, newPassword });
    },
    onSuccess: () => {
      setCurrentPassword("");
      setNewPassword("");
      setConfirmPassword("");
    },
  });

  const passwordsMatch = newPassword === confirmPassword;
  const canChangePassword = Boolean(currentPassword) && isStrongPassword(newPassword) && passwordsMatch;
  const passwordError = passwordMutation.error instanceof AxiosError
    ? (passwordMutation.error.response?.data as ApiError | undefined)?.message
    : undefined;

  return <div className="mt-5 space-y-5">
    <section className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">
      <div className="flex items-center gap-4 border-b border-slate-100 pb-6">
        <span className="grid size-20 place-items-center rounded-full bg-[#061a31] text-2xl font-bold text-white">{initials(user)}</span>
        <div>
          <h2 className="font-bold">{`${user.name} ${user.surname}`}</h2>
          <p className="text-sm text-slate-500">{roleLabels[user.role] ?? user.role}</p>
        </div>
      </div>
      <form className="mt-6 grid gap-5 sm:grid-cols-2" onSubmit={event => { event.preventDefault(); profileMutation.mutate(); }}>
        <label className="text-sm font-semibold">Ad<input required maxLength={100} value={name} onChange={event => setName(event.target.value)} className={`${inputClass} mt-2`}/></label>
        <label className="text-sm font-semibold">Soyad<input required maxLength={100} value={surname} onChange={event => setSurname(event.target.value)} className={`${inputClass} mt-2`}/></label>
        <label className="text-sm font-semibold">E-posta<input readOnly value={user.email} className={`${inputClass} mt-2 bg-slate-50`}/></label>
        <label className="text-sm font-semibold">Rol<input readOnly value={roleLabels[user.role] ?? user.role} className={`${inputClass} mt-2 bg-slate-50`}/></label>
        <div className="flex items-center gap-3 sm:col-span-2">
          <button disabled={profileMutation.isPending || !name.trim() || !surname.trim()} className="rounded-lg bg-blue-600 px-6 py-3 font-semibold text-white disabled:opacity-50">{profileMutation.isPending ? "Kaydediliyor..." : "Profili Güncelle"}</button>
          {profileMutation.isSuccess && <span className="text-sm text-emerald-600">Profil güncellendi.</span>}
          {profileMutation.isError && <span className="text-sm text-red-600">Profil güncellenemedi.</span>}
        </div>
      </form>
    </section>

    <section className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">
      <h2 className="text-lg font-bold">Şifre Değiştir</h2>
      <p className="mt-1 text-sm text-slate-500">Güvenliğiniz için önce mevcut şifrenizi doğrulayın.</p>
      <form className="mt-5 space-y-4" onSubmit={event => { event.preventDefault(); if (canChangePassword) passwordMutation.mutate(); }}>
        <label className="block text-sm font-semibold">Mevcut şifre<input required type="password" autoComplete="current-password" value={currentPassword} onChange={event => setCurrentPassword(event.target.value)} className={`${inputClass} mt-2`}/></label>
        <label className="block text-sm font-semibold">Yeni şifre<input required type="password" autoComplete="new-password" value={newPassword} onChange={event => setNewPassword(event.target.value)} className={`${inputClass} mt-2`}/></label>
        <PasswordRequirements password={newPassword}/>
        <label className="block text-sm font-semibold">Yeni şifre tekrar<input required type="password" autoComplete="new-password" value={confirmPassword} onChange={event => setConfirmPassword(event.target.value)} className={`${inputClass} mt-2`}/></label>
        {confirmPassword && !passwordsMatch && <p className="text-sm text-red-600">Yeni şifreler eşleşmiyor.</p>}
        <div className="flex items-center gap-3">
          <button disabled={passwordMutation.isPending || !canChangePassword} className="rounded-lg bg-[#061a31] px-6 py-3 font-semibold text-white disabled:opacity-50">{passwordMutation.isPending ? "Değiştiriliyor..." : "Şifreyi Değiştir"}</button>
          {passwordMutation.isSuccess && <span className="text-sm text-emerald-600">Şifreniz değiştirildi.</span>}
          {passwordMutation.isError && <span className="text-sm text-red-600">{passwordError ?? "Şifre değiştirilemedi."}</span>}
        </div>
      </form>
    </section>
  </div>;
}
