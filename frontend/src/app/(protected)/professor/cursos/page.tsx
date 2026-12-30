"use client";

import { useEffect, useState } from "react";
import { App, Button, Empty, Spin, Tag } from "antd";
import { PlusOutlined } from "@ant-design/icons";
import Link from "next/link";

import CourseCard, { CourseGrid } from "@/components/course/CourseCard";
import { courseStatusTag } from "@/lib/courseStatus";
import { Course, getMyTaughtCourses } from "@/services/courseService";

import styles from "./page.module.css";

export default function CursosDoProfessorPage() {
  const { message } = App.useApp();
  const [courses, setCourses] = useState<Course[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    getMyTaughtCourses()
      .then((data) => setCourses(data.conteudo))
      .catch(() => message.error("Não foi possível carregar os seus cursos."))
      .finally(() => setLoading(false));
  }, [message]);

  const createButton = (
    <Link href="/professor/criar-curso">
      <Button type="primary" size="large" icon={<PlusOutlined />}>Criar curso</Button>
    </Link>
  );

  return (
    <div>
      <div className={styles.header}>
        <h1>Cursos que ensino</h1>
        {courses.length > 0 && createButton}
      </div>

      {loading ? (
        <Spin size="large" />
      ) : courses.length === 0 ? (
        <Empty description="Você ainda não criou nenhum curso.">{createButton}</Empty>
      ) : (
        <CourseGrid>
          {courses.map((course) => {
            const { label, color } = courseStatusTag(course);
            return <CourseCard key={course.id} course={course} href={`/professor/cursos/${course.id}`} tag={<Tag color={color} style={{ margin: 0 }}>{label}</Tag>} />;
          })}
        </CourseGrid>
      )}
    </div>
  );
}
