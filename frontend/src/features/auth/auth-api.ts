import { apiClient } from "@/lib/api-client";
import type { AuthResponse, LoginInput, RegisterInput } from "./types";

export async function login(input: LoginInput) {
  const { data } = await apiClient.post<AuthResponse>("/auth/login", { email: input.email, password: input.password });
  clearStoredAuthTokens();
  const storage = input.rememberMe ? localStorage : sessionStorage;
  storage.setItem("accessToken", data.accessToken);
  storage.setItem("refreshToken", data.refreshToken);
  return data;
}
export async function register(input: RegisterInput) {
  const { data } = await apiClient.post("/auth/register", { name: input.name, surname: input.surname, email: input.email, password: input.password });
  return data;
}
export async function forgotPassword(email:string){await apiClient.post("/auth/forgot-password",{email})}
export async function resetPassword(token:string,password:string){await apiClient.post("/auth/reset-password",{token,password})}

function storedToken(key: "accessToken" | "refreshToken") {
  return sessionStorage.getItem(key) ?? localStorage.getItem(key);
}

export async function logout() {
  const accessToken = storedToken("accessToken");
  const refreshToken = storedToken("refreshToken");
  if (!accessToken || !refreshToken) return;
  await apiClient.post("/auth/logout", { refreshToken }, {
    headers: { Authorization: `Bearer ${accessToken}` },
  });
}

export function clearStoredAuthTokens() {
  localStorage.removeItem("accessToken");
  localStorage.removeItem("refreshToken");
  sessionStorage.removeItem("accessToken");
  sessionStorage.removeItem("refreshToken");
}
