import { ReactNode } from "react";
import { Breadcrumb } from "antd";
import { CheckCircleFilled, LockOutlined, PlayCircleOutlined } from "@ant-design/icons";
import Link from "next/link";

import type { CourseDetails, LessonSummary } from "@/services/courseService";
import { formatDuration } from "@/lib/formatDuration";
import { formatHours } from "@/lib/formatHours";

import CourseCover from "./CourseCover";
import styles from "./CourseView.module.css";

type CourseViewProps = {
  course: CourseDetails;
  catalogPath: string;
  /** Botões ao lado da apresentação */
  actions: ReactNode;
  progress?: ReactNode;
  /** Endereço da aula. Sem ele, as aulas aparecem bloqueadas */
  lessonHref?: (lesson: LessonSummary) => string;
};

/** Página de apresentação do curso, usada na área pública e na do aluno. */
export default function CourseView({ course, catalogPath, actions, progress, lessonHref }: CourseViewProps) {
  const facts = [
    ["Professor", course.nomeProfessor],
    ["Carga horária", formatHours(course.cargaHoraria)],
    ["Área", course.areaConhecimento.nome],
    ["Campus", course.campus?.nome],
  ].filter(([, value]) => value);

  const renderLesson = (lesson: LessonSummary) => (
    <>
      <span className={styles.lessonIcon}>
        {!lessonHref ? <LockOutlined /> : lesson.concluido ? <CheckCircleFilled className={styles.done} aria-label="Concluída" /> : <PlayCircleOutlined />}
      </span>
      <span className={styles.lessonTitle}>{lesson.ordemAula}. {lesson.titulo}</span>
      {lesson.duracaoSegundos ? <span className={styles.lessonTime}>{formatDuration(lesson.duracaoSegundos)}</span> : null}
    </>
  );

  return (
    <div className={styles.container}>
      <Breadcrumb items={[{ title: <Link href={catalogPath}>Catálogo de cursos</Link> }, { title: course.nome }]} />

      <div className={styles.intro}>
        <div>
          <h1>{course.nome}</h1>
          <p className={styles.description}>{course.descricao}</p>
          <dl className={styles.facts}>
            {facts.map(([label, value]) => (
              <div key={label}>
                <dt>{label}</dt>
                <dd>{value}</dd>
              </div>
            ))}
          </dl>
        </div>
        <aside className={styles.side}>
          <CourseCover course={course} />
          <div className={styles.actions}>
            {progress}
            {actions}
          </div>
        </aside>
      </div>

      <section>
        <h2>Aulas</h2>
        {course.aulas?.length ? (
          <ol className={styles.lessons}>
            {course.aulas.map((lesson) => (
              <li key={lesson.id}>
                {lessonHref
                  ? <Link href={lessonHref(lesson)} className={styles.lesson}>{renderLesson(lesson)}</Link>
                  : <div className={styles.lesson}>{renderLesson(lesson)}</div>}
              </li>
            ))}
          </ol>
        ) : (
          <p className={styles.description}>As aulas deste curso serão disponibilizadas em breve.</p>
        )}
      </section>
    </div>
  );
}
