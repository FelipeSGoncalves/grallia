"use client";

import { useEffect, useState } from "react";
import { App, Button, Flex, Tag, Typography } from "antd";

import { errorMessage } from "@/services/api";
import { EmailStatus, getEmailStatus, sendTestEmail } from "@/services/configurationService";

const { Text } = Typography;

/**
 * Mostra se o servidor envia e-mails. A configuração só muda no .env, por segurança.
 */
export default function EmailStatusSetting() {
  const { message } = App.useApp();
  const [status, setStatus] = useState<EmailStatus | null>(null);
  const [failed, setFailed] = useState(false);
  const [sending, setSending] = useState(false);

  useEffect(() => {
    getEmailStatus().then(setStatus).catch(() => setFailed(true));
  }, []);

  const handleTest = async () => {
    setSending(true);
    try {
      const { sentTo } = await sendTestEmail();
      message.success(`Teste enviado para ${sentTo}. Confira também a caixa de spam.`, 6);
    } catch (error) {
      message.error(errorMessage(error, "Não foi possível enviar o teste."), 6);
    } finally {
      setSending(false);
    }
  };

  return (
    <Flex vertical gap={8} align="flex-start">
      <Flex gap={8} align="center" wrap>
        <Text strong>Envio de e-mails</Text>
        {status && <Tag color={status.enabled ? "green" : "orange"}>{status.enabled ? "Configurado" : "Não configurado"}</Tag>}
      </Flex>
      <Text type="secondary" style={{ fontSize: 12 }}>
        {failed && "Não foi possível consultar a configuração."}
        {status?.enabled && `As mensagens saem de ${status.sender}. O teste vai para o e-mail da sua conta.`}
        {status && !status.enabled &&
          "O cadastro não confirma o e-mail, e a recuperação de senha não funciona. Preencha MAIL_USERNAME e MAIL_PASSWORD no arquivo .env do servidor."}
      </Text>
      {status?.enabled && (
        <Button onClick={handleTest} loading={sending}>
          Enviar e-mail de teste
        </Button>
      )}
    </Flex>
  );
}
