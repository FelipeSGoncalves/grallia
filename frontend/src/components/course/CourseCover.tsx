import Image from "next/image";

import { getAreaStyle } from "@/lib/areas";

import styles from "./CourseCover.module.css";

type CourseCoverProps = {
  course: {
    id: number;
    miniatura: string | null;
    areaConhecimento: { id: number; nome: string };
  };
  className?: string;
};

// O recorte muda com o curso, para dois cursos da mesma área não terem capas iguais
const formas = [
  "M0 180 V120 C60 60 150 50 200 180 Z M190 180 C200 90 260 40 320 40 V180 Z",
  "M320 0 V110 C250 130 180 90 170 0 Z M0 180 V60 C70 70 110 110 120 180 Z",
  "M0 0 H140 C140 80 80 130 0 130 Z M320 180 H150 C160 110 230 70 320 80 Z",
];

/** Capa do curso: a foto cadastrada ou, sem ela, a cor e o ícone da área. */
export default function CourseCover({ course, className }: CourseCoverProps) {
  const { cor, Icon } = getAreaStyle(course.areaConhecimento);

  return (
    <div className={`${styles.cover} ${className ?? ""}`} data-area={cor}>
      {course.miniatura ? (
        <Image src={course.miniatura} alt="" fill sizes="(max-width: 575px) 100vw, 360px" />
      ) : (
        <>
          <svg viewBox="0 0 320 180" preserveAspectRatio="none" aria-hidden="true">
            <path d={formas[course.id % formas.length]} />
          </svg>
          <Icon className={styles.icon} aria-hidden="true" />
        </>
      )}
    </div>
  );
}
