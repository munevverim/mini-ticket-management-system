import Link from "next/link"; import { Plus } from "lucide-react";
import { TicketList } from "@/features/tickets/components/ticket-list"; import { PageHeading } from "@/features/tickets/components/ticket-ui";
export default function TicketsPage(){return <div className="mx-auto max-w-[1400px]"><PageHeading title="Tüm Talepler" description="Talepleri görüntüleyin ve yönetin" action={<Link href="/tickets/new" className="flex h-11 items-center gap-2 rounded-lg bg-blue-600 px-5 text-sm font-semibold text-white"><Plus size={18}/>Yeni Talep</Link>}/><TicketList/></div>}

