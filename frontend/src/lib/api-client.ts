import axios, { AxiosError, type InternalAxiosRequestConfig } from "axios";
import { getAccessToken, setAccessToken } from "./access-token-store";

type RetryableRequest = InternalAxiosRequestConfig & { _retry?: boolean };
type RefreshResponse = { accessToken: string };

const apiBaseUrl = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080/api";

export const apiClient = axios.create({
  baseURL: apiBaseUrl,
  withCredentials: true,
  headers: { "Content-Type": "application/json" },
});

let refreshInProgress: Promise<string> | null = null;

// The refresh token itself is an HttpOnly cookie the browser attaches automatically
// (withCredentials: true) - it is never visible to this code.
async function refreshAccessToken() {
  const { data } = await axios.post<RefreshResponse>(`${apiBaseUrl}/auth/refresh`, {}, {
    withCredentials: true,
    headers: { "Content-Type": "application/json" },
  });
  setAccessToken(data.accessToken);
  return data.accessToken;
}

apiClient.interceptors.response.use(
  response => response,
  async (error: AxiosError) => {
    const request = error.config as RetryableRequest | undefined;
    const isUnauthorized = error.response?.status === 401 || error.response?.status === 403;
    const isAuthRequest = request?.url?.includes("/auth/");
    if (!request || request._retry || !isUnauthorized || isAuthRequest || typeof window === "undefined") {
      return Promise.reject(error);
    }

    request._retry = true;
    try {
      refreshInProgress ??= refreshAccessToken().finally(() => { refreshInProgress = null; });
      const accessToken = await refreshInProgress;
      request.headers.Authorization = `Bearer ${accessToken}`;
      return apiClient(request);
    } catch (refreshError) {
      setAccessToken(null);
      window.location.replace("/login");
      return Promise.reject(refreshError);
    }
  },
);

apiClient.interceptors.request.use((config) => {
  if (typeof window !== "undefined") {
    const token = getAccessToken();
    const language = localStorage.getItem("language");
    if (token) config.headers.Authorization = `Bearer ${token}`;
    config.headers["Accept-Language"] = language === "en" ? "en" : "tr";
  }
  return config;
});

export function getErrorMessage(error: unknown, fallback: string): string {
  if (axios.isAxiosError(error) && typeof error.response?.data?.message === "string") {
    return error.response.data.message;
  }
  return fallback;
}
