"use client";

import { useCallback, useEffect, useState } from "react";
import { App, Button, Empty, Input, Modal, Radio, Space, Table } from "antd";
import type { ColumnsType } from "antd/es/table";
import dayjs from "dayjs";

import TeacherApplicationDetails from "@/components/profile/TeacherApplicationDetails";
import { errorMessage } from "@/services/api";
import { decideTeacherRequest, getTeacherRequests, TeacherRequest, TeacherRequestStatus } from "@/services/teacherRequestService";

import styles from "../solicitacoes/SolicitacoesPage.module.css";

const filters: { label: string; value: TeacherRequestStatus }[] = [
  { label: "Pedidos", value: "analise" },
  { label: "Professores", value: "aprovado" },
  { label: "Recusados", value: "reprovado" },
];

export default function ProfessoresPage() {
  const { message } = App.useApp();
  const [status, setStatus] = useState<TeacherRequestStatus>("analise");
  const [requests, setRequests] = useState<TeacherRequest[]>([]);
  const [loading, setLoading] = useState(true);
  const [rejecting, setRejecting] = useState<TeacherRequest | null>(null);
  const [reason, setReason] = useState("");
  const [saving, setSaving] = useState(false);

  const load = useCallback(async () => {
    setLoading(true);
    try {
      setRequests((await getTeacherRequests(status)).conteudo);
    } catch {
      message.error("Não foi possível carregar os professores.");
    } finally {
      setLoading(false);
    }
  }, [status, message]);

  useEffect(() => {
    load();
  }, [load]);

  const decide = async (request: TeacherRequest, decision: "aprovado" | "reprovado", success: string) => {
    setSaving(true);
    try {
      await decideTeacherRequest(request.userId, decision, decision === "reprovado" ? reason : undefined);
      message.success(success);
      setRejecting(null);
      await load();
    } catch (error) {
      message.error(errorMessage(error, "Não foi possível salvar a decisão."));
    } finally {
      setSaving(false);
    }
  };

  const openRejection = (request: TeacherRequest) => {
    setReason("");
    setRejecting(request);
  };

  const columns: ColumnsType<TeacherRequest> = [
    {
      title: "Pessoa",
      key: "pessoa",
      render: (_, request) => <><strong>{request.fullName}</strong><br />{request.email}</>,
    },
    {
      title: "Quer ensinar",
      key: "area",
      render: (_, { application }) => <>{application.area}<br />{application.courseTitle}</>,
    },
    {
      title: status === "analise" ? "Pedido em" : "Decidido em",
      key: "data",
      render: (_, request) => dayjs(request.decidedAt ?? request.createdAt).format("DD/MM/YYYY HH:mm"),
    },
    {
      title: "Ações",
      key: "acoes",
      render: (_, request) => (
        <Space wrap>
          {status !== "aprovado" && (
            <Button type="primary" disabled={saving} onClick={() => decide(request, "aprovado", `${request.fullName} agora é professor.`)}>
              Aprovar
            </Button>
          )}
          {status !== "reprovado" && (
            <Button danger disabled={saving} onClick={() => openRejection(request)}>
              {status === "aprovado" ? "Retirar perfil" : "Recusar"}
            </Button>
          )}
        </Space>
      ),
    },
  ];

  const revoking = rejecting?.status === "aprovado";

  return (
    <div className={styles.container}>
      <h2 className={styles.pageTitle}>Professores</h2>

      <Radio.Group
        options={filters}
        value={status}
        onChange={(event) => setStatus(event.target.value)}
        optionType="button"
        buttonStyle="solid"
        className={styles.filterGroup}
      />

      <Table
        // O Ant Design só lê defaultExpandAllRows ao montar a tabela
        key={`${status}-${loading}`}
        columns={columns}
        dataSource={requests}
        loading={loading}
        rowKey="userId"
        expandable={{
          // Nos pedidos novos, a administração já vê tudo o que precisa para decidir
          defaultExpandAllRows: status === "analise",
          expandedRowRender: ({ application, rejectionReason }) => (
            <>
              {rejectionReason && <p><strong>Motivo da recusa:</strong> {rejectionReason}</p>}
              <TeacherApplicationDetails application={application} />
            </>
          ),
        }}
        scroll={{ x: 720 }}
        locale={{ emptyText: <Empty description={status === "analise" ? "Nenhum pedido esperando resposta." : "Ninguém nesta lista."} /> }}
      />

      <Modal
        title={revoking ? "Retirar o perfil de professor" : "Recusar o pedido"}
        open={rejecting !== null}
        onCancel={() => setRejecting(null)}
        onOk={() => rejecting && decide(rejecting, "reprovado", revoking ? "Perfil de professor retirado." : "Pedido recusado.")}
        okText={revoking ? "Retirar perfil" : "Recusar"}
        cancelText="Cancelar"
        okButtonProps={{ danger: true }}
        confirmLoading={saving}
      >
        {revoking && <p>{rejecting?.fullName} volta a ser só aluno. Os cursos publicados continuam no ar, e só a administração poderá alterá-los.</p>}
        <label htmlFor="motivo-recusa">Motivo (opcional, aparece para a pessoa)</label>
        <Input.TextArea
          id="motivo-recusa"
          rows={3}
          maxLength={500}
          showCount
          value={reason}
          onChange={(event) => setReason(event.target.value)}
          style={{ marginTop: 8, marginBottom: 24 }}
        />
      </Modal>
    </div>
  );
}
