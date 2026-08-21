"use client";

import Link from "next/link";
import { Bell, ChevronDown, LogOut, Menu, Moon, Settings, Sun, UserRound, X } from "lucide-react";
import { useEffect, useRef, useState } from "react";
import { useRouter } from "next/navigation";
import { useQueryClient } from "@tanstack/react-query";
import type { User } from "@/features/tickets/types";
import { notificationAppearance, type Notification } from "@/features/notifications/notification-api";
import { initials, roleLabels } from "@/features/users/current-user";
import { clearStoredAuthTokens, logout as logoutFromServer } from "@/features/auth/auth-api";
import { usePreferences } from "@/providers/preferences-provider";

type Props = {
  onMenu: () => void;
  user?: User;
  notifications: Notification[];
  total: number;
  unread: number;
  onRead: (id: number) => void;
};

export function Topbar({ onMenu, user, notifications, total, unread, onRead }: Props) {
  const [notificationOpen, setNotificationOpen] = useState(false);
  const [profileOpen, setProfileOpen] = useState(false);
  const [isLoggingOut, setIsLoggingOut] = useState(false);
  const notificationRef = useRef<HTMLDivElement>(null);
  const profileRef = useRef<HTMLDivElement>(null);
  const router = useRouter();
  const queryClient = useQueryClient();
  const { theme, setTheme } = usePreferences();

  useEffect(() => {
    if (!notificationOpen && !profileOpen) return;

    const closeOnOutsideClick = (event: PointerEvent) => {
      const target = event.target as Node;
      if (!notificationRef.current?.contains(target)) setNotificationOpen(false);
      if (!profileRef.current?.contains(target)) setProfileOpen(false);
    };
    const closeOnEscape = (event: KeyboardEvent) => {
      if (event.key === "Escape") {
        setNotificationOpen(false);
        setProfileOpen(false);
      }
    };

    document.addEventListener("pointerdown", closeOnOutsideClick);
    document.addEventListener("keydown", closeOnEscape);
    return () => {
      document.removeEventListener("pointerdown", closeOnOutsideClick);
      document.removeEventListener("keydown", closeOnEscape);
    };
  }, [notificationOpen, profileOpen]);

  const logout = async () => {
    if (isLoggingOut) return;
    setIsLoggingOut(true);
    try {
      await logoutFromServer();
    } catch {
      // Sunucuya ulaşılamasa da yerel oturum güvenli biçimde kapatılır.
    } finally {
      clearStoredAuthTokens();
      queryClient.clear();
      router.replace("/login");
      router.refresh();
    }
  };
  return (
    <header className="sticky top-0 z-20 flex h-20 items-center gap-4 border-b border-slate-200 bg-white/95 px-4 backdrop-blur md:px-7">
      <button
        aria-label="Menüyü aç"
        onClick={onMenu}
        className="rounded-lg p-2 text-slate-600 hover:bg-slate-100 lg:hidden"
      >
        <Menu />
      </button>
      <div className="ml-auto flex items-center gap-2">
        <button
          aria-label="Açık tema"
          onClick={() => setTheme("light")}
          className={`hidden rounded-xl border border-slate-200 p-3 sm:block ${theme === "light" ? "text-blue-600" : "text-slate-500"}`}
        >
          <Sun size={19} />
        </button>
        <button
          aria-label="Koyu tema"
          onClick={() => setTheme("dark")}
          className={`hidden rounded-xl border border-slate-200 p-3 sm:block ${theme === "dark" ? "text-blue-500" : "text-slate-500"}`}
        >
          <Moon size={19} />
        </button>
        <div ref={notificationRef} className="relative">
          <button
            aria-label="Bildirimler"
            aria-expanded={notificationOpen}
            aria-haspopup="dialog"
            onClick={() => {
              setNotificationOpen((value) => !value);
              setProfileOpen(false);
            }}
            className="relative rounded-xl p-3 text-slate-700 hover:bg-slate-100"
          >
            <Bell size={21} />
            {unread > 0 && (
              <span className="absolute right-1 top-0 grid min-w-5 place-items-center rounded-full bg-red-500 px-1 text-[10px] font-bold text-white">
                {unread > 99 ? "99+" : unread}
              </span>
            )}
          </button>
          {notificationOpen && (
            <div className="absolute right-0 mt-2 w-[min(22rem,calc(100vw-2rem))] overflow-hidden rounded-xl border border-slate-200 bg-white shadow-xl">
              <div className="flex items-start justify-between border-b border-slate-100 px-4 py-3">
                <div>
                  <p className="font-semibold">Bildirimler</p>
                  <p className="text-xs text-slate-500">
                    {total} bildirim · {unread} okunmamış
                  </p>
                </div>
                <button
                  type="button"
                  aria-label="Bildirimleri kapat"
                  onClick={() => setNotificationOpen(false)}
                  className="rounded-lg p-1.5 text-slate-500 transition hover:bg-slate-100 hover:text-slate-800"
                >
                  <X size={18} />
                </button>
              </div>
              <div className="max-h-96 overflow-y-auto">
                {notifications.length === 0 ? (
                  <p className="p-6 text-center text-sm text-slate-400">
                    Henüz bildiriminiz yok.
                  </p>
                ) : (
                  notifications.map((item) => {
                    const appearance = notificationAppearance(item.type, item.read);
                    return (
                    <Link
                      href={
                        item.ticketId ? `/tickets/${item.ticketId}` : "/tickets"
                      }
                      key={item.id}
                      onClick={() => {
                        onRead(item.id);
                        setNotificationOpen(false);
                      }}
                      className={`block border-b border-slate-100 p-4 ${appearance.item}`}
                    >
                      <div className="flex gap-3">
                        <span
                          className={`mt-1 size-2 shrink-0 rounded-full ${appearance.dot}`}
                        />
                        <div>
                          <p className="text-sm font-semibold text-slate-900">
                            {item.title}
                          </p>
                          <p className="mt-1 text-xs leading-5 text-slate-600">
                            {item.message}
                          </p>
                          <time className="mt-1 block text-[11px] text-slate-400">
                            {new Intl.DateTimeFormat("tr-TR", {
                              dateStyle: "short",
                              timeStyle: "short",
                            }).format(new Date(item.createdAt))}
                          </time>
                        </div>
                      </div>
                    </Link>
                    );
                  })
                )}
              </div>
              {total > 5 && (
                <Link href="/notifications" onClick={() => setNotificationOpen(false)} className="block border-t border-slate-100 px-4 py-3 text-center text-sm font-semibold text-blue-600 hover:bg-blue-50">
                  Tümünü gör ({total})
                </Link>
              )}
            </div>
          )}
        </div>
        <div ref={profileRef} className="relative ml-1">
          <button
            type="button"
            aria-label="Kullanıcı menüsü"
            aria-haspopup="menu"
            aria-expanded={profileOpen}
            onClick={() => {
              setProfileOpen((value) => !value);
              setNotificationOpen(false);
            }}
            className="flex items-center gap-3 rounded-xl p-1.5 text-left transition hover:bg-slate-100"
          >
            <span className="grid size-10 place-items-center rounded-full bg-[#071a31] text-sm font-semibold text-white">
              {initials(user)}
            </span>
            <span className="hidden md:block">
              <span className="block text-sm font-semibold">
                {user ? `${user.name} ${user.surname}` : "Yükleniyor..."}
              </span>
              <span className="block text-xs text-slate-500">
                {user ? (roleLabels[user.role.name] ?? user.role.name) : ""}
              </span>
            </span>
            <ChevronDown
              size={16}
              className={`hidden transition-transform md:block ${profileOpen ? "rotate-180" : ""}`}
            />
          </button>
          {profileOpen && (
            <div
              role="menu"
              className="absolute right-0 mt-2 w-64 overflow-hidden rounded-xl border border-slate-200 bg-white shadow-xl"
            >
              <div className="border-b border-slate-100 px-4 py-3">
                <p className="truncate text-sm font-semibold text-slate-900">
                  {user ? `${user.name} ${user.surname}` : "Yükleniyor..."}
                </p>
                <p className="mt-0.5 truncate text-xs text-slate-500">{user?.email ?? ""}</p>
              </div>
              <div className="p-2">
                <Link
                  role="menuitem"
                  href="/profile"
                  onClick={() => setProfileOpen(false)}
                  className="flex items-center gap-3 rounded-lg px-3 py-2.5 text-sm text-slate-700 hover:bg-slate-100"
                >
                  <UserRound size={17} /> Profilim
                </Link>
                <Link
                  role="menuitem"
                  href="/settings"
                  onClick={() => setProfileOpen(false)}
                  className="flex items-center gap-3 rounded-lg px-3 py-2.5 text-sm text-slate-700 hover:bg-slate-100"
                >
                  <Settings size={17} /> Ayarlar
                </Link>
              </div>
              <div className="border-t border-slate-100 p-2">
                <button
                  role="menuitem"
                  type="button"
                  disabled={isLoggingOut}
                  onClick={logout}
                  className="flex w-full items-center gap-3 rounded-lg px-3 py-2.5 text-sm text-red-600 hover:bg-red-50 disabled:cursor-wait disabled:opacity-60"
                >
                  <LogOut size={17} />
                  {isLoggingOut ? "Çıkış yapılıyor..." : "Çıkış yap"}
                </button>
              </div>
            </div>
          )}
        </div>
      </div>
    </header>
  );
}
