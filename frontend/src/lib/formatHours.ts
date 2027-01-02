/** Carga horária por extenso: "1 hora", "40 horas". */
export function formatHours(hours: number | string | undefined) {
  if (hours === undefined) return "";
  return `${hours} ${Number(hours) === 1 ? "hora" : "horas"}`;
}
