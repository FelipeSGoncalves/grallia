import { CheckCircleFilled, ClockCircleOutlined } from "@ant-design/icons";
import Link from "next/link";

import { getAreaStyle } from "@/lib/areas";
import { formatHours } from "@/lib/formatHours";

import CourseCover from "./CourseCover";
import styles from "./CourseCard.module.css";

export type CourseCardData = {
  id: number;
  nome: string;
  miniatura: string | null;
  cargaHoraria: number;
  areaConhecimento: { id: number; nome: string };
};

type CourseCardProps = {
  course: CourseCardData;
  href: string;
  /** Só para cursos em que o aluno está inscrito */
  concluido?: boolean;
  /** Etiqueta com a situação, nas telas de quem cuida do curso */
  tag?: React.ReactNode;
};

export default function CourseCard({ course, href, concluido, tag }: CourseCardProps) {
  return (
    <Link href={href} className={styles.card}>
      <CourseCover course={course} />
      <div className={styles.content}>
        <span className={styles.area} data-area={getAreaStyle(course.areaConhecimento).cor}>
          {course.areaConhecimento.nome}
        </span>
        <h3 className={styles.name} title={course.nome}>{course.nome}</h3>
        <div className={styles.footer}>
          <span><ClockCircleOutlined /> {formatHours(course.cargaHoraria)}</span>
          {tag}
          {concluido !== undefined && (
            concluido
              ? <span className={styles.done}><CheckCircleFilled /> Concluído</span>
              : <span className={styles.ongoing}>Em andamento</span>
          )}
        </div>
      </div>
    </Link>
  );
}

export function CourseGrid({ children }: { children: React.ReactNode }) {
  return <div className={styles.grid}>{children}</div>;
}
