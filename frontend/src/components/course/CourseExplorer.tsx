"use client";

import { useEffect, useMemo, useState } from "react";
import { App, Empty, Input, Select, Spin } from "antd";
import { SearchOutlined } from "@ant-design/icons";
import { useSearchParams } from "next/navigation";

import { Course, getCourses, getKnowledgeAreas, KnowledgeArea } from "@/services/courseService";
import { getAreaStyle } from "@/lib/areas";

import CourseCard, { CourseGrid } from "./CourseCard";
import styles from "./CourseExplorer.module.css";

const ordens: Record<string, { label: string; compare: (a: Course, b: Course) => number }> = {
  newest: { label: "Mais recentes", compare: (a, b) => b.id - a.id },
  oldest: { label: "Mais antigos", compare: (a, b) => a.id - b.id },
  workload_desc: { label: "Maior carga horária", compare: (a, b) => b.cargaHoraria - a.cargaHoraria },
  workload_asc: { label: "Menor carga horária", compare: (a, b) => a.cargaHoraria - b.cargaHoraria },
  az: { label: "Nome (A-Z)", compare: (a, b) => a.nome.localeCompare(b.nome) },
  za: { label: "Nome (Z-A)", compare: (a, b) => b.nome.localeCompare(a.nome) },
};

const SEARCH_DELAY_MS = 300;

/** Busca de cursos, usada no catálogo público e no do aluno. Aceita ?busca= e ?area= no endereço. */
export default function CourseExplorer({ basePath }: { basePath: string }) {
  const { message } = App.useApp();
  const params = useSearchParams();
  const [text, setText] = useState(params.get("busca") ?? "");
  const [search, setSearch] = useState(text);
  const [areaId, setAreaId] = useState<number | null>(Number(params.get("area")) || null);
  const [order, setOrder] = useState("newest");
  const [areas, setAreas] = useState<KnowledgeArea[]>([]);
  const [courses, setCourses] = useState<Course[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    getKnowledgeAreas()
      .then((data) => setAreas(data.conteudo || []))
      .catch(() => message.error("Não foi possível carregar as áreas."));
  }, [message]);

  useEffect(() => {
    const timer = setTimeout(() => setSearch(text.trim()), SEARCH_DELAY_MS);
    return () => clearTimeout(timer);
  }, [text]);

  useEffect(() => {
    // Uma resposta atrasada de um filtro antigo não pode substituir a do atual
    let current = true;
    setLoading(true);
    getCourses(search, areaId, "desc", true)
      .then((data) => current && setCourses(data.conteudo || []))
      .catch(() => current && message.error("Não foi possível carregar os cursos."))
      .finally(() => current && setLoading(false));
    return () => {
      current = false;
    };
  }, [search, areaId, message]);

  const sorted = useMemo(() => [...courses].sort(ordens[order].compare), [courses, order]);

  return (
    <div className={styles.explorer}>
      <div className={styles.controls}>
        <Input
          size="large"
          allowClear
          aria-label="Buscar cursos"
          placeholder="O que você quer aprender?"
          prefix={<SearchOutlined />}
          value={text}
          onChange={(event) => setText(event.target.value)}
        />
        <Select
          size="large"
          aria-label="Ordenar cursos"
          value={order}
          onChange={setOrder}
          options={Object.entries(ordens).map(([value, { label }]) => ({ value, label }))}
        />
      </div>

      {areas.length > 0 && (
        <div className={styles.areas} role="group" aria-label="Filtrar por área">
          <button type="button" className={styles.chip} aria-pressed={areaId === null} onClick={() => setAreaId(null)}>
            Todas
          </button>
          {areas.map((area) => {
            const { cor, Icon } = getAreaStyle({ id: area.id, nome: area.name });
            return (
              <button
                key={area.id}
                type="button"
                className={styles.chip}
                data-area={cor}
                aria-pressed={areaId === area.id}
                onClick={() => setAreaId(areaId === area.id ? null : area.id)}
              >
                <Icon aria-hidden="true" /> {area.name}
              </button>
            );
          })}
        </div>
      )}

      {loading ? (
        <div className={styles.loading}><Spin size="large" /></div>
      ) : sorted.length === 0 ? (
        <Empty description="Nenhum curso encontrado. Tente outra palavra ou outra área." />
      ) : (
        <CourseGrid>
          {sorted.map((course) => (
            <CourseCard key={course.id} course={course} href={`${basePath}/${course.id}`} />
          ))}
        </CourseGrid>
      )}
    </div>
  );
}
