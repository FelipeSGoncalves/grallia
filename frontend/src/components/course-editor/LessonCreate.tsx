"use client";

import { useState, useEffect, Suspense } from "react";
import {
  Button,
  Form,
  Input,
  Typography,
  Space,
  Breadcrumb,
  App,
  Spin,
} from "antd";
import Link from "next/link";
import { useRouter, useSearchParams } from "next/navigation";
import styles from "./LessonForm.module.css";
import type { EditorProps } from "./area";
import LessonVideoField from "@/components/player/LessonVideoField";
import { apiRequest, errorMessage } from "@/services/api";

const { Title } = Typography;

interface LessonFormValues {
  titulo: string;
  descricao: string;
  urlVideo: string;
}


function CreateLessonForm({ area }: EditorProps) {
  const [form] = Form.useForm();
  const router = useRouter();
  const searchParams = useSearchParams();
  const { message } = App.useApp();

  const [loading, setLoading] = useState(false);
  const [duration, setDuration] = useState<number>();
  const courseId = searchParams.get('courseId');

  useEffect(() => {
    if (!courseId) {
      message.error("ID do curso não encontrado. Selecione um curso primeiro.");
      router.push(`${area}/cursos`);
    }
  }, [area, courseId, router, message]);

  const onFinish = async (values: LessonFormValues) => {
    setLoading(true);

    const lessonData = {
      titulo: values.titulo,
      descricao: values.descricao,
      urlVideo: values.urlVideo,
      duracaoSegundos: duration,
    };

    try {
      await apiRequest(`/courses/${courseId}/lessons`, {
        method: 'POST',
        body: JSON.stringify(lessonData),
      });

      message.success("Aula criada com sucesso!");
      router.push(`${area}/cursos/${courseId}`);

    } catch (error) {
      console.error("Erro ao criar aula:", error);
      const reason = errorMessage(error, "Ocorreu um erro desconhecido.");
      message.error(`Falha ao criar aula: ${reason}`);
    } finally {
      setLoading(false);
    }
  };

  if (!courseId) {
    return <Spin />;
  }

  return (
    <>
      <Breadcrumb
        className={styles.breadcrumb}
        items={[
          { title: <Link href={`${area}/cursos`}>Cursos</Link> },
          { title: <Link href={`${area}/cursos/${courseId}`}>Detalhes do Curso</Link> },
          { title: 'Criar Aula' },
        ]}
      />
      
      <Title level={2} className={styles.title}>
        Adicionar Nova Aula
      </Title>

      <Form
        form={form}
        layout="vertical"
        onFinish={onFinish}
      >
        <Form.Item name="titulo" label="Título da Aula" rules={[{ required: true, message: "Por favor, insira o título!" }]}>
          <Input placeholder="Ex: Introdução ao Spring Boot" size="large" maxLength={100} />
        </Form.Item>

        <Form.Item name="descricao" label="Descrição da Aula" rules={[{ required: true, message: "Por favor, insira a descrição!" }]}>
          <Input.TextArea rows={4} placeholder="O que será abordado nesta aula?" />
        </Form.Item>

        <LessonVideoField duration={duration} onDurationChange={setDuration} />

        <Form.Item>
          <Space>
            <Button type="primary" htmlType="submit" size="large" loading={loading}>
              Criar Aula
            </Button>
            <Button size="large" onClick={() => router.back()}>
              Cancelar
            </Button>
          </Space>
        </Form.Item>
      </Form>
    </>
  );
}


export default function LessonCreate({ area }: EditorProps) {
  return (
    <div className={styles.container}>
      <Suspense fallback={<Spin size="large" />}>
        <CreateLessonForm area={area} />
      </Suspense>
    </div>
  );
}
