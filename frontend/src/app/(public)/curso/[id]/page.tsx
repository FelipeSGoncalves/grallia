"use client";

import { useState, useEffect } from "react";
import { App, Button, Empty, Spin } from "antd";
import { useParams, useRouter } from "next/navigation";
import Link from "next/link";
import styles from "./page.module.css";

import { getCourseDetails, CourseDetails } from "@/services/courseService";
import CourseView from "@/components/course/CourseView";

export default function PublicCoursePage() {
  const { message } = App.useApp();
  const [course, setCourse] = useState<CourseDetails | null>(null);
  const [loading, setLoading] = useState(true);

  const params = useParams();
  const router = useRouter();
  const id = params.id as string;

  useEffect(() => {
    if (!id) return;
    const fetchDetails = async () => {
      setLoading(true);
      try {
        const data = await getCourseDetails(id);
        // Garante que o curso só seja exibido se estiver marcado como visível no backend
        if (!data.visivel) {
          throw new Error("Curso não disponível");
        }
        // Ordena as aulas antes de exibir
        if (data.aulas) {
          data.aulas.sort((a, b) => a.ordemAula - b.ordemAula);
        }
        setCourse(data);
      } catch {
        message.error("Curso não encontrado ou indisponível.");
        router.push("/catalogo"); // Redireciona para o catálogo se o curso não for público
      } finally {
        setLoading(false);
      }
    };
    fetchDetails();
  }, [id, router, message]);

  if (loading) {
    return <div className={styles.container} style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', minHeight: '60vh' }}><Spin size="large" /></div>;
  }

  if (!course) {
    return <div className={styles.container}><Empty description="Curso não encontrado." /></div>;
  }

  return (
    <div className={styles.container}>
      <CourseView
        course={course}
        catalogPath="/catalogo"
        actions={
          <>
            <Link href={`/auth/login?redirect=/aluno/cursos/${id}`}>
              <Button type="primary" size="large">Entrar para se inscrever</Button>
            </Link>
            <Link href="/auth/cadastro">
              <Button size="large">Ainda não tenho cadastro</Button>
            </Link>
          </>
        }
      />
    </div>
  );
}
