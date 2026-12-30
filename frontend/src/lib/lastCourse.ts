const KEY = "ultimo-curso";

/** Guarda neste navegador o último curso aberto pelo aluno, para o painel começar por ele. */
export function saveLastCourse(courseId: number | string) {
  try {
    localStorage.setItem(KEY, String(courseId));
  } catch {
    // Sem armazenamento, o painel começa pela inscrição mais recente
  }
}

export function getLastCourse(): number | null {
  try {
    return Number(localStorage.getItem(KEY)) || null;
  } catch {
    return null;
  }
}
