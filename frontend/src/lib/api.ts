import axios, { AxiosError } from 'axios';
import type {
  ApiError,
  AuthResponse,
  LoginPayload,
  Product,
  ProductFilters,
  ProductListResponse,
  ProductPayload,
  RegisterPayload,
  UserSummary,
} from '../types';

const TOKEN_KEY = 'catalog_jwt_token';
const USER_KEY = 'catalog_user_profile';
export const SESSION_EXPIRED_EVENT = 'catalog:session-expired';

export const sessionStore = {
  getToken: () => localStorage.getItem(TOKEN_KEY),
  getUser: (): UserSummary | null => {
    const raw = localStorage.getItem(USER_KEY);
    return raw ? (JSON.parse(raw) as UserSummary) : null;
  },
  save: (auth: AuthResponse) => {
    localStorage.setItem(TOKEN_KEY, auth.token);
    localStorage.setItem(USER_KEY, JSON.stringify(auth.user));
  },
  clear: () => {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
  },
};

const apiClient = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL ?? '/api',
  headers: { 'Content-Type': 'application/json' },
  timeout: 15000,
});

apiClient.interceptors.request.use((config) => {
  const token = sessionStore.getToken();
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

apiClient.interceptors.response.use(
  (res) => res,
  (err: AxiosError<ApiError>) => {
    const isAuthEndpoint = err.config?.url?.startsWith('/auth/');
    if (err.response?.status === 401 && !isAuthEndpoint) {
      sessionStore.clear();
      window.dispatchEvent(new Event(SESSION_EXPIRED_EVENT));
    }
    return Promise.reject(err);
  },
);

export function extractError(error: unknown): { message: string; fieldErrors: Record<string, string> } {
  if (axios.isAxiosError<ApiError>(error)) {
    const payload = error.response?.data;
    if (payload?.message) {
      return { message: payload.message, fieldErrors: payload.validationErrors ?? {} };
    }
    if (!error.response) {
      return { message: 'Unable to reach backend server. Ensure it is running.', fieldErrors: {} };
    }
  }
  return { message: 'Unexpected error occurred. Please try again.', fieldErrors: {} };
}

export const authService = {
  login: (body: LoginPayload) => apiClient.post<AuthResponse>('/auth/login', body).then((r) => r.data),
  register: (body: RegisterPayload) => apiClient.post<AuthResponse>('/auth/register', body).then((r) => r.data),
};

export const productService = {
  list: (filters: ProductFilters) => {
    const params: Record<string, string> = {};
    if (filters.name?.trim()) params.name = filters.name.trim();
    if (filters.minPrice) params.minPrice = filters.minPrice;
    if (filters.maxPrice) params.maxPrice = filters.maxPrice;
    return apiClient.get<ProductListResponse>('/products', { params }).then((r) => r.data);
  },
  get: (id: number) => apiClient.get<Product>(`/products/${id}`).then((r) => r.data),
  create: (body: ProductPayload) => apiClient.post<Product>('/products', body).then((r) => r.data),
  update: (id: number, body: ProductPayload) => apiClient.put<Product>(`/products/${id}`, body).then((r) => r.data),
  remove: (id: number) => apiClient.delete<void>(`/products/${id}`).then(() => undefined),
};
