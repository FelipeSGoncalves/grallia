"use client";

import { useEffect, useState } from "react";
import { App, Button, Spin } from "antd";
import { ArrowRightOutlined, PlayCircleFilled } from "@ant-design/icons";
import Link from "next/link";
import styles from "./DashboardPage.module.css";

import { getCourseDetails, getCourses, Course, CourseDetails } from "@/services/courseService";
import { getMyCourses } from "@/services/enrollmentService";
import { useAuth } from "@/hooks/useAuth";
import { getLastCourse } from "@/lib/lastCourse";
import CourseCard, { CourseGrid } from "@/components/course/CourseCard";
import CourseCover from "@/components/course/CourseCover";
import ProgressBar from "@/components/course/ProgressBar";

// Cada curso em andamento pede os detalhes ao backend, então o painel mostra só os primeiros
const MAX_IN_PROGRESS = 4;
const MAX_SUGGESTIONS = 4;

function getNextLesson(course: CourseDetails) {
  const lessons = [...(course.aulas || [])].sort((a, b) => a.ordemAula - b.ordemAula);
  return lessons.find((lesson) => !lesson.concluido);
}

function getNextLink(course: CourseDetails) {
  const next = getNextLesson(course);
  return next ? `/aluno/cursos/${course.id}/aula/${next.id}` : `/aluno/cursos/${course.id}`;
}

export default function AlunoDashboardPage() {
  const { message } = App.useApp();
  const { user } = useAuth();
  const [inProgress, setInProgress] = useState<CourseDetails[]>([]);
  const [suggestions, setSuggestions] = useState<Course[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchInProgress = async () => {
      try {
        const data = await getMyCourses(undefined, false, "desc");
        const lastCourse = getLastCourse();
        const ids = (data.conteudo || [])
          .map((course) => course.cursoId)
          .sort((a, b) => Number(b === lastCourse) - Number(a === lastCourse))
          .slice(0, MAX_IN_PROGRESS);
        setInProgress(await Promise.all(ids.map(getCourseDetails)));
      } catch {
        message.error("Não foi possível carregar os cursos em andamento.");
      } finally {
        setLoading(false);
      }
    };

    const fetchSuggestions = async () => {
      try {
        const data = await getCourses(undefined, null, "desc", true, false, "popularidade");
        setSuggestions((data.conteudo || []).slice(0, MAX_SUGGESTIONS));
      } catch {
        message.error("Não foi possível carregar as sugestões de cursos.");
      }
    };

    fetchInProgress();
    fetchSuggestions();
  }, [message]);

  const [current, ...others] = inProgress;
  const nextLesson = current && getNextLesson(current);
  const started = !!current?.inscricaoInfo?.aulasConcluidas;
  const firstName = user?.fullName.split(" ")[0];

  return (
    <div className={styles.container}>
      <h1>{firstName ? `Olá, ${firstName}` : "Olá"}</h1>

      {loading ? (
        <div className={styles.loading}><Spin size="large" /></div>
      ) : current ? (
        <section className={styles.resume}>
          <CourseCover course={current} className={styles.resumeCover} />
          <div className={styles.resumeContent}>
            <h2>{started ? "Continue de onde parou" : "Comece por aqui"}</h2>
            <p className={styles.resumeCourse}>{current.nome}</p>
            {current.aulas?.length === 0 && <p className={styles.resumeLesson}>As aulas deste curso ainda não foram publicadas.</p>}
            {nextLesson && <p className={styles.resumeLesson}>{started ? "Próxima aula" : "Primeira aula"}: {nextLesson.titulo}</p>}
            {!!current.inscricaoInfo?.totalAulas && (
              <ProgressBar
                className={styles.resumeProgress}
                done={current.inscricaoInfo.aulasConcluidas}
                total={current.inscricaoInfo.totalAulas}
              />
            )}
            <Link href={getNextLink(current)} className={styles.resumeButton}>
              <PlayCircleFilled /> {nextLesson ? (started ? "Assistir próxima aula" : "Assistir primeira aula") : "Abrir curso"}
            </Link>
          </div>
        </section>
      ) : (
        <section className={styles.empty}>
          <h2>Escolha seu primeiro curso</h2>
          <p>Depois da inscrição, a próxima aula aparece aqui.</p>
          <Link href="/aluno/cursos"><Button type="primary" size="large">Ver catálogo</Button></Link>
        </section>
      )}

      {others.length > 0 && (
        <section>
          <div className={styles.sectionHeader}>
            <h2>Outros cursos em andamento</h2>
            <Link href="/aluno/meus-cursos">Ver todos <ArrowRightOutlined /></Link>
          </div>
          <div className={styles.others}>
            {others.map((course) => (
              <Link key={course.id} href={getNextLink(course)} className={styles.other}>
                <CourseCover course={course} className={styles.otherCover} />
                <div>
                  <h3>{course.nome}</h3>
                  {!!course.inscricaoInfo?.totalAulas && (
                    <ProgressBar done={course.inscricaoInfo.aulasConcluidas} total={course.inscricaoInfo.totalAulas} />
                  )}
                </div>
              </Link>
            ))}
          </div>
        </section>
      )}

      {suggestions.length > 0 && (
        <section>
          <div className={styles.sectionHeader}>
            <h2>Para você conhecer</h2>
            <Link href="/aluno/cursos">Ver catálogo <ArrowRightOutlined /></Link>
          </div>
          <CourseGrid>
            {suggestions.map((course) => (
              <CourseCard key={course.id} course={course} href={`/aluno/cursos/${course.id}`} />
            ))}
          </CourseGrid>
        </section>
      )}
    </div>
  );
}
