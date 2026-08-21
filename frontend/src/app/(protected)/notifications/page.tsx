"use client";

import Link from "next/link";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { Bell, CheckCheck } from "lucide-react";
import { useState } from "react";
import {
  getNotifications,
  getUnreadNotificationCount,
  markAllNotificationsRead,
  markNotificationRead,
  notificationAppearance,
} from "@/features/notifications/notification-api";
import { getErrorMessage } from "@/lib/api-client";

const PAGE_SIZE = 20;

export default function NotificationsPage() {
  const [page, setPage] = useState(0);
  const queryClient = useQueryClient();
  const notifications = useQuery({
    queryKey: ["notifications", "all", page],
    queryFn: () => getNotifications(page, PAGE_SIZE),
  });
  const unread = useQuery({
    queryKey: ["notifications", "unread"],
    queryFn: getUnreadNotificationCount,
  });
  const markRead = useMutation({
    mutationFn: markNotificationRead,
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ["notifications"] }),
  });
  const markAllRead = useMutation({
    mutationFn: markAllNotificationsRead,
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ["notifications"] }),
  });
  const data = notifications.data;

  return <div className="mx-auto max-w-4xl">
    <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
      <div className="flex items-center gap-3">
        <Bell className="text-blue-600"/>
        <div><h1 className="text-2xl font-bold">Tüm Bildirimler</h1><p className="text-sm text-slate-500">Toplam {data?.totalElements ?? 0} bildirim</p></div>
      </div>
      <button
        type="button"
        disabled={unread.isLoading || (unread.data ?? 0) === 0 || markAllRead.isPending}
        onClick={() => markAllRead.mutate()}
        className="inline-flex items-center justify-center gap-2 rounded-lg border border-blue-200 bg-white px-4 py-2 text-sm font-semibold text-blue-700 transition hover:bg-blue-50 disabled:cursor-not-allowed disabled:opacity-50"
      >
        <CheckCheck className="size-4"/>
        {markAllRead.isPending ? "İşaretleniyor..." : "Tümünü okundu işaretle"}
      </button>
    </div>
    {markAllRead.isError && <p className="mt-3 text-sm text-red-600">{getErrorMessage(markAllRead.error, "Bildirimler güncellenemedi. Lütfen tekrar deneyin.")}</p>}
    <section className="mt-5 overflow-hidden rounded-xl border border-slate-200 bg-white shadow-sm">
      {notifications.isLoading ? <p className="p-8 text-center text-sm text-slate-400">Bildirimler yükleniyor...</p>
        : data?.content.length ? data.content.map(item => {
          const appearance = notificationAppearance(item.type, item.read);
          return <Link href={item.ticketId ? `/tickets/${item.ticketId}` : "/tickets"} key={item.id} onClick={() => !item.read && markRead.mutate(item.id)} className={`block border-b border-slate-100 p-5 last:border-0 ${appearance.item}`}>
            <div className="flex gap-3">
              <span className={`mt-2 size-2 shrink-0 rounded-full ${appearance.dot}`}/>
              <div><p className="font-semibold">{item.title}</p><p className="mt-1 text-sm text-slate-600">{item.message}</p><time className="mt-2 block text-xs text-slate-400">{new Date(item.createdAt).toLocaleString("tr-TR")}</time></div>
            </div>
          </Link>;
        }) : <p className="p-8 text-center text-sm text-slate-400">Henüz bildiriminiz yok.</p>}
    </section>
    {data && data.totalPages > 1 && <div className="mt-5 flex items-center justify-between">
      <button disabled={data.first} onClick={() => setPage(value => value - 1)} className="rounded-lg border border-slate-200 bg-white px-4 py-2 text-sm font-semibold disabled:opacity-40">Önceki</button>
      <span className="text-sm text-slate-500">Sayfa {data.page + 1} / {data.totalPages}</span>
      <button disabled={data.last} onClick={() => setPage(value => value + 1)} className="rounded-lg border border-slate-200 bg-white px-4 py-2 text-sm font-semibold disabled:opacity-40">Sonraki</button>
    </div>}
  </div>;
}
