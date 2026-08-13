import Link from "next/link";
import { CircleCheck, CircleX, Clock3, Plus, Ticket } from "lucide-react";
import { StatCard } from "@/features/dashboard/components/stat-card";

export default function DashboardPage(){return <div className="mx-auto max-w-[1500px]">
 <div className="flex flex-col justify-between gap-4 sm:flex-row sm:items-center"><div><h1 className="text-2xl font-bold text-slate-900 md:text-3xl">Gösterge Paneli</h1><p className="mt-1 text-slate-500">Taleplerinizin genel özeti</p></div><Link href="/tickets/new" className="flex h-11 items-center justify-center gap-2 rounded-lg bg-blue-600 px-6 text-sm font-semibold text-white shadow-sm hover:bg-blue-700"><Plus size={19}/>Yeni Talep Oluştur</Link></div>
 <section className="mt-6 grid gap-4 sm:grid-cols-2 xl:grid-cols-4"><StatCard title="Toplam Talep" value="—" icon={Ticket} tone="blue"/><StatCard title="Açık Talepler" value="—" icon={CircleCheck} tone="green"/><StatCard title="İşlemde" value="—" icon={Clock3} tone="amber"/><StatCard title="Kapalı Talepler" value="—" icon={CircleX} tone="red"/></section>
 <section className="mt-6 rounded-xl border border-slate-200 bg-white p-6 shadow-sm"><h2 className="text-lg font-semibold text-slate-900">Son Talepler</h2><div className="mt-5 grid min-h-64 place-items-center rounded-lg border border-dashed border-slate-200 bg-slate-50"><div className="text-center"><Ticket className="mx-auto text-slate-300" size={38}/><p className="mt-3 font-medium text-slate-600">Ticket verileri sonraki adımda bağlanacak</p><p className="mt-1 text-sm text-slate-400">Liste, filtreler ve istatistik grafiği ayrı bileşenler olarak eklenecek.</p></div></div></section>
 </div>}
