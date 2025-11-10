export interface User {
  id?: number;
  name: string;
  email: string;
  role: string;
}

export interface UserRequest {
  name: string;
  email: string;
  password: string;
  role: string;
}

export interface AuthRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  name: string;
  email: string;
  password: string;
}

export interface AuthResponse {
  token: string;
  role: string;
}