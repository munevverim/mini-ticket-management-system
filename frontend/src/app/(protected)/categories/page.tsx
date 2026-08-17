import { PageHeading } from "@/features/tickets/components/ticket-ui";
import { TicketCategoryManagement } from "@/features/tickets/components/ticket-category-management";

export default function CategoriesPage() {
  return <div className="mx-auto max-w-[1400px]"><PageHeading title="Kategori Yönetimi" description="Sistem › Kategori ve alt kategori kataloğu"/><div className="mt-5"><TicketCategoryManagement/></div></div>;
}
