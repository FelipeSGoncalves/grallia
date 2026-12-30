"use client";

import { Suspense } from "react";
import { Typography } from "antd";

import CourseExplorer from "@/components/course/CourseExplorer";

export default function CatalogoPage() {
  return (
    <div>
      <Typography.Title level={2}>Catálogo de cursos</Typography.Title>
      <Suspense>
        <CourseExplorer basePath="/aluno/cursos" />
      </Suspense>
    </div>
  );
}
