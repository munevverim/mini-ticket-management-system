import { apiClient } from "@/lib/api-client";
import type { AuthResponse, LoginInput, RegisterInput } from "./types";

export async function login(input: LoginInput) {
  const { data } = await apiClient.post<AuthResponse>("/auth/login", { email: input.email, password: input.password });
  const storage = input.rememberMe ? localStorage : sessionStorage;
  storage.setItem("accessToken", data.accessToken);
  storage.setItem("refreshToken", data.refreshToken);
  return data;
}
export async function register(input: RegisterInput) {
  const { data } = await apiClient.post("/auth/register", { name: input.name, surname: input.surname, email: input.email, password: input.password });
  return data;
}
