"use client";

import { useCallback, useEffect, useState } from "react";
import { Button, Spin, Empty, App, Tooltip } from "antd";
import { PlayCircleOutlined, DownloadOutlined, HourglassOutlined, CloseCircleOutlined } from "@ant-design/icons";
import { useParams, useRouter } from "next/navigation";
import Link from "next/link";

import { getCourseDetails, CourseDetails } from "@/services/courseService";
import { enrollInCourse } from "@/services/enrollmentService"; 
import { generateCertificate } from "@/services/certificateService";
import CourseView from "@/components/course/CourseView";
import ProgressBar from "@/components/course/ProgressBar";

import { ApiError } from "@/services/api";

export default function AlunoCursoPage() {
  const { message } = App.useApp();
  const [course, setCourse] = useState<CourseDetails | null>(null);
  const [loading, setLoading] = useState(true);
  const [actionLoading, setActionLoading] = useState(false);

  const params = useParams();
  const router = useRouter();
  const id = params.id as string;

  const fetchCourseDetails = useCallback(async () => {
    if (!id) return;

    try {
      const data = await getCourseDetails(id);
      if (data.aulas) {
        data.aulas.sort((a, b) => a.ordemAula - b.ordemAula);
      }
      setCourse(data);
    } catch {
      message.error("Não foi possível carregar os detalhes do curso.");
      router.push("/aluno/cursos");
    } finally {
      setLoading(false);
    }
  }, [id, message, router]);

  useEffect(() => {

    setLoading(true);
    fetchCourseDetails();
  }, [fetchCourseDetails]);

  const handleEnroll = async () => {
    
    if (!course) {
        console.error("Erro: Curso não carregado no estado.");
        return;
    }
    
    console.log("Iniciando processo de inscrição no curso:", course.id);
    setActionLoading(true);

    try {
      const enrollmentData = await enrollInCourse(course.id);
      console.log("Sucesso na API:", enrollmentData);
      message.success("Inscrição realizada com sucesso!");

      router.refresh();

      await fetchCourseDetails();

    } catch (error) {
      console.error("Erro ao se inscrever:", error);
      const msg = error instanceof ApiError ? error.message : "Falha ao se inscrever.";
      message.error(msg);
    } finally {
      setActionLoading(false);
    }
  };

  const handleGenerateCertificate = async () => {
    if (!course?.inscricaoInfo) return;
    setActionLoading(true);
    try {
      await generateCertificate(course.inscricaoInfo.inscricaoId);
      message.success("Download do certificado iniciado!");
    } catch (error) {
      const errorMessage = error instanceof ApiError ? error.message : "Ocorreu um erro desconhecido.";
      message.error(errorMessage);
    } finally {
      setActionLoading(false);
    }
  };

  const renderActionButtons = () => {
    // Se não estiver inscrito
    if (!course || !course.inscricaoInfo?.estaInscrito) {
      return (
        <Button type="primary" size="large" onClick={handleEnroll} loading={actionLoading}>
          Inscrever-se gratuitamente
        </Button>
      );
    }

    // Se o curso foi concluído
    if (course.inscricaoInfo.concluido) {
      const status = course.inscricaoInfo.certificateStatus;

      if (status === 'aprovado') {
        return (
          <Button type="primary" size="large" icon={<DownloadOutlined />} onClick={handleGenerateCertificate} loading={actionLoading}>
            Baixar certificado
          </Button>
        );
      }
      
      if (status === 'reprovado') {
        return (
          <Tooltip title="Sua solicitação foi reprovada pela administração. Entre em contato para mais detalhes.">
            <Button type="primary" size="large" icon={<CloseCircleOutlined />} disabled danger>
              Solicitação rejeitada
            </Button>
          </Tooltip>
        );
      }

      return (
        <Tooltip title="Caso seu certificado tenha sido aprovado ele estará disponível na aba de certificados">
          <Button type="primary" size="large" icon={<HourglassOutlined />} disabled>
            Curso concluído
          </Button>
        </Tooltip>
      );
    }

    // Se está inscrito, mas não concluiu
    const firstUnwatchedLesson = course.aulas.find(aula => !aula.concluido);
    const continueLink = firstUnwatchedLesson
      ? `/aluno/cursos/${id}/aula/${firstUnwatchedLesson.id}`
      : (course.aulas.length > 0 ? `/aluno/cursos/${id}/aula/${course.aulas[0].id}` : '#');

    return (
      <Link href={continueLink}>
        <Button type="primary" size="large" icon={<PlayCircleOutlined />} block>
          Continuar assistindo
        </Button>
      </Link>
    );
  };

  if (loading) {
    return <div><Spin size="large" /></div>;
  }

  if (!course) {
    return <div><Empty description="Curso não encontrado." /></div>;
  }

  const enrollment = course.inscricaoInfo?.estaInscrito ? course.inscricaoInfo : null;

  return (
    <CourseView
      course={course}
      catalogPath="/aluno/cursos"
      actions={renderActionButtons()}
      progress={enrollment && enrollment.totalAulas > 0 && (
        <ProgressBar done={enrollment.aulasConcluidas} total={enrollment.totalAulas} />
      )}
      lessonHref={enrollment ? (lesson) => `/aluno/cursos/${id}/aula/${lesson.id}` : undefined}
    />
  );
}
