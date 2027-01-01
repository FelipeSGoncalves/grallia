"use client";

import { useState } from "react";
import { App, Button, Card, Input, Modal, Space } from "antd";
import Link from "next/link";

import { useAuth } from "@/hooks/useAuth";
import { errorMessage } from "@/services/api";
import { deleteMyAccount, downloadMyData } from "@/services/userService";

/** Cópia dos dados e exclusão da conta, no perfil. */
export default function MyDataCard({ isTeacher }: { isTeacher: boolean }) {
  const { message, modal } = App.useApp();
  const { setUser } = useAuth();
  const [downloading, setDownloading] = useState(false);
  const [confirming, setConfirming] = useState(false);
  const [password, setPassword] = useState("");
  const [deleting, setDeleting] = useState(false);

  const handleDownload = async () => {
    setDownloading(true);
    try {
      await downloadMyData();
    } catch (error) {
      message.error(errorMessage(error, "Não foi possível baixar os seus dados."));
    } finally {
      setDownloading(false);
    }
  };

  const openConfirmation = () => {
    setPassword("");
    setConfirming(true);
  };

  const handleDelete = async () => {
    setDeleting(true);
    try {
      await deleteMyAccount(password);
      setConfirming(false);
      modal.success({
        title: "Conta excluída",
        content: "Os seus dados foram apagados. Obrigado por ter estudado com a gente.",
        okText: "Ir para o início",
        onOk: () => {
          setUser(null);
          window.location.href = "/";
        },
      });
    } catch (error) {
      message.error(errorMessage(error, "Não foi possível excluir a conta."));
    } finally {
      setDeleting(false);
    }
  };

  return (
    <Card title="Seus dados" style={{ marginTop: 24 }}>
      <p style={{ marginBottom: 16 }}>
        Baixe uma cópia de tudo o que guardamos sobre você ou exclua a conta. Para corrigir o nome, veja o contato na{" "}
        <Link href="/privacidade">Política de privacidade</Link>.
      </p>
      <Space wrap>
        <Button loading={downloading} onClick={handleDownload}>Baixar meus dados</Button>
        <Button danger onClick={openConfirmation}>Excluir minha conta</Button>
      </Space>

      <Modal
        title="Excluir a conta para sempre"
        open={confirming}
        onCancel={() => setConfirming(false)}
        onOk={handleDelete}
        okText="Excluir para sempre"
        cancelText="Cancelar"
        okButtonProps={{ danger: true, disabled: !password }}
        confirmLoading={deleting}
      >
        <p>Não dá para desfazer. Vamos apagar a sua conta, o seu progresso nos cursos e os seus certificados.</p>
        <p>
          <strong>Baixe os certificados antes.</strong> O código e o QR Code deles param de funcionar, mas o arquivo PDF
          que você guardar ainda poderá ser conferido na página de verificação.
        </p>
        {isTeacher && <p>Os cursos que você criou continuam no site, sem o seu nome, aos cuidados da administração.</p>}
        <label htmlFor="senha-exclusao">Digite a sua senha para confirmar</label>
        <Input.Password
          id="senha-exclusao"
          autoComplete="current-password"
          value={password}
          onChange={(event) => setPassword(event.target.value)}
          onPressEnter={() => password && !deleting && handleDelete()}
          style={{ marginTop: 8, marginBottom: 16 }}
        />
      </Modal>
    </Card>
  );
}
