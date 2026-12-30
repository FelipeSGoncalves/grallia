import type { CourseStatus } from "@/services/courseService";

/** Nome e cor da situação, como o professor e a administração a veem. */
export function courseStatusTag({ situacao, visivel }: { situacao: CourseStatus; visivel: boolean }) {
  if (visivel) return { label: "Publicado", color: "green" };
  switch (situacao) {
    case "rascunho": return { label: "Rascunho", color: "default" };
    case "analise": return { label: "Em análise", color: "gold" };
    case "reprovado": return { label: "Devolvido", color: "red" };
    default: return { label: "Fora do catálogo", color: "default" };
  }
}
