import { apiRequest } from "./api";

export type TeacherRequestStatus = "analise" | "aprovado" | "reprovado";

export const educationLevels = {
  medio: "Ensino médio",
  tecnico: "Técnico",
  graduacao: "Graduação",
  especializacao: "Especialização",
  mestrado: "Mestrado",
  doutorado: "Doutorado",
};

export type EducationLevel = keyof typeof educationLevels;

interface TeacherApplicationBase {
  educationLevel: EducationLevel;
  educationCourse: string;
  institution: string;
  experience: string;
  courseTitle: string;
  courseSummary: string;
}

export interface TeacherApplication extends TeacherApplicationBase {
  /** Nome da área no momento do pedido */
  area: string;
  profileUrl: string | null;
}

export interface TeacherApplicationPayload extends TeacherApplicationBase {
  areaId: number;
  profileUrl?: string;
}

export interface TeacherRequest {
  userId: number;
  fullName: string;
  email: string;
  application: TeacherApplication;
  status: TeacherRequestStatus;
  rejectionReason: string | null;
  createdAt: string;
  decidedAt: string | null;
}

/**
 * Pedido do usuário logado, ou null se ele nunca pediu.
 */
export async function getMyTeacherRequest(): Promise<TeacherRequest | null> {
  return (await apiRequest<TeacherRequest | "">("/teacher-requests/me")) || null;
}

export async function sendTeacherRequest(application: TeacherApplicationPayload) {
  return apiRequest<TeacherRequest>("/teacher-requests", {
    method: "POST",
    body: JSON.stringify(application),
  });
}

export async function getTeacherRequests(status: TeacherRequestStatus) {
  return apiRequest<{ conteudo: TeacherRequest[] }>(`/teacher-requests?status=${status}&size=200`);
}

export async function countPendingTeacherRequests(): Promise<number> {
  return apiRequest<number>("/teacher-requests/count/pending");
}

/**
 * Reprovar um pedido já aprovado retira o perfil de professor.
 */
export async function decideTeacherRequest(
  userId: number,
  status: "aprovado" | "reprovado",
  rejectionReason?: string
) {
  return apiRequest<TeacherRequest>(`/teacher-requests/${userId}`, {
    method: "PATCH",
    body: JSON.stringify({ status, rejectionReason }),
  });
}
