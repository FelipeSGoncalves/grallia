"use client";

import { useState } from "react";
import dayjs from "dayjs";
import { message } from "antd";

import { registerUser, login } from "@/services/authService";
import { ApiError } from "@/services/api";
import { legal } from "@/lib/legal";
import { isAdult, isValidBirthDate, passwordMatch } from "@/components/forms/Register/validators";

export interface RegisterPayload {
  fullName: string;
  email: string;
  password: string;
  confirmPassword: string;
  birthDate: dayjs.Dayjs;
}

export function useRegister() {
  const [loading, setLoading] = useState(false);
  // Preenchido quando falta a pessoa confirmar o e-mail
  const [emailSentTo, setEmailSentTo] = useState<string | null>(null);
  const [messageApi, contextHolder] = message.useMessage();

  const submit = async (values: RegisterPayload) => {
    try {
      setLoading(true);

      // 🔍 Validações antes do fetch
      if (!isValidBirthDate(values.birthDate)) {
        messageApi.error("Data de nascimento inválida.");
        return;
      }

      if (!isAdult(values.birthDate)) {
        messageApi.error("A plataforma é só para maiores de 18 anos.");
        return;
      }

      if (!passwordMatch(values.password, values.confirmPassword)) {
        messageApi.error("As senhas não coincidem.");
        return;
      }

      // monta payload final
      const payload = {
        fullName: values.fullName.trim(),
        email: values.email.trim(),
        password: values.password.trim(),
        birthDate: values.birthDate.format("YYYY-MM-DD"),
        acceptedTermsVersion: legal.version,
      };

      // 📌 Faz o cadastro
      const created = await registerUser(payload);
      if (!created) {
        setEmailSentTo(payload.email);
        window.scrollTo({ top: 0 });
        return;
      }

      // Login automático
      await login({
        email: payload.email,
        password: payload.password,
      });

      messageApi.success("Cadastro realizado com sucesso!");
      window.location.href = "/aluno/dashboard";

    } catch (err: unknown) {
      console.error("Erro ao cadastrar:", err);

      if (err instanceof ApiError) {
        const details = err.details as {
          message?: string;
          errors?: Record<string, string>;
        };

        if (details?.errors) {
          const first = Object.values(details.errors)[0];
          if (first) {
            messageApi.error(first);
            return;
          }
        }

        if (details?.message) {
          messageApi.error(details.message);
          return;
        }
      }

      messageApi.error("Erro inesperado ao cadastrar.");
    } finally {
      setLoading(false);
    }
  };

  return { submit, loading, contextHolder, emailSentTo };
}
