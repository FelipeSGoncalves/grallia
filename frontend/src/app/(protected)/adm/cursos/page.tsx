"use client";

import { Suspense, useState, useEffect } from "react";
import { useSearchParams } from "next/navigation";
import { Row, Col, Input, Select, Typography, Spin, Empty, App, Tag } from "antd";
import styles from "./CursosPage.module.css";

import { getCourses, getKnowledgeAreas, Course, CourseStatus, KnowledgeArea } from "@/services/courseService";
import { courseStatusTag } from "@/lib/courseStatus";
import CourseCard, { CourseGrid } from "@/components/course/CourseCard";

const { Title } = Typography;
const { Search } = Input;

function CourseList() {
  const { message } = App.useApp(); 
  const [courses, setCourses] = useState<Course[]>([]);
  const [knowledgeAreas, setKnowledgeAreas] = useState<KnowledgeArea[]>([]);
  const [loading, setLoading] = useState<boolean>(true);
  const [searchTerm, setSearchTerm] = useState<string>("");
  const [areaId, setAreaId] = useState<number | null>(null);
  // O painel abre esta página já filtrada, com ?situacao=analise
  const [status, setStatus] = useState<CourseStatus | null>(useSearchParams().get("situacao") as CourseStatus | null);
  const [direction, setDirection] = useState<"desc" | "asc">("desc"); 

  useEffect(() => {
    const fetchAreas = async () => {
      try {
        const data = await getKnowledgeAreas();
        setKnowledgeAreas(data.conteudo || []);
      } catch {
        message.error("Não foi possível carregar as áreas de conhecimento.");
      }
    };
    fetchAreas();
  }, [message]);

  useEffect(() => {
    const fetchCourses = async () => {
      setLoading(true);
      try {
        const data = await getCourses(searchTerm, areaId, direction, null, null, null, status);
        setCourses(data.conteudo || []);
      } catch {
        message.error("Não foi possível carregar os cursos.");
        setCourses([]);
      } finally {
        setLoading(false);
      }
    };
    fetchCourses();
  }, [searchTerm, areaId, direction, status, message]);

  const handleSearch = (value: string) => setSearchTerm(value);
  const handleAreaChange = (value: number) => setAreaId(value);
  const handleSortChange = (value: "desc" | "asc") => setDirection(value);

  return (
    <div className={styles.container}>
      <Title level={2}>Catálogo de Cursos (Admin)</Title>
      <div className={styles.filterBar}>
        <Row gutter={[16, 16]} align="bottom">
          <Col xs={24} md={12} lg={9}>
            <label>Pesquisar por nome</label>
            <Search placeholder="Digite o nome do curso" onSearch={handleSearch} enterButton size="large"/>
          </Col>
          <Col xs={24} md={12} lg={5}>
            <label>Filtrar por área</label>
            <Select allowClear placeholder="Todas as áreas" style={{ width: "100%" }} onChange={handleAreaChange} size="large" options={knowledgeAreas.map((area) => ({ value: area.id, label: area.name, }))}/>
          </Col>
          <Col xs={24} md={6} lg={5}>
            <label>Situação</label>
            <Select allowClear placeholder="Todas" value={status} onChange={(value) => setStatus(value ?? null)} style={{ width: "100%" }} size="large" options={[{ value: "analise", label: "Em análise" }, { value: "rascunho", label: "Rascunhos" }, { value: "reprovado", label: "Devolvidos" }, { value: "aprovado", label: "Aprovados" }]}/>
          </Col>
          <Col xs={24} md={6} lg={5}>
            <label>Ordenar por</label>
            <Select value={direction} style={{ width: "100%" }} onChange={handleSortChange} size="large" options={[{ value: "desc", label: "Mais Recentes" },{ value: "asc", label: "Mais Antigos" },]}/>
          </Col>
        </Row>
      </div>
      {loading ? (
        <div className={styles.spinContainer}>
          <Spin size="large" />
        </div>
      ) : courses.length === 0 ? (
        <Empty description="Nenhum curso encontrado." />
      ) : (
        <CourseGrid>
          {courses.map((course) => {
            const { label, color } = courseStatusTag(course);
            return <CourseCard key={course.id} course={course} href={`/adm/cursos/${course.id}`} tag={<Tag color={color} style={{ margin: 0 }}>{label}</Tag>} />;
          })}
        </CourseGrid>
      )}
    </div>
  );
}

export default function CursosPage() {
  return (
    <Suspense>
      <CourseList />
    </Suspense>
  );
}
