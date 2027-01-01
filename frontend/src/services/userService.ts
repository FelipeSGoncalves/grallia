import { apiRequest } from "./api";
import type { UserRole } from "./authService";

/**
 * @typedef {Object} UserDetails
 * @property {number} id
 * @property {string} fullName
 * @property {string} birthDate
 * @property {string} email
 * @property {boolean} active
 * @property {string} createdAt
 */

/**
 * Busca os detalhes do usuário atualmente autenticado.
 */
export interface UserDetails {
  id: number;
  fullName: string;
  birthDate: string; // Formato ISO: YYYY-MM-DD
  email: string;
  active: boolean;
  role: UserRole;
  createdAt: string;
}

export interface UpdateUserPayload {
  /** Só é exigida para trocar o e-mail */
  currentPassword?: string;
  birthDate: string;
  email: string;
}

/**
 * Busca os detalhes do usuário atualmente autenticado.
 * Endpoint: GET /users/me
 */
export async function getCurrentUserDetails() {
  return apiRequest<UserDetails>("/users/me");
}

/**
 * Atualiza os dados do usuário atualmente autenticado.
 * Endpoint: PUT /users/me
 */
export async function updateCurrentUser(payload: UpdateUserPayload) {
  return apiRequest<UserDetails>("/users/me", {
    method: "PUT",
    body: JSON.stringify(payload),
  });
}

/**
 * Busca a contagem total de alunos registrados.
 * Endpoint: GET /users/count/students
 */
export async function getStudentCount(): Promise<number> {
  return apiRequest<number>("/users/count/students");
}

/** Baixa um arquivo com todos os dados da pessoa logada. */
export async function downloadMyData() {
  const data = await apiRequest<unknown>("/users/me/data");
  const url = URL.createObjectURL(new Blob([JSON.stringify(data, null, 2)], { type: "application/json" }));
  const link = document.createElement("a");
  link.href = url;
  link.download = "meus-dados.json";
  link.click();
  URL.revokeObjectURL(url);
}

/** Exclui a conta logada e encerra a sessão. Não dá para desfazer. */
export async function deleteMyAccount(password: string) {
  await apiRequest<void>("/users/me/deletion", { method: "POST", body: JSON.stringify({ password }) });
}

export interface Person {
  id: number;
  fullName: string;
  email: string;
  birthDate: string;
  active: boolean;
  role: UserRole;
  createdAt: string;
}

/** Alunos e professores, para a administração. */
export async function getPeople(filter: { name?: string; email?: string }, page: number, size: number) {
  const params = new URLSearchParams({ page: String(page), size: String(size) });
  if (filter.name) params.set("name", filter.name);
  if (filter.email) params.set("email", filter.email);
  return apiRequest<{ conteudo: Person[]; totalElementos: number }>(`/users?${params}`);
}

export async function correctName(userId: number, fullName: string) {
  return apiRequest<UserDetails>(`/users/${userId}/name`, { method: "PATCH", body: JSON.stringify({ fullName }) });
}

/** Suspender encerra as sessões da pessoa na hora. */
export async function setAccountActive(userId: number, active: boolean) {
  return apiRequest<UserDetails>(`/users/${userId}/status`, { method: "PATCH", body: JSON.stringify({ active }) });
}
