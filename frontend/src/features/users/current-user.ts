"use client";

import { useQuery } from "@tanstack/react-query";
import { apiClient } from "@/lib/api-client";
import type { Permission, User } from "@/features/tickets/types";

export const roleLabels: Record<string, string> = {
  ADMIN: "Yönetici",
  MANAGER: "Destek Yöneticisi",
  USER: "Kullanıcı",
};

export function useCurrentUser() {
  return useQuery({
    queryKey: ["current-user"],
    queryFn: async () => (await apiClient.get<User>("/users/me")).data,
    retry: false,
  });
}

export function initials(user?: User) {
  return user ? `${user.name.charAt(0)}${user.surname.charAt(0)}`.toLocaleUpperCase("tr-TR") : "—";
}

export function hasPermission(user: User | undefined, permission: Permission) {
  return !!user?.permissions.includes(permission);
}
