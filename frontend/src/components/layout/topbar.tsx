"use client";

import Link from "next/link";
import { Bell, ChevronDown, Menu, Moon, Search, Sun, X } from "lucide-react";
import { useEffect, useRef, useState } from "react";
import type { User } from "@/features/tickets/types";
import type { Notification } from "@/features/notifications/notification-api";
import { initials, roleLabels } from "@/features/users/current-user";
import { usePreferences } from "@/providers/preferences-provider";

type Props = { onMenu: () => void; user?: User; notifications: Notification[]; unread: number; onRead: (id: number) => void };

export function Topbar({ onMenu, user, notifications, unread, onRead }: Props) {
  const [open, setOpen] = useState(false);
  const notificationRef = useRef<HTMLDivElement>(null);
  const { theme, setTheme } = usePreferences();

  useEffect(() => {
    if (!open) return;

    const closeOnOutsideClick = (event: PointerEvent) => {
      if (!notificationRef.current?.contains(event.target as Node)) setOpen(false);
    };
    const closeOnEscape = (event: KeyboardEvent) => {
      if (event.key === "Escape") setOpen(false);
    };

    document.addEventListener("pointerdown", closeOnOutsideClick);
    document.addEventListener("keydown", closeOnEscape);
    return () => {
      document.removeEventListener("pointerdown", closeOnOutsideClick);
      document.removeEventListener("keydown", closeOnEscape);
    };
  }, [open]);
  return <header className="sticky top-0 z-20 flex h-20 items-center gap-4 border-b border-slate-200 bg-white/95 px-4 backdrop-blur md:px-7">
    <button aria-label="Menüyü aç" onClick={onMenu} className="rounded-lg p-2 text-slate-600 hover:bg-slate-100 lg:hidden"><Menu /></button>
    <div className="relative hidden w-full max-w-md sm:block"><Search className="absolute left-4 top-3.5 text-slate-400" size={19} /><input placeholder="Talep ara..." className="h-12 w-full rounded-xl border border-slate-200 bg-slate-50 pl-11 pr-4 text-sm outline-none focus:border-blue-500 focus:ring-2 focus:ring-blue-100" /></div>
    <div className="ml-auto flex items-center gap-2">
      <button aria-label="Açık tema" onClick={()=>setTheme("light")} className={`hidden rounded-xl border border-slate-200 p-3 sm:block ${theme==="light"?"text-blue-600":"text-slate-500"}`}><Sun size={19} /></button>
      <button aria-label="Koyu tema" onClick={()=>setTheme("dark")} className={`hidden rounded-xl border border-slate-200 p-3 sm:block ${theme==="dark"?"text-blue-500":"text-slate-500"}`}><Moon size={19} /></button>
      <div ref={notificationRef} className="relative">
        <button aria-label="Bildirimler" aria-expanded={open} onClick={() => setOpen(value => !value)} className="relative rounded-xl p-3 text-slate-700 hover:bg-slate-100"><Bell size={21} />{unread > 0 && <span className="absolute right-1 top-0 grid min-w-5 place-items-center rounded-full bg-red-500 px-1 text-[10px] font-bold text-white">{unread > 99 ? "99+" : unread}</span>}</button>
        {open && <div className="absolute right-0 mt-2 w-[min(22rem,calc(100vw-2rem))] overflow-hidden rounded-xl border border-slate-200 bg-white shadow-xl">
          <div className="flex items-start justify-between border-b border-slate-100 px-4 py-3"><div><p className="font-semibold">Bildirimler</p><p className="text-xs text-slate-500">{unread} okunmamış bildirim</p></div><button type="button" aria-label="Bildirimleri kapat" onClick={() => setOpen(false)} className="rounded-lg p-1.5 text-slate-500 transition hover:bg-slate-100 hover:text-slate-800"><X size={18} /></button></div>
          <div className="max-h-96 overflow-y-auto">{notifications.length === 0 ? <p className="p-6 text-center text-sm text-slate-400">Henüz bildiriminiz yok.</p> : notifications.map(item => <Link href={item.ticketId ? `/tickets/${item.ticketId}` : "/tickets"} key={item.id} onClick={() => { onRead(item.id); setOpen(false); }} className={`block border-b border-slate-100 p-4 hover:bg-slate-50 ${item.read ? "" : "bg-blue-50/60"}`}><div className="flex gap-3"><span className={`mt-1 size-2 shrink-0 rounded-full ${item.read ? "bg-transparent" : "bg-blue-600"}`} /><div><p className="text-sm font-semibold text-slate-900">{item.title}</p><p className="mt-1 text-xs leading-5 text-slate-600">{item.message}</p><time className="mt-1 block text-[11px] text-slate-400">{new Intl.DateTimeFormat("tr-TR", { dateStyle: "short", timeStyle: "short" }).format(new Date(item.createdAt))}</time></div></div></Link>)}</div>
        </div>}
      </div>
      <div className="ml-1 flex items-center gap-3"><span className="grid size-10 place-items-center rounded-full bg-[#071a31] text-sm font-semibold text-white">{initials(user)}</span><div className="hidden md:block"><p className="text-sm font-semibold">{user ? `${user.name} ${user.surname}` : "Yükleniyor..."}</p><p className="text-xs text-slate-500">{user ? roleLabels[user.role] ?? user.role : ""}</p></div><ChevronDown size={16} /></div>
    </div>
  </header>;
}
