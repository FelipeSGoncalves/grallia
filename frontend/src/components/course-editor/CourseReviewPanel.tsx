"use client";

import { useState } from "react";
import { Alert, App, Button, Input, Modal, Space } from "antd";

import { errorMessage } from "@/services/api";
import { cancelCourseReview, CourseDetails, requestCourseReview, reviewCourse } from "@/services/courseService";

import type { EditorArea } from "./area";

type CourseReviewPanelProps = {
  area: EditorArea;
  course: CourseDetails;
  hasLessons: boolean;
  onChange: (course: CourseDetails) => void;
};

/** Mostra em que etapa da aprovação o curso está e o que dá para fazer nela. */
export default function CourseReviewPanel({ area, course, hasLessons, onChange }: CourseReviewPanelProps) {
  const { message } = App.useApp();
  const [loading, setLoading] = useState(false);
  const [rejecting, setRejecting] = useState(false);
  const [reason, setReason] = useState("");

  const run = async (action: () => Promise<CourseDetails>, success: string) => {
    setLoading(true);
    try {
      onChange(await action());
      setRejecting(false);
      message.success(success);
    } catch (error) {
      message.error(errorMessage(error, "Não foi possível concluir. Tente de novo."));
    } finally {
      setLoading(false);
    }
  };

  const style = { marginBottom: 24 };

  if (course.situacao === "aprovado") {
    return area === "/professor" && !course.visivel
      ? <Alert style={style} type="info" showIcon message="A administração tirou este curso do catálogo" description="Quem já está inscrito continua com acesso às aulas." />
      : null;
  }

  if (area === "/adm") {
    if (course.situacao !== "analise") {
      return (
        <Alert
          style={style}
          type="info"
          showIcon
          message={course.situacao === "rascunho" ? "O professor ainda não enviou este curso" : "Curso devolvido ao professor"}
          description={course.motivoDevolucao && <span style={{ whiteSpace: "pre-line" }}>{course.motivoDevolucao}</span>}
        />
      );
    }
    return (
      <>
        <Alert
          style={style}
          type="warning"
          showIcon
          message={`${course.nomeProfessor} enviou este curso para aprovação`}
          description={
            <Space direction="vertical" size="middle">
              <span>Ao aprovar, o curso entra no catálogo na hora. Depois disso, só a administração muda o nome e a carga horária.</span>
              <Space wrap>
                <Button type="primary" loading={loading} onClick={() => run(() => reviewCourse(course.id, "aprovado"), "Curso aprovado e publicado!")}>
                  Aprovar e publicar
                </Button>
                <Button danger disabled={loading} onClick={() => setRejecting(true)}>Devolver ao professor</Button>
              </Space>
            </Space>
          }
        />
        <Modal
          title="Devolver ao professor"
          open={rejecting}
          onCancel={() => setRejecting(false)}
          onOk={() => run(() => reviewCourse(course.id, "reprovado", reason), "Curso devolvido ao professor.")}
          okText="Devolver"
          cancelText="Cancelar"
          okButtonProps={{ danger: true, disabled: !reason.trim() }}
          confirmLoading={loading}
        >
          <label htmlFor="motivo-devolucao">O que o professor precisa mudar?</label>
          <Input.TextArea
            id="motivo-devolucao"
            rows={4}
            maxLength={500}
            showCount
            value={reason}
            onChange={(event) => setReason(event.target.value)}
            style={{ marginTop: 8, marginBottom: 24 }}
          />
        </Modal>
      </>
    );
  }

  if (course.situacao === "analise") {
    return (
      <Alert
        style={style}
        type="warning"
        showIcon
        message="Curso em análise"
        description={
          <Space direction="vertical" size="middle">
            <span>A administração vai revisar e publicar o curso. Para mudar algo antes disso, cancele o envio.</span>
            <Button loading={loading} onClick={() => run(() => cancelCourseReview(course.id), "Envio cancelado. O curso voltou a ser rascunho.")}>
              Cancelar envio
            </Button>
          </Space>
        }
      />
    );
  }

  const rejected = course.situacao === "reprovado";
  return (
    <Alert
      style={style}
      type={rejected ? "error" : "info"}
      showIcon
      message={rejected ? "A administração pediu mudanças" : "Este curso é um rascunho"}
      description={
        <Space direction="vertical" size="middle">
          <span style={{ whiteSpace: "pre-line" }}>
            {rejected
              ? course.motivoDevolucao
              : hasLessons
                ? "Só você e a administração veem o curso. Quando terminar, envie para aprovação."
                : "Só você e a administração veem o curso. Adicione pelo menos uma aula para poder enviá-lo."}
          </span>
          <Button
            type="primary"
            disabled={!hasLessons}
            loading={loading}
            onClick={() => run(() => requestCourseReview(course.id), "Curso enviado para aprovação!")}
          >
            {rejected ? "Enviar de novo" : "Enviar para aprovação"}
          </Button>
        </Space>
      }
    />
  );
}
