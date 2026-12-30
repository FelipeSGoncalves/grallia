"use client";

import { useState, useEffect } from "react";
import {
  Typography, Button, Row, Col, List, Spin, Empty, App, Space, Tag, Breadcrumb, Popconfirm
} from "antd";
import { 
  EditOutlined, PlusOutlined, EyeOutlined, EyeInvisibleOutlined, DeleteOutlined, MenuOutlined
} from "@ant-design/icons";
import { useParams, useRouter } from "next/navigation";
import Image from "next/image";
import Link from "next/link";
import { deleteLesson } from "@/services/lessonService";
import styles from "./CourseManager.module.css";
import type { EditorArea, EditorProps } from "./area";
import CourseReviewPanel from "./CourseReviewPanel";

import { DndContext, closestCenter, PointerSensor, useSensor, useSensors, DragEndEvent } from '@dnd-kit/core';
import { arrayMove, SortableContext, useSortable, verticalListSortingStrategy } from '@dnd-kit/sortable';
import { CSS } from '@dnd-kit/utilities';

import { getCourseDetails, CourseDetails, LessonSummary, patchCourseVisibility } from "@/services/courseService";
import { apiRequest, errorMessage } from "@/services/api";
import { brand } from "@/lib/brand";
import { courseStatusTag } from "@/lib/courseStatus";

const { Title, Paragraph, Text } = Typography;

const SortableLesson = ({ lesson, area, courseId, readOnly, onDelete }: { lesson: LessonSummary; area: EditorArea; courseId: string; readOnly: boolean; onDelete: (id: number) => void }) => {
    const { attributes, listeners, setNodeRef, transform, transition } = useSortable({ id: lesson.id, disabled: readOnly });
    const style = { transform: CSS.Transform.toString(transform), transition };

    return (
        <List.Item ref={setNodeRef} style={style} className={styles.lessonItem}
            actions={readOnly ? undefined : [
                <Link key="edit" href={`${area}/cursos/${courseId}/aula/${lesson.id}/editar`} passHref>
                  <Button type="link" icon={<EditOutlined />} />
                </Link>,
                <Popconfirm
                    key="delete"
                    title="Excluir Aula"
                    description="Tem certeza de que deseja excluir esta aula?"
                    onConfirm={() => onDelete(lesson.id)}
                    okText="Sim"
                    cancelText="Não"
                >
                    <Button type="link" danger icon={<DeleteOutlined />} />
                </Popconfirm>,
                <Button key="drag" type="text" {...attributes} {...listeners} icon={<MenuOutlined />} className={styles.dragHandle} />
            ]}
        >
            <List.Item.Meta
                title={<Text>{lesson.ordemAula}. {lesson.titulo}</Text>}
                description={!lesson.duracaoSegundos && "Duração do vídeo não registrada. Abra a edição e salve para registrar."}
            />
        </List.Item>
    );
};

export default function CourseManager({ area }: EditorProps) {
  const { message } = App.useApp();
  const [course, setCourse] = useState<CourseDetails | null>(null);
  const [lessons, setLessons] = useState<LessonSummary[]>([]);
  const [loading, setLoading] = useState(true);
  const [hasChanges, setHasChanges] = useState(false);
  
  const params = useParams();
  const router = useRouter();
  const id = params.id as string;

  const sensors = useSensors(useSensor(PointerSensor, { activationConstraint: { distance: 8 } }));

  useEffect(() => {
    if (!id) return;
    const fetchCourseDetails = async () => {
      setLoading(true);
      try {
        const data = await getCourseDetails(id);
        setCourse(data);
        setLessons(data.aulas ? [...data.aulas].sort((a, b) => a.ordemAula - b.ordemAula) : []);
      } catch {
        message.error("Não foi possível carregar os detalhes do curso.");
        router.push(`${area}/cursos`);
      } finally {
        setLoading(false);
      }
    };
    fetchCourseDetails();
  }, [area, id, router, message]);
  
  const handleDragEnd = (event: DragEndEvent) => {
    const { active, over } = event;
    if (over && active.id !== over.id) {
      setLessons((items) => {
        const oldIndex = items.findIndex((item) => item.id === active.id);
        const newIndex = items.findIndex((item) => item.id === over.id);
        const newItems = arrayMove(items, oldIndex, newIndex);
        return newItems.map((item, index) => ({ ...item, ordemAula: index + 1 }));
      });
      setHasChanges(true);
    }
  };

  const handleDeleteLesson = async (lessonId: number) => {
    if (!course || !course.id) return;

    try {
      await deleteLesson(course.id, lessonId);
      message.success("Aula excluída com sucesso.");
      setLessons((prevLessons) => prevLessons.filter((lesson) => lesson.id !== lessonId));
    } catch (error) {
      message.error(errorMessage(error, "Falha ao excluir a aula. Tente novamente."));
    }
  };
  
  const handleSaveChanges = async () => {
    
    const reorderPayload = {
        aulas: lessons.map(lesson => ({ id: lesson.id, ordemAula: lesson.ordemAula }))
    };

    try {
        await apiRequest(`/courses/${id}/lessons/reorder`, {
            method: 'PATCH',
            body: JSON.stringify(reorderPayload)
        });
        message.success("Ordem das aulas salva com sucesso!");
        setHasChanges(false);
    } catch (error) {
        message.error(errorMessage(error, "Não foi possível salvar as alterações."));
    }
  };

  const handleToggleVisibility = async () => {
    if (!course) return;
    
    const newVisibility = !course.visivel;
    const action = newVisibility ? "publicado" : "privado";
    
    try {
        const { visivel, situacao, motivoDevolucao } = await patchCourseVisibility(course.id, newVisibility);

        setCourse({ ...course, visivel, situacao, motivoDevolucao });
        message.success(`Curso tornado ${action} com sucesso!`);
    } catch {
        message.error("Não foi possível alterar a visibilidade do curso.");
    }
  };

  if (loading) {
    return <div className={styles.spinContainer}><Spin size="large" /></div>;
  }

  if (!course) {
    return <Empty description="Curso não encontrado." />;
  }

  const isAdmin = area === "/adm";
  const status = courseStatusTag(course);
  // Em análise, o professor não altera o curso, para o administrador aprovar o que revisou
  const readOnly = !isAdmin && course.situacao === "analise";

  return (
    <div className={styles.container}>
      <Breadcrumb
        className={styles.breadcrumb}
        items={[
          { title: <Link href={`${area}/cursos`}>Cursos</Link> },
          { title: course.nome },
        ]}
      />

      <CourseReviewPanel
        area={area}
        course={course}
        hasLessons={lessons.length > 0}
        onChange={({ visivel, situacao, motivoDevolucao }) => setCourse({ ...course, visivel, situacao, motivoDevolucao })}
      />

      <Row gutter={[32, 32]}>
        <Col xs={24} lg={16} className={styles.detailsColumn}>
          <div className={styles.header}>
            <Title level={2} style={{ marginBottom: 0 }}>{course.nome}</Title>
            <Tag color={status.color}>{status.label}</Tag>
          </div>
          <Paragraph className={styles.description}>{course.descricao}</Paragraph>
          <Text strong>Professor:</Text> <Text>{course.nomeProfessor}</Text><br/>
          <Text strong>Carga Horária:</Text> <Text>{course.cargaHoraria} horas</Text><br/>
          <Text strong>Área:</Text> <Text>{course.areaConhecimento.nome}</Text>
        </Col>

        <Col xs={24} lg={8}>
          <Image
            src={course.miniatura || brand.defaultCover}
            alt={`Thumbnail do curso ${course.nome}`}
            width={350}
            height={200}
            className={styles.thumbnail}
            priority
          />
          <Space className={styles.adminActions}>
            {!readOnly && <Link href={`${area}/cursos/${course.id}/editar`}>
              <Button type="primary" icon={<EditOutlined />}>Editar Curso</Button>
            </Link>}
            {/* Antes da aprovação, a publicação é feita pelo painel de aprovação */}
            {isAdmin && course.situacao === "aprovado" && <Button
              icon={course.visivel ? <EyeInvisibleOutlined /> : <EyeOutlined />}
              onClick={handleToggleVisibility}
            >
              {course.visivel ? 'Tornar Privado' : 'Tornar Público'}
            </Button>}
          </Space>
        </Col>
      </Row>

      <div className={styles.lessonsSection}>
        <div className={styles.lessonsHeader}>
          <Title level={3}>Aulas do Curso</Title>
          {hasChanges && (
              <Button type="primary" onClick={handleSaveChanges}>Salvar Alterações de Ordem</Button>
          )}
        </div>
        
        <DndContext sensors={sensors} collisionDetection={closestCenter} onDragEnd={handleDragEnd}>
          <SortableContext items={lessons.map(l => l.id)} strategy={verticalListSortingStrategy}>
            <List
              bordered
              dataSource={lessons}
              renderItem={(lesson) => (
                <SortableLesson key={lesson.id} lesson={lesson} area={area} courseId={id} readOnly={readOnly} onDelete={handleDeleteLesson} />
              )}
              locale={{ emptyText: "Nenhuma aula cadastrada." }}
            />
          </SortableContext>
        </DndContext>
        
        {!readOnly && <Link href={`${area}/criar-aula?courseId=${course.id}`}>
          <Button type="primary" icon={<PlusOutlined />} className={styles.addLessonButton}>
            Adicionar Nova Aula
          </Button>
        </Link>}
      </div>
    </div>
  );
}
