import axios, { AxiosError, type InternalAxiosRequestConfig } from "axios";

type RetryableRequest = InternalAxiosRequestConfig & { _retry?: boolean };
type RefreshResponse = { accessToken: string; refreshToken: string };

const apiBaseUrl = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080/api";

export const apiClient = axios.create({
  baseURL: apiBaseUrl,
  headers: { "Content-Type": "application/json" },
});

function tokenStorage() {
  if (sessionStorage.getItem("refreshToken")) return sessionStorage;
  if (localStorage.getItem("refreshToken")) return localStorage;
  return null;
}

function clearTokens() {
  for (const storage of [sessionStorage, localStorage]) {
    storage.removeItem("accessToken");
    storage.removeItem("refreshToken");
  }
}

let refreshInProgress: Promise<string> | null = null;

async function refreshAccessToken() {
  const storage = tokenStorage();
  const refreshToken = storage?.getItem("refreshToken");
  if (!storage || !refreshToken) throw new Error("Refresh token is unavailable");

  const { data } = await axios.post<RefreshResponse>(`${apiBaseUrl}/auth/refresh`, { refreshToken }, {
    headers: { "Content-Type": "application/json" },
  });
  storage.setItem("accessToken", data.accessToken);
  storage.setItem("refreshToken", data.refreshToken);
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
      clearTokens();
      window.location.replace("/login");
      return Promise.reject(refreshError);
    }
  },
);

apiClient.interceptors.request.use((config) => {
  if (typeof window !== "undefined") {
    const token = sessionStorage.getItem("accessToken") ?? localStorage.getItem("accessToken");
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
