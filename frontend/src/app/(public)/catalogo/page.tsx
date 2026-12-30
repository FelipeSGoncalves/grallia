"use client";

import { Suspense } from "react";

import CourseExplorer from "@/components/course/CourseExplorer";
import { useAuth } from "@/hooks/useAuth";

import styles from "./page.module.css";

export default function CatalogoCursos() {
  const { user } = useAuth();

  return (
    <section className={styles.wrapper}>
      <h1 className={styles.title}>Catálogo de cursos</h1>
      <Suspense>
        <CourseExplorer basePath={user && user.role !== "ADMIN" ? "/aluno/cursos" : "/curso"} />
      </Suspense>
    </section>
  );
}
