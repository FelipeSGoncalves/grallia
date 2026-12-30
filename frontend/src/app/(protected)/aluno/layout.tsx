"use client";

import { AppstoreOutlined, HomeOutlined, PlayCircleOutlined, ReadOutlined, SafetyCertificateOutlined, UserOutlined } from "@ant-design/icons";

import AppShell, { NavItem } from "@/components/layout/shell/AppShell";
import { useAuth } from "@/hooks/useAuth";

const navItems: NavItem[] = [
  { name: "Início", Icon: HomeOutlined, path: "/aluno/dashboard" },
  { name: "Catálogo de cursos", shortName: "Cursos", Icon: AppstoreOutlined, path: "/aluno/cursos" },
  { name: "Meus cursos", Icon: PlayCircleOutlined, path: "/aluno/meus-cursos" },
  { name: "Certificados", Icon: SafetyCertificateOutlined, path: "/aluno/certificados" },
  { name: "Perfil", Icon: UserOutlined, path: "/aluno/perfil" },
];

// Com seis itens, a barra do celular só comporta nomes menores
const teacherShortNames: Record<string, string> = { "/aluno/meus-cursos": "Meus", "/aluno/certificados": "Certif." };

const teacherNavItems: NavItem[] = [
  ...navItems.map((item) => ({ ...item, shortName: teacherShortNames[item.path] ?? item.shortName })),
  { name: "Área do professor", shortName: "Ensinar", Icon: ReadOutlined, path: "/professor/cursos" },
];

export default function AlunoLayout({ children }: { children: React.ReactNode }) {
  const { user } = useAuth();

  return <AppShell navItems={user?.role === "TEACHER" ? teacherNavItems : navItems}>{children}</AppShell>;
}
