"use client";

import { useCallback, useEffect, useState } from "react";
import { App, Button, Empty, Input, Modal, Space, Table } from "antd";
import type { ColumnsType } from "antd/es/table";
import dayjs from "dayjs";

import { errorMessage } from "@/services/api";
import { correctName, getPeople, Person, setAccountActive } from "@/services/userService";

import styles from "../solicitacoes/SolicitacoesPage.module.css";

const PAGE_SIZE = 20;

export default function PessoasPage() {
  const { message, modal } = App.useApp();
  const [search, setSearch] = useState("");
  const [page, setPage] = useState(1);
  const [people, setPeople] = useState<Person[]>([]);
  const [total, setTotal] = useState(0);
  const [loading, setLoading] = useState(true);
  const [editing, setEditing] = useState<Person | null>(null);
  const [name, setName] = useState("");
  const [saving, setSaving] = useState(false);

  const load = useCallback(async () => {
    setLoading(true);
    try {
      const filter = search.includes("@") ? { email: search } : { name: search };
      const result = await getPeople(filter, page - 1, PAGE_SIZE);
      setPeople(result.conteudo);
      setTotal(result.totalElementos);
    } catch (error) {
      message.error(errorMessage(error, "Não foi possível carregar as pessoas."));
    } finally {
      setLoading(false);
    }
  }, [search, page, message]);

  useEffect(() => {
    load();
  }, [load]);

  const handleSave = async () => {
    if (!editing) return;
    setSaving(true);
    try {
      await correctName(editing.id, name.trim());
      message.success("Nome corrigido.");
      setEditing(null);
      await load();
    } catch (error) {
      message.error(errorMessage(error, "Não foi possível corrigir o nome."));
    } finally {
      setSaving(false);
    }
  };

  const confirmStatus = (person: Person) => modal.confirm({
    title: person.active ? `Suspender ${person.fullName}?` : `Reativar ${person.fullName}?`,
    content: person.active
      ? "A pessoa sai do site na hora e não consegue mais entrar. Os dados e os certificados continuam guardados."
      : "A pessoa volta a entrar com a mesma senha.",
    okText: person.active ? "Suspender" : "Reativar",
    okButtonProps: { danger: person.active },
    cancelText: "Cancelar",
    onOk: async () => {
      try {
        await setAccountActive(person.id, !person.active);
        message.success(person.active ? "Conta suspensa." : "Conta reativada.");
        await load();
      } catch (error) {
        message.error(errorMessage(error, "Não foi possível alterar a conta."));
      }
    },
  });

  const columns: ColumnsType<Person> = [
    {
      title: "Pessoa",
      key: "pessoa",
      render: (_, person) => <><strong>{person.fullName}</strong><br />{person.email}</>,
    },
    { title: "Perfil", key: "perfil", render: (_, person) => (person.role === "TEACHER" ? "Professor" : "Aluno") },
    { title: "Situação", key: "situacao", render: (_, person) => (person.active ? "Ativa" : "Suspensa") },
    { title: "Desde", key: "desde", render: (_, person) => dayjs(person.createdAt).format("DD/MM/YYYY") },
    {
      title: "Ações",
      key: "acoes",
      render: (_, person) => (
        <Space wrap>
          <Button onClick={() => { setName(person.fullName); setEditing(person); }}>Corrigir nome</Button>
          <Button danger={person.active} onClick={() => confirmStatus(person)}>
            {person.active ? "Suspender" : "Reativar"}
          </Button>
        </Space>
      ),
    },
  ];

  return (
    <div className={styles.container}>
      <h2 className={styles.pageTitle}>Pessoas</h2>

      <Space className={styles.filterGroup}>
        <Input.Search
          allowClear
          placeholder="Nome ou e-mail"
          aria-label="Buscar por nome ou e-mail"
          onSearch={(value) => { setPage(1); setSearch(value.trim()); }}
        />
      </Space>

      <Table
        columns={columns}
        dataSource={people}
        loading={loading}
        rowKey="id"
        pagination={{ current: page, pageSize: PAGE_SIZE, total, onChange: setPage, showSizeChanger: false }}
        scroll={{ x: 640 }}
        locale={{ emptyText: <Empty description="Ninguém encontrado." /> }}
      />

      <Modal
        title="Corrigir o nome"
        open={editing !== null}
        onCancel={() => setEditing(null)}
        onOk={handleSave}
        okText="Salvar"
        cancelText="Cancelar"
        okButtonProps={{ disabled: name.trim().length < 3 || name.trim() === editing?.fullName }}
        confirmLoading={saving}
      >
        <p>
          Confira antes se o pedido veio do e-mail da conta ({editing?.email}). Se a pessoa já tem certificado, ela
          precisa baixar de novo: o novo sai com outro código, e o antigo continua com o nome anterior.
        </p>
        <label htmlFor="nome-corrigido">Nome completo</label>
        <Input
          id="nome-corrigido"
          maxLength={100}
          value={name}
          onChange={(event) => setName(event.target.value)}
          style={{ marginTop: 8, marginBottom: 16 }}
        />
      </Modal>
    </div>
  );
}
