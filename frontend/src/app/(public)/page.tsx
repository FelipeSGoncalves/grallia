"use client";

import { useEffect, useState } from "react";
import { App, Button, Empty, Input, Spin } from "antd";
import { ArrowRightOutlined, SearchOutlined } from "@ant-design/icons";
import Image from "next/image";
import Link from "next/link";
import { useRouter } from "next/navigation";
import styles from "./HomePage.module.css";

import { getCourses, Course } from "@/services/courseService";
import CourseCard, { CourseGrid } from "@/components/course/CourseCard";
import heroImage from "@/assets/pessoasLogin.png";

const MAX_COURSES = 8;

export default function HomePage() {
  const { message } = App.useApp();
  const router = useRouter();
  const [courses, setCourses] = useState<Course[]>([]);
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState("");

  useEffect(() => {
    // Cursos mais recentes que estão visíveis para o público
    getCourses(undefined, null, "desc", true)
      .then((data) => setCourses((data.conteudo || []).slice(0, MAX_COURSES)))
      .catch(() => message.error("Não foi possível carregar os cursos."))
      .finally(() => setLoading(false));
  }, [message]);

  const handleSearch = (event: React.FormEvent) => {
    event.preventDefault();
    const term = search.trim();
    router.push(term ? `/catalogo?busca=${encodeURIComponent(term)}` : "/catalogo");
  };

  return (
    <>
      <section className={styles.hero}>
        <div className={styles.heroInner}>
          <div className={styles.heroText}>
            <h1>Aprenda de graça e saia com certificado</h1>
            <p>
              Cursos abertos em vídeo, para fazer no seu ritmo. Ao concluir, você pode receber um certificado
              digital que qualquer pessoa consegue conferir.
            </p>
            <form role="search" className={styles.search} onSubmit={handleSearch}>
              <Input
                size="large"
                aria-label="Buscar cursos"
                placeholder="O que você quer aprender?"
                prefix={<SearchOutlined />}
                value={search}
                onChange={(event) => setSearch(event.target.value)}
              />
              <Button htmlType="submit" type="primary" size="large" className={styles.searchButton}>Buscar</Button>
            </form>
          </div>
          <div className={styles.heroImage}>
            <Image src={heroImage} alt="" priority fill sizes="(max-width: 991px) 100vw, 560px" />
          </div>
        </div>
      </section>

      <section className={styles.courses}>
        <div className={styles.sectionHeader}>
          <h2>Cursos para começar</h2>
          <Link href="/catalogo">Ver todos <ArrowRightOutlined /></Link>
        </div>
        {loading ? (
          <div className={styles.loading}><Spin size="large" /></div>
        ) : courses.length === 0 ? (
          <Empty description="Nenhum curso disponível no momento." />
        ) : (
          <CourseGrid>
            {courses.map((course) => (
              <CourseCard key={course.id} course={course} href={`/curso/${course.id}`} />
            ))}
          </CourseGrid>
        )}
      </section>

      <section className={styles.verify}>
        <div>
          <h2>Recebeu um certificado?</h2>
          <p>Confira pelo código ou pelo arquivo PDF se ele é verdadeiro. Não precisa de conta.</p>
        </div>
        <Link href="/verificar-certificado"><Button size="large">Verificar certificado</Button></Link>
      </section>
    </>
  );
}
