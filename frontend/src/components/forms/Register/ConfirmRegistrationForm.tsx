"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { Alert, Button, Form, Input, Typography } from "antd";
import { LockOutlined } from "@ant-design/icons";

import { useAuth } from "@/hooks/useAuth";
import { homeByRole } from "@/lib/home";
import { errorMessage } from "@/services/api";
import { confirmRegistration } from "@/services/authService";
import styles from "../Login/LoginForm.module.css";

export default function ConfirmRegistrationForm() {
  const router = useRouter();
  const { setUser } = useAuth();
  // null até ler o endereço, que só existe no navegador
  const [token, setToken] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const readToken = () => {
      setToken(window.location.hash.slice(1));
      setError(null);
    };
    readToken();
    // Abrir um link mais novo na mesma aba muda só o que vem depois do "#"
    window.addEventListener("hashchange", readToken);
    return () => window.removeEventListener("hashchange", readToken);
  }, []);

  const onFinish = async ({ password }: { password: string }) => {
    setLoading(true);
    setError(null);
    try {
      const user = await confirmRegistration(token ?? "", password);
      setUser(user);
      router.push(homeByRole[user.role]);
    } catch (err: unknown) {
      setError(errorMessage(err, "Não foi possível confirmar o cadastro. Tente novamente."));
      setLoading(false);
    }
  };

  return (
    <div className={styles.container}>
      <Typography.Title level={2} className={styles.title}>
        Confirmar cadastro
      </Typography.Title>

      {token === "" && (
        <Alert type="error" showIcon message="Este link está incompleto. Abra o link do e-mail ou cadastre-se de novo." />
      )}

      {token && (
        <>
          {error && <Alert type="error" showIcon message={error} />}

          <Form layout="vertical" onFinish={onFinish} className={styles.form}>
            <Form.Item
              label="Senha:"
              name="password"
              extra="A mesma que você escolheu no cadastro."
              rules={[{ required: true, message: "Digite a sua senha" }]}
            >
              <Input.Password prefix={<LockOutlined />} autoComplete="current-password" size="large" />
            </Form.Item>

            <Button type="primary" htmlType="submit" block loading={loading} size="large">
              Confirmar e entrar
            </Button>
          </Form>
        </>
      )}

      <Typography.Paragraph className={styles.helper}>
        <Link href="/auth/cadastro" className={styles.link}>Fazer o cadastro de novo</Link>
      </Typography.Paragraph>
    </div>
  );
}
