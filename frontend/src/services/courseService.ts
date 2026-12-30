// src/services/courseService.ts

import { apiRequest } from "./api";

// Interface para as Áreas de Conhecimento
export interface KnowledgeArea {
  id: number;
  name: string;
}

/** Etapa da aprovação. Só um curso aprovado pode ficar visível. */
export type CourseStatus = "rascunho" | "analise" | "aprovado" | "reprovado";

// Interface para um Curso na lista
export interface Course {
  id: number;
  nome: string;
  miniatura: string | null;
  cargaHoraria: number;
  areaConhecimento: {
    id: number;
    nome: string;
  };
  visivel: boolean;
  situacao: CourseStatus;
}

// Interface para a resposta paginada da API
export interface PaginatedResponse<T> {
  conteudo: T[];
  totalPaginas: number;
  totalElementos: number;
}

/**
 * Busca a lista de cursos com filtros.
 */
export async function getCourses(
  searchTerm?: string,
  areaId?: number | null,
  direction: "asc" | "desc" = "desc",
  visivel: boolean | null = null,
  enrolled: boolean | null = null,
  sortBy: string | null = null,
  status: CourseStatus | null = null
) {
  const params = new URLSearchParams();
  
  // 2. VOLTAMOS para os nomes em INGLÊS que o seu backend espera
  if (searchTerm) params.append("name", searchTerm); 
  if (areaId) params.append("knowledgeAreaId", String(areaId));
  if (enrolled != null) params.append("enrolled", String(enrolled));
  if (sortBy) params.append("sortBy", sortBy);
  if (status) params.append("status", status);
  
  // Mapeamos a variável 'visivel' (do front) para 'visible' (do back)
  if (visivel !== null) params.append("visible", String(visivel));
  
  params.append("direction", direction);
  params.append("size", "100");

  return apiRequest<PaginatedResponse<Course>>(`/courses?${params.toString()}`);
}

/**
 * Cursos do professor logado, em qualquer situação.
 */
export async function getMyTaughtCourses() {
  return apiRequest<PaginatedResponse<Course>>("/courses?mine=true&direction=desc&size=100");
}

export async function countCoursesInReview(): Promise<number> {
  const data = await apiRequest<PaginatedResponse<Course>>("/courses?status=analise&size=1");
  return data.totalElementos;
}

export async function requestCourseReview(id: number) {
  return apiRequest<CourseDetails>(`/courses/${id}/review-request`, { method: "POST" });
}

export async function cancelCourseReview(id: number) {
  return apiRequest<CourseDetails>(`/courses/${id}/review-request`, { method: "DELETE" });
}

/**
 * Aprovar publica o curso. Reprovar devolve ao professor com o motivo.
 */
export async function reviewCourse(id: number, status: "aprovado" | "reprovado", motivo?: string) {
  return apiRequest<CourseDetails>(`/courses/${id}/review`, {
    method: "PATCH",
    body: JSON.stringify({ status, motivo }),
  });
}

/**
 * Busca todas as áreas de conhecimento.
 */
export async function getKnowledgeAreas() {
  const params = new URLSearchParams({ size: "100", active: "true" });
  return apiRequest<PaginatedResponse<KnowledgeArea>>(`/knowledge-area?${params.toString()}`);
}

/**
 * Faz o upload da thumbnail de um curso.
 */
export async function uploadCourseThumbnail(courseId: number, thumbnail: File) {
  const formData = new FormData();
  formData.append("thumbnail", thumbnail);

  return apiRequest(`/courses/${courseId}/thumbnail`, {
    method: "POST",
    body: formData,
  });
}

export interface LessonSummary {
  id: number;
  titulo: string;
  descricao: string;
  urlVideo: string;
  ordemAula: number;
  miniatura?: string | null;
  concluido?: boolean;
  assistida?: boolean;
  duracaoSegundos: number | null;
}

export interface CourseDetails {
  campus: { id: number; nome: string } | null;
  id: number;
  nome: string;
  descricao: string;
  nomeProfessor: string;
  miniatura: string | null;
  cargaHoraria: number;
  visivel: boolean;
  situacao: CourseStatus;
  motivoDevolucao: string | null;
  areaConhecimento: { id: number; nome: string };
  aulas: LessonSummary[];

  inscricaoInfo?: {
    inscricaoId: number;
    estaInscrito: boolean;
    concluido: boolean;
    inscritoEm: string;
    concluidoEm: string | null;
    totalAulas: number;
    aulasConcluidas: number;
    certificateStatus?: 'analise' | 'aprovado' | 'reprovado';
    certificateStatusDescription?: string;
  };
}

export interface CourseUpdatePayload {
  nome: string;
  descricao: string;
  cargaHoraria: number;
  nomeProfessor: string;
  areaConhecimentoId: number;
  campusId?: number;
  visivel?: boolean;
}

export async function patchCourseVisibility(id: number | string, visivel: boolean) {
  return apiRequest<CourseDetails>(`/courses/${id}`, {
      method: 'PATCH',
      body: JSON.stringify({ visivel }),
  });
}

/**
 * Busca os detalhes completos de um único curso.
 */
export async function getCourseDetails(id: string | number): Promise<CourseDetails> {
  return apiRequest<CourseDetails>(`/courses/${id}`);
}

/**
 * Atualiza os dados de um curso existente.
 */
export async function updateCourse(id: string | number, courseData: CourseUpdatePayload) {
    return apiRequest<CourseDetails>(`/courses/${id}`, {
        method: 'PUT',
        body: JSON.stringify(courseData),
    });
}