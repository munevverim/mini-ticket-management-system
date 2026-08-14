import { PageHeading } from "@/features/tickets/components/ticket-ui"; import { UserList } from "@/features/users/user-list";
export default function UsersPage(){return <div className="mx-auto max-w-[1400px]"><PageHeading title="Kullanıcılar" description="Sistemdeki kullanıcıları görüntüleyin"/><div className="mt-5"><UserList/></div></div>}

