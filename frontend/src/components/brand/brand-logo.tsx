import Image from "next/image";
import Link from "next/link";

export function BrandLogo({ compact = false }: { compact?: boolean }) {
  return <Link href="/dashboard" className="flex min-w-0 items-center gap-3">
    <span className="relative size-11 shrink-0 overflow-hidden rounded-xl shadow-[0_0_24px_rgba(0,102,255,.35)]">
      <Image src="/ticket-management-logo.png" alt="Ticket Yönetim Sistemi" fill priority className="scale-[3.15] object-cover object-[15%_50%]" />
    </span>
    {!compact && <span className="truncate text-lg font-bold text-white">Ticket Yönetim Sistemi</span>}
  </Link>;
}
