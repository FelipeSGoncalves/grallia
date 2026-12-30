"use client";

import { useEffect, useState } from "react";
import { Alert, App, Button, Card, Col, Form, Input, Row, Select } from "antd";
import Link from "next/link";

import { errorMessage } from "@/services/api";
import { getKnowledgeAreas, KnowledgeArea } from "@/services/courseService";
import {
  educationLevels, getMyTeacherRequest, sendTeacherRequest, TeacherApplicationPayload, TeacherRequest
} from "@/services/teacherRequestService";

import TeacherApplicationDetails from "./TeacherApplicationDetails";

const required = (message: string) => [{ required: true, whitespace: true, message }];

/** Aceita "lattes.cnpq.br/123", como as pessoas costumam colar. */
const withProtocol = (url?: string) => {
  const link = url?.trim();
  return !link || /^https?:\/\//i.test(link) ? link || undefined : `https://${link}`;
};

/** Pedido para virar professor, no perfil. */
export default function TeacherRequestCard({ isTeacher }: { isTeacher: boolean }) {
  const { message } = App.useApp();
  const [form] = Form.useForm<TeacherApplicationPayload>();
  const level = Form.useWatch("educationLevel", form);
  const [areas, setAreas] = useState<KnowledgeArea[]>([]);
  const [request, setRequest] = useState<TeacherRequest | null>(null);
  const [loading, setLoading] = useState(!isTeacher);
  const [sending, setSending] = useState(false);

  useEffect(() => {
    if (isTeacher) return;
    Promise.all([getMyTeacherRequest(), getKnowledgeAreas()])
      .then(([current, areasData]) => {
        setRequest(current);
        setAreas(areasData.conteudo);
      })
      .catch(() => message.error("Não foi possível carregar o seu pedido de professor."))
      .finally(() => setLoading(false));
  }, [isTeacher, message]);

  const handleSend = async (values: TeacherApplicationPayload) => {
    setSending(true);
    try {
      setRequest(await sendTeacherRequest({
        ...values,
        educationCourse: values.educationCourse ?? educationLevels[values.educationLevel],
        profileUrl: withProtocol(values.profileUrl),
      }));
      message.success("Pedido enviado!");
    } catch (error) {
      message.error(errorMessage(error, "Não foi possível enviar o pedido."));
    } finally {
      setSending(false);
    }
  };

  // Depois de uma recusa, a pessoa corrige o pedido anterior em vez de começar do zero
  const previous = request?.application;
  const initialValues = previous && {
    ...previous,
    areaId: areas.find((area) => area.name === previous.area)?.id,
    educationCourse: previous.educationLevel === "medio" ? undefined : previous.educationCourse,
  };

  const renderContent = () => {
    if (isTeacher) {
      return (
        <>
          <p>Você é professor. Seus cursos entram no catálogo depois da aprovação da administração.</p>
          <Link href="/professor/cursos"><Button type="primary">Ver os cursos que ensino</Button></Link>
        </>
      );
    }
    if (request?.status === "analise") {
      return (
        <>
          <Alert style={{ marginBottom: 16 }} type="warning" showIcon message="Seu pedido está em análise" />
          <TeacherApplicationDetails application={request.application} />
        </>
      );
    }
    return (
      <>
        {request?.status === "reprovado" && (
          <Alert
            style={{ marginBottom: 16 }}
            type="error"
            showIcon
            message={request.rejectionReason ? "A administração não aprovou o perfil de professor" : "A administração não aprovou o perfil de professor, mas você pode pedir de novo"}
            description={request.rejectionReason}
          />
        )}
        <p>Como professor, você cria os próprios cursos e continua podendo estudar. A administração usa estas respostas para decidir.</p>
        <Form form={form} layout="vertical" onFinish={handleSend} initialValues={initialValues}>
          <Row gutter={16}>
            <Col xs={24} md={8}>
              <Form.Item name="educationLevel" label="Formação" rules={[{ required: true, message: "Escolha o nível." }]}>
                <Select placeholder="Nível" options={Object.entries(educationLevels).map(([value, label]) => ({ value, label }))} />
              </Form.Item>
            </Col>
            {level !== "medio" && (
              <Col xs={24} md={8}>
                <Form.Item name="educationCourse" label="Curso" rules={required("Informe o curso.")}>
                  <Input maxLength={100} placeholder="Ex: Redes de Computadores" />
                </Form.Item>
              </Col>
            )}
            <Col xs={24} md={level === "medio" ? 16 : 8}>
              <Form.Item name="institution" label="Instituição" rules={required("Informe a instituição.")}>
                <Input maxLength={100} />
              </Form.Item>
            </Col>
          </Row>
          <Form.Item name="areaId" label="Área em que quer ensinar" rules={[{ required: true, message: "Escolha a área." }]}>
            <Select placeholder="Selecione uma área" options={areas.map((area) => ({ value: area.id, label: area.name }))} />
          </Form.Item>
          <Form.Item name="experience" label="Experiência" rules={required("Conte a sua experiência.")}>
            <Input.TextArea rows={4} maxLength={1000} showCount placeholder="Aulas que já deu ou trabalho na área." />
          </Form.Item>
          <Form.Item name="courseTitle" label="Título do primeiro curso" rules={required("Informe o título do curso.")}>
            <Input maxLength={100} placeholder="Ex: Redes para iniciantes" />
          </Form.Item>
          <Form.Item name="courseSummary" label="Resumo do curso" rules={required("Escreva um resumo do curso.")}>
            <Input.TextArea rows={3} maxLength={500} showCount placeholder="O que o aluno vai aprender." />
          </Form.Item>
          <Form.Item name="profileUrl" label="Link do Lattes, LinkedIn ou site (opcional)">
            <Input maxLength={240} placeholder="https://lattes.cnpq.br/..." />
          </Form.Item>
          <Button style={{ marginTop: 8 }} type="primary" htmlType="submit" loading={sending}>Pedir perfil de professor</Button>
        </Form>
      </>
    );
  };

  return (
    <Card title={isTeacher ? "Perfil de professor" : "Quero ser professor"} loading={loading} style={{ marginTop: 24 }}>
      {renderContent()}
    </Card>
  );
}
