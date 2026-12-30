"use client";

import { AppstoreOutlined, DashboardOutlined, PlusCircleOutlined, SafetyCertificateOutlined, TeamOutlined } from "@ant-design/icons";

import AppShell, { NavItem } from "@/components/layout/shell/AppShell";

const navItems: NavItem[] = [
  { name: "Painel", Icon: DashboardOutlined, path: "/adm/dashboard" },
  { name: "Criar curso", Icon: PlusCircleOutlined, path: "/adm/criar-curso" },
  { name: "Cursos", Icon: AppstoreOutlined, path: "/adm/cursos" },
  { name: "Professores", shortName: "Profs.", Icon: TeamOutlined, path: "/adm/professores" },
  { name: "Solicitações", shortName: "Pedidos", Icon: SafetyCertificateOutlined, path: "/adm/solicitacoes" },
];

export default function AdminLayout({ children }: { children: React.ReactNode }) {
  return <AppShell navItems={navItems}>{children}</AppShell>;
}
