import { apiRequest } from "./api";

export interface LoginPayload {
  email: string;
  password: string;
}

export interface RegisterPayload {
  fullName: string;
  birthDate: string;
  email: string;
  password: string;
  acceptedTermsVersion: string;
}

export type UserRole = "ADMIN" | "TEACHER" | "STUDENT";

export interface SessionUser {
  id: number;
  fullName: string;
  role: UserRole;
}

/**
 * Faz o login. O token fica em um cookie httpOnly gravado pelo backend.
 */
export async function login(payload: LoginPayload): Promise<SessionUser> {
  const data = await apiRequest<{ user: SessionUser }>("/auth/login", {
    method: "POST",
    body: JSON.stringify(payload),
  });

  return data.user;
}

/**
 * Busca o usuário da sessão atual, ou null se não houver sessão válida.
 */
export async function getSession(): Promise<SessionUser | null> {
  const data = await apiRequest<SessionUser | "">("/auth/session");
  return data || null;
}

/**
 * Devolve true se a conta já foi criada, ou false se falta confirmar o e-mail.
 */
export async function registerUser(payload: RegisterPayload): Promise<boolean> {
  return Boolean(await apiRequest<unknown>("/users/register", {
    method: "POST",
    body: JSON.stringify(payload),
  }));
}

/**
 * Cria a conta a partir do link do e-mail e já abre a sessão.
 */
export async function confirmRegistration(token: string, password: string): Promise<SessionUser> {
  const data = await apiRequest<{ user: SessionUser }>("/auth/registration/confirm", {
    method: "POST",
    body: JSON.stringify({ token, password }),
  });
  return data.user;
}

/**
 * Pede o link de nova senha. A resposta é a mesma com ou sem conta para o e-mail.
 */
export async function requestPasswordReset(email: string) {
  await apiRequest<void>("/auth/password-reset", {
    method: "POST",
    body: JSON.stringify({ email }),
  });
}

export async function confirmPasswordReset(token: string, password: string) {
  await apiRequest<void>("/auth/password-reset/confirm", {
    method: "POST",
    body: JSON.stringify({ token, password }),
  });
}

export async function logout() {
  // Só o backend consegue apagar o cookie httpOnly
  await apiRequest<void>("/auth/logout", { method: "POST" });
  window.location.href = "/auth/login";
}
