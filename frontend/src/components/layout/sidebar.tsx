"use client";

import { useQueryClient } from "@tanstack/react-query";
import { BarChart3, CirclePlus, KeyRound, LayoutDashboard, LogOut, Settings, ShieldAlert, Tags, Ticket, UserRound, Users, Workflow, X } from "lucide-react";
import Link from "next/link";
import { usePathname, useRouter } from "next/navigation";
import { useState } from "react";
import { BrandLogo } from "@/components/brand/brand-logo";
import { clearStoredAuthTokens, logout as logoutFromServer } from "@/features/auth/auth-api";
import type { User } from "@/features/tickets/types";
import { hasPermission, initials, roleLabels } from "@/features/users/current-user";
import { usePreferences } from "@/providers/preferences-provider";

const groups = [
  { label: { tr: "TALEPLER", en: "TICKETS" }, items: [
    { href: "/dashboard", key: "dashboard", icon: LayoutDashboard },
    { href: "/tickets", key: "allTickets", icon: Ticket },
    { href: "/tickets/mine", key: "myTickets", icon: UserRound },
    { href: "/tickets/new", key: "newTicket", icon: CirclePlus },
  ] },
  { label: { tr: "YÖNETİM", en: "MANAGEMENT" }, items: [
    { href: "/users", key: "users", icon: Users },
    { href: "/reports", key: "reports", icon: BarChart3 },
    { href: "/sla", key: "slaTracking", icon: ShieldAlert },
    { href: "/categories", key: "categories", icon: Tags },
    { href: "/roles", key: "roles", icon: KeyRound },
    { href: "/automation", key: "automation", icon: Workflow },
  ] },
  { label: { tr: "SİSTEM", en: "SYSTEM" }, items: [{ href: "/settings", key: "settings", icon: Settings }] },
  { label: { tr: "HESABIM", en: "ACCOUNT" }, items: [{ href: "/profile", key: "profile", icon: UserRound }] },
] as const;

export function Sidebar({ open, onClose, user }: { open: boolean; onClose: () => void; user?: User }) {
  const pathname = usePathname();
  const router = useRouter();
  const queryClient = useQueryClient();
  const [isLoggingOut, setIsLoggingOut] = useState(false);
  const { language, t } = usePreferences();
  const logout = async () => {
    if (isLoggingOut) return;
    setIsLoggingOut(true);
    try { await logoutFromServer(); } catch { /* Yerel oturum yine güvenli biçimde kapatılır. */ }
    finally { clearStoredAuthTokens(); queryClient.clear(); router.replace("/login"); router.refresh(); }
  };

  return <>
    <button aria-label="Menüyü kapat" onClick={onClose} className={`fixed inset-0 z-30 bg-slate-950/50 lg:hidden ${open ? "block" : "hidden"}`}/>
    <aside className={`fixed inset-y-0 left-0 z-40 flex w-72 flex-col bg-[#061a31] px-4 py-6 shadow-2xl transition-transform lg:sticky lg:top-0 lg:h-screen lg:translate-x-0 ${open ? "translate-x-0" : "-translate-x-full"}`}>
      <div className="flex items-center justify-between px-2"><BrandLogo/><button aria-label="Menüyü kapat" onClick={onClose} className="text-slate-300 lg:hidden"><X/></button></div>
      <nav className="mt-9 flex-1 space-y-6 overflow-y-auto">
        {groups.map(group => {
          const visibleItems = group.items.filter(item => {
            if (item.href === "/categories") return hasPermission(user, "TICKET_CATEGORY_MANAGE");
            if (item.href === "/users") return hasPermission(user, "USER_VIEW");
            if (item.href === "/reports") return hasPermission(user, "REPORT_VIEW");
            if (item.href === "/sla") return hasPermission(user, "SLA_VIEW");
            if (item.href === "/roles") return hasPermission(user, "ROLE_MANAGE");
            if (item.href === "/automation") return hasPermission(user, "AUTOMATION_RULE_MANAGE");
            return true;
          });
          if (!visibleItems.length) return null;
          return <section key={group.label.tr}><p className="px-4 text-xs font-semibold tracking-wide text-slate-400">{group.label[language]}</p><div className="mt-2 space-y-1">{visibleItems.map(item => { const Icon = item.icon; return <Link onClick={onClose} key={item.href} href={item.href} className={`flex items-center gap-3 rounded-xl px-4 py-3 text-sm font-medium ${pathname === item.href ? "bg-blue-600 text-white" : "text-slate-200 hover:bg-white/10"}`}><Icon size={20}/>{t(item.key)}</Link>; })}</div></section>;
        })}
      </nav>
      <button disabled={isLoggingOut} onClick={logout} className="mb-3 flex items-center gap-3 rounded-xl px-4 py-3 text-sm font-medium text-slate-200 hover:bg-white/10 disabled:cursor-wait disabled:opacity-60"><LogOut size={20}/>{isLoggingOut ? "Çıkış yapılıyor..." : t("logout")}</button>
      <Link href="/profile" className="rounded-xl border border-white/10 bg-white/5 p-3 text-white"><div className="flex items-center gap-3"><span className="grid size-11 place-items-center rounded-full bg-blue-600 font-semibold">{initials(user)}</span><div><p className="font-semibold">{user ? `${user.name} ${user.surname}` : "..."}</p><p className="text-xs text-slate-400">{user ? roleLabels[user.role.name] ?? user.role.name : ""}</p></div></div></Link>
    </aside>
  </>;
}
