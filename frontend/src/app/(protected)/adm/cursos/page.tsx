"use client";

import { useState, useEffect } from "react";
import { Row, Col, Input, Select, Typography, Spin, Empty, App } from "antd";
import styles from "./CursosPage.module.css";

import { getCourses, getKnowledgeAreas, Course, KnowledgeArea } from "@/services/courseService";
import CourseCard, { CourseGrid } from "@/components/course/CourseCard";

const { Title } = Typography;
const { Search } = Input;

export default function CursosPage() {
  const { message } = App.useApp(); 
  const [courses, setCourses] = useState<Course[]>([]);
  const [knowledgeAreas, setKnowledgeAreas] = useState<KnowledgeArea[]>([]);
  const [loading, setLoading] = useState<boolean>(true);
  const [searchTerm, setSearchTerm] = useState<string>("");
  const [areaId, setAreaId] = useState<number | null>(null);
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
        const data = await getCourses(searchTerm, areaId, direction);
        setCourses(data.conteudo || []);
      } catch {
        message.error("Não foi possível carregar os cursos.");
        setCourses([]);
      } finally {
        setLoading(false);
      }
    };
    fetchCourses();
  }, [searchTerm, areaId, direction, message]);

  const handleSearch = (value: string) => setSearchTerm(value);
  const handleAreaChange = (value: number) => setAreaId(value);
  const handleSortChange = (value: "desc" | "asc") => setDirection(value);

  return (
    <div className={styles.container}>
      <Title level={2}>Catálogo de Cursos (Admin)</Title>
      <div className={styles.filterBar}>
        <Row gutter={[16, 16]} align="bottom">
          <Col xs={24} md={12} lg={10}>
            <label>Pesquisar por nome</label>
            <Search placeholder="Digite o nome do curso" onSearch={handleSearch} enterButton size="large"/>
          </Col>
          <Col xs={24} md={6} lg={7}>
            <label>Filtrar por área</label>
            <Select allowClear placeholder="Todas as áreas" style={{ width: "100%" }} onChange={handleAreaChange} size="large" options={knowledgeAreas.map((area) => ({ value: area.id, label: area.name, }))}/>
          </Col>
          <Col xs={24} md={6} lg={7}>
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
          {courses.map((course) => (
            <CourseCard key={course.id} course={course} href={`/adm/cursos/${course.id}`} />
          ))}
        </CourseGrid>
      )}
    </div>
  );
}