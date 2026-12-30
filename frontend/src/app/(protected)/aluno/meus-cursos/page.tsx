"use client";

import { useState, useEffect, useMemo } from "react";
import {
  Row,
  Col,
  Input,
  Select,
  Typography,
  Spin,
  Empty,
  App,
} from "antd";
import styles from "./MeusCursosPage.module.css";

import { getKnowledgeAreas, KnowledgeArea } from "@/services/courseService";
import { getMyCourses } from "@/services/enrollmentService";
import CourseCard, { CourseGrid } from "@/components/course/CourseCard";

const { Title } = Typography;
const { Search } = Input;

interface MyCourse {
  enrollmentId: number;
  cursoId: number;
  nome: string;
  nomeProfessor: string;
  miniatura: string | null;
  cargaHoraria: number;
  concluido: boolean;
  campus: { id: number; nome: string } | null;
  areaConhecimento: { id: number; nome: string };
}

export default function MeusCursosPage() {
  const { message } = App.useApp();
  const [courses, setCourses] = useState<MyCourse[]>([]);
  const [knowledgeAreas, setKnowledgeAreas] = useState<KnowledgeArea[]>([]);
  const [loading, setLoading] = useState<boolean>(true);
  const [searchTerm, setSearchTerm] = useState<string>("");
  const [areaId, setAreaId] = useState<number | null>(null);
  const [status, setStatus] = useState<boolean | null>(null);
  const [direction, setDirection] = useState<"desc" | "asc">("desc");

  // Busca as áreas de conhecimento
  useEffect(() => {
    const fetchAreas = async () => {
      try {
        const data = await getKnowledgeAreas();
        setKnowledgeAreas(data.conteudo || []);
      } catch {
        console.error("Erro ao carregar áreas");
      }
    };
    fetchAreas();
  }, []);

  // Busca os cursos do aluno
  useEffect(() => {
    const fetchCourses = async () => {
      setLoading(true);
      try {
        // Passamos apenas termo, status e direção para o backend
        const data = await getMyCourses(searchTerm, status, direction);
        setCourses(data.conteudo || []);
      } catch {
        message.error("Não foi possível carregar seus cursos.");
        setCourses([]);
      } finally {
        setLoading(false);
      }
    };
    fetchCourses();
    // 1. IMPORTANTE: Removemos 'areaId' das dependências.
    // O filtro de área será feito localmente, não precisa refazer a requisição.
  }, [searchTerm, status, direction, message]);

  // 2. IMPORTANTE: Filtro Client-Side para a Área
  const filteredCourses = useMemo(() => {
    if (!areaId) return courses; // Se não tem área selecionada, retorna tudo que veio do back
    
    // Converte para String para garantir comparação segura (caso venha number/string misturado)
    return courses.filter(
      (c) => String(c.areaConhecimento?.id) === String(areaId)
    );
  }, [courses, areaId]);

  return (
    <div className={styles.container}>
      <Title level={2}>Meus cursos</Title>

      <div className={styles.filterBar}>
        <Row gutter={[16, 16]} align="bottom">
          <Col xs={24} md={12} lg={8}>
            <label>Pesquisar por nome</label>
            <Search
              placeholder="Digite o nome do curso"
              onSearch={(value) => setSearchTerm(value)}
              enterButton
              size="large"
              allowClear
            />
          </Col>
          <Col xs={24} md={6} lg={6}>
            <label>Filtrar por status</label>
            <Select
              allowClear
              placeholder="Todos"
              style={{ width: "100%" }}
              onChange={(value) => setStatus(value ?? null)}
              size="large"
              options={[
                { value: false, label: "Em andamento" },
                { value: true, label: "Concluídos" },
              ]}
            />
          </Col>
          <Col xs={24} md={6} lg={5}>
            <label>Filtrar por área</label>
            <Select
              allowClear
              placeholder="Todas as áreas"
              style={{ width: "100%" }}
              // Garante que limpa o valor corretamente
              onChange={(value) => setAreaId(value || null)}
              size="large"
              options={knowledgeAreas.map((area) => ({
                value: area.id,
                label: area.name,
              }))}
            />
          </Col>
          <Col xs={24} md={6} lg={5}>
            <label>Ordenar por</label>
            <Select
              value={direction}
              style={{ width: "100%" }}
              onChange={(value) => setDirection(value)}
              size="large"
              options={[
                { value: "desc", label: "Mais Recentes" },
                { value: "asc", label: "Mais Antigos" },
              ]}
            />
          </Col>
        </Row>
      </div>
      {loading ? (
        <div className={styles.spinContainer}>
          <Spin size="large" />
        </div>
      ) : filteredCourses.length === 0 ? (
        <Empty description="Nenhum curso encontrado." />
      ) : (
        <CourseGrid>
          {filteredCourses.map((course) => (
            <CourseCard
              key={course.enrollmentId}
              course={{ ...course, id: course.cursoId }}
              href={`/aluno/cursos/${course.cursoId}`}
              concluido={course.concluido}
            />
          ))}
        </CourseGrid>
      )}
    </div>
  );
}