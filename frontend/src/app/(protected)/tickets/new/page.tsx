import { CreateTicketForm } from "@/features/tickets/components/create-ticket-form";
import { PageHeading } from "@/features/tickets/components/ticket-ui";
export default function NewTicketPage(){return <div className="mx-auto max-w-[1400px]"><PageHeading title="Yeni Talep Oluştur" description="Talepler  ›  Yeni Talep"/><CreateTicketForm/></div>}

