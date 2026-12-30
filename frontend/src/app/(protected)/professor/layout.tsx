"use client";

import { useEffect } from "react";
import { useRouter } from "next/navigation";
import { AppstoreOutlined, PlusCircleOutlined, ReadOutlined } from "@ant-design/icons";
import { Spin } from "antd";

import AppShell, { NavItem } from "@/components/layout/shell/AppShell";
import { useAuth } from "@/hooks/useAuth";
import { homeByRole } from "@/lib/home";

const navItems: NavItem[] = [
  { name: "Cursos que ensino", shortName: "Cursos", Icon: AppstoreOutlined, path: "/professor/cursos" },
  { name: "Criar curso", Icon: PlusCircleOutlined, path: "/professor/criar-curso" },
  { name: "Área do aluno", shortName: "Aluno", Icon: ReadOutlined, path: "/aluno/dashboard" },
];

export default function ProfessorLayout({ children }: { children: React.ReactNode }) {
  const router = useRouter();
  const { user } = useAuth();
  const isTeacher = user?.role === "TEACHER";

  useEffect(() => {
    if (user && !isTeacher) router.replace(homeByRole[user.role]);
  }, [user, isTeacher, router]);

  return <AppShell navItems={navItems}>{isTeacher ? children : <Spin size="large" />}</AppShell>;
}
