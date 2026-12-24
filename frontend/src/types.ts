export interface Product {
  id: number;
  name: string;
  description: string | null;
  price: number;
  createdAt: string;
}

export interface ProductListResponse {
  items: Product[];
  total: number;
}

export interface ProductPayload {
  name: string;
  description: string;
  price: number;
}

export interface ProductFilters {
  name?: string;
  minPrice?: string;
  maxPrice?: string;
}

export interface UserSummary {
  id: number;
  username: string;
  email: string;
  role: string;
}

export interface AuthResponse {
  token: string;
  tokenType: string;
  expiresInMs: number;
  user: UserSummary;
}

export interface LoginPayload {
  usernameOrEmail: string;
  password: string;
}

export interface RegisterPayload {
  username: string;
  email: string;
  password: string;
}

export interface ApiError {
  status: number;
  error: string;
  message: string;
  path: string;
  validationErrors?: Record<string, string>;
}
