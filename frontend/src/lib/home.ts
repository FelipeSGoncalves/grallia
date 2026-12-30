import type { UserRole } from "@/services/authService";

/** Primeira página de cada tipo de usuário. */
export const homeByRole: Record<UserRole, string> = {
  ADMIN: "/adm/dashboard",
  TEACHER: "/professor/cursos",
  STUDENT: "/aluno/dashboard",
};
