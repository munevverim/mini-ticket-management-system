import { apiClient } from "@/lib/api-client";
import { getAccessToken, setAccessToken } from "@/lib/access-token-store";
import type { AuthResponse, LoginInput, RegisterInput } from "./types";

export async function login(input: LoginInput) {
  const { data } = await apiClient.post<AuthResponse>("/auth/login", {
    email: input.email, password: input.password, rememberMe: input.rememberMe,
  });
  setAccessToken(data.accessToken);
  return data;
}
export async function register(input: RegisterInput) {
  const { data } = await apiClient.post("/auth/register", { name: input.name, surname: input.surname, email: input.email, password: input.password });
  return data;
}
export async function forgotPassword(email:string){await apiClient.post("/auth/forgot-password",{email})}
export async function resetPassword(token:string,password:string){await apiClient.post("/auth/reset-password",{token,password})}

export async function logout() {
  const accessToken = getAccessToken();
  if (!accessToken) return;
  // The refresh-token cookie rides along automatically (apiClient has withCredentials: true).
  await apiClient.post("/auth/logout", {}, {
    headers: { Authorization: `Bearer ${accessToken}` },
  });
}

export function clearStoredAuthTokens() {
  setAccessToken(null);
}
