import { PageHeading } from "@/features/tickets/components/ticket-ui";
import { SlaOperationsContent } from "@/features/sla/sla-operations-content";
import { SlaPolicyManagement } from "@/features/sla/sla-policy-management";
import { BusinessCalendarManagement } from "@/features/sla/business-calendar-management";

export default function SlaPage() {
  return <div className="mx-auto max-w-[1500px]"><PageHeading title="SLA Takibi" description="İhlal edilen ve hedef süresi yaklaşan talepleri yönetin"/><div className="mt-5"><SlaOperationsContent/></div><div className="mt-5"><SlaPolicyManagement/></div><div className="mt-5"><BusinessCalendarManagement/></div></div>;
}
