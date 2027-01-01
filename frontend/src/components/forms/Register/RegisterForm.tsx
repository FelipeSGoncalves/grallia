"use client";

import { Alert, Form, Input, Button, Checkbox, Typography, DatePicker } from "antd";
import dayjs from "dayjs";
import Link from "next/link";
import {
  UserOutlined,
  MailOutlined,
  LockOutlined,
} from "@ant-design/icons";

import styles from "./RegisterForm.module.css";
import { useRegister } from "@/hooks/useRegister";

export default function RegisterForm() {
  const [form] = Form.useForm();
  const { submit, loading, contextHolder, emailSentTo } = useRegister();

  if (emailSentTo) {
    return (
      <div className={styles.container}>
        <Typography.Title level={2} className={styles.title}>
          Confira o seu e-mail
        </Typography.Title>
        <Alert
          type="info"
          showIcon
          message={<>Enviamos uma mensagem para <strong>{emailSentTo}</strong></>}
          description="Abra o link dela e digite a sua senha para criar a conta. O link vale por 24 horas."
        />
        <Typography.Paragraph className={styles.helper}>
          Não chegou em alguns minutos? Veja a caixa de spam ou confira se o endereço está certo e{" "}
          <a href="/auth/cadastro" className={styles.link}>faça o cadastro de novo</a>.
        </Typography.Paragraph>
      </div>
    );
  }

  return (
    <div className={styles.container}>
      {contextHolder}

      <Typography.Title level={2} className={styles.title}>
        Cadastro
      </Typography.Title>

      <Form form={form} layout="vertical" onFinish={submit} className={styles.form}>


        <Form.Item label="Nome completo:" name="fullName" extra="Sai no certificado e não pode ser alterado depois." rules={[{ required: true, message: "Digite seu nome completo" }]}>
          <Input prefix={<UserOutlined />} size="large" placeholder="Seu nome" />
        </Form.Item>

        <Form.Item label="Data de nascimento:" name="birthDate" extra="É preciso ter 18 anos ou mais." rules={[{ required: true, message: "Selecione sua data de nascimento" }]}>
          <DatePicker format="DD/MM/YYYY" size="large" style={{ width: "100%" }} disabledDate={(d) => d && (d > dayjs() || d < dayjs("1900-01-01"))}
          />
        </Form.Item>

        <Form.Item
          label="Email:"
          name="email"
          rules={[
            { required: true, message: "Digite seu email" },
            { type: "email", message: "Email inválido" },
          ]}
        >
          <Input
            prefix={<MailOutlined />}
            size="large"
            placeholder="seuemail@exemplo.com"
          />
        </Form.Item>

        <Form.Item
          label="Senha:"
          name="password"
          rules={[{ required: true, message: "Digite sua senha" }]}
        >
          <Input.Password
            prefix={<LockOutlined />}
            size="large"
            placeholder="SuaSenha#001"
          />
        </Form.Item>

        <Form.Item
          label="Confirmar senha:"
          name="confirmPassword"
          rules={[{ required: true, message: "Confirme sua senha" }]}
        >
          <Input.Password
            prefix={<LockOutlined />}
            size="large"
            placeholder="Confirme a senha"
          />
        </Form.Item>

        <Form.Item
          name="acceptedTerms"
          valuePropName="checked"
          rules={[
            {
              validator: (_, checked) =>
                checked ? Promise.resolve() : Promise.reject(new Error("Para criar a conta, aceite os termos de uso")),
            },
          ]}
        >
          <Checkbox>
            Li e aceito os{" "}
            <Link href="/termos" target="_blank" className={styles.link}>
              Termos de uso
            </Link>{" "}
            e estou ciente da{" "}
            <Link href="/privacidade" target="_blank" className={styles.link}>
              Política de privacidade
            </Link>
            .
          </Checkbox>
        </Form.Item>

        <Button
          type="primary"
          htmlType="submit"
          size="large"
          block
          loading={loading}
        >
          Cadastrar
        </Button>
      </Form>
    </div>
  );
}
