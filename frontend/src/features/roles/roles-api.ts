import { apiClient } from "@/lib/api-client";
import type { Permission } from "@/features/tickets/types";

export type Role = {
  id: number;
  name: string;
  description: string | null;
  isDefault: boolean;
  permissions: Permission[];
};

export type SaveRolePayload = { name: string; description: string; permissions: Permission[] };

export async function getRoles() {
  return (await apiClient.get<Role[]>("/roles")).data;
}

export async function createRole(payload: SaveRolePayload) {
  return (await apiClient.post<Role>("/roles", payload)).data;
}

export async function updateRole(id: number, payload: SaveRolePayload) {
  return (await apiClient.put<Role>(`/roles/${id}`, payload)).data;
}

export async function deleteRole(id: number) {
  await apiClient.delete(`/roles/${id}`);
}
