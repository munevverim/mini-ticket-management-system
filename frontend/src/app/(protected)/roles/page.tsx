import { PageHeading } from "@/features/tickets/components/ticket-ui"; import { RoleManagement } from "@/features/roles/role-management";
export default function RolesPage(){return <div className="mx-auto max-w-[1400px]"><PageHeading title="Roller" description="Kullanıcı rollerini ve rollere atanan yetkileri yönetin"/><div className="mt-5"><RoleManagement/></div></div>}
