"use client";

import { AppstoreOutlined, HomeOutlined, PlayCircleOutlined, SafetyCertificateOutlined, UserOutlined } from "@ant-design/icons";

import AppShell, { NavItem } from "@/components/layout/shell/AppShell";

const navItems: NavItem[] = [
  { name: "Início", Icon: HomeOutlined, path: "/aluno/dashboard" },
  { name: "Catálogo de cursos", shortName: "Cursos", Icon: AppstoreOutlined, path: "/aluno/cursos" },
  { name: "Meus cursos", Icon: PlayCircleOutlined, path: "/aluno/meus-cursos" },
  { name: "Certificados", Icon: SafetyCertificateOutlined, path: "/aluno/certificados" },
  { name: "Perfil", Icon: UserOutlined, path: "/aluno/perfil" },
];

export default function AlunoLayout({ children }: { children: React.ReactNode }) {
  return <AppShell navItems={navItems}>{children}</AppShell>;
}
