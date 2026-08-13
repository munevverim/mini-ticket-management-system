import Link from "next/link";
import { BarChart3, Check, MessageSquare, Ticket, UserRound } from "lucide-react";
import type { ReactNode } from "react";

export function AuthShell({ children }: { children: ReactNode }) {
  return <main className="min-h-screen bg-[#071512] p-4 text-white md:p-6">
    <header className="mx-auto flex max-w-7xl items-center justify-between px-1 pb-5">
      <Link href="/" className="flex items-center gap-2 text-xl font-bold"><span className="grid size-8 place-items-center rounded-lg bg-emerald-500"><Ticket size={18}/></span>TicketFlow</Link>
      <nav className="hidden items-center gap-8 text-sm md:flex"><Link href="#">Ana Sayfa</Link><Link href="#features">Özellikler</Link><Link className="rounded-lg border border-emerald-600 px-5 py-2" href="/login">Giriş Yap</Link></nav>
    </header>
    <section className="mx-auto grid min-h-[calc(100vh-100px)] max-w-7xl overflow-hidden rounded-3xl border border-white/10 bg-white lg:grid-cols-[.9fr_1.1fr]">
      <div className="relative hidden overflow-hidden bg-[radial-gradient(circle_at_50%_30%,#184b3b,#09241d_55%,#061713)] p-12 lg:flex lg:flex-col lg:justify-end">
        <div className="absolute inset-x-16 top-20 h-64"><Ticket className="absolute left-1/3 top-16 size-36 -rotate-12 text-emerald-100/80" strokeWidth={1}/><MessageSquare className="absolute right-16 top-3 size-16 rotate-12 rounded-xl bg-emerald-700/60 p-3"/><UserRound className="absolute right-4 top-36 size-16 rounded-full bg-emerald-700/80 p-3"/><BarChart3 className="absolute left-1/2 top-48 size-20 -rotate-6 rounded-xl bg-emerald-900/80 p-3"/></div>
        <div className="relative max-w-md"><h2 className="text-4xl font-bold leading-tight">Destek taleplerinizi<br/>kolay yönetin</h2><p className="mt-5 text-emerald-50/70">TicketFlow ile taleplerinizi oluşturun, takip edin ve ekibinizle daha hızlı çözüm üretin.</p>
          <ul id="features" className="mt-8 space-y-4 text-sm">{["Hızlı ve kolay ticket oluşturma","Ekibinizle etkili iş birliği","Tüm taleplerinizi tek yerde yönetin"].map(x=><li className="flex items-center gap-3" key={x}><span className="rounded-full bg-emerald-700 p-1"><Check size={14}/></span>{x}</li>)}</ul></div>
      </div>
      <div className="flex items-center justify-center bg-white px-6 py-12 text-slate-900 sm:px-12">{children}</div>
    </section>
  </main>;
}
