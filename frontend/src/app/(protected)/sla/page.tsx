import { PageHeading } from "@/features/tickets/components/ticket-ui";
import { SlaOperationsContent } from "@/features/sla/sla-operations-content";

export default function SlaPage() {
  return <div className="mx-auto max-w-[1500px]"><PageHeading title="SLA Takibi" description="İhlal edilen ve hedef süresi yaklaşan talepleri yönetin"/><div className="mt-5"><SlaOperationsContent/></div></div>;
}
