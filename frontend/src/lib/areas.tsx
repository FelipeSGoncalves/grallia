import {
  BarChartOutlined,
  BgColorsOutlined,
  BookOutlined,
  CalculatorOutlined,
  CodeOutlined,
  DatabaseOutlined,
  ExperimentOutlined,
  GlobalOutlined,
  LaptopOutlined,
  MedicineBoxOutlined,
  ReadOutlined,
  ShopOutlined,
  TranslationOutlined,
} from "@ant-design/icons";

const cores = ["azul", "araucaria", "terra", "ipe-roxo", "ipe", "iguacu"];

// As áreas são cadastradas no painel, então o ícone vem de palavras do nome. A primeira que casar vale
const icones: [RegExp, typeof BookOutlined][] = [
  [/banco de dados|sql/, DatabaseOutlined],
  [/ciencia de dados|estatistica|analise/, BarChartOutlined],
  [/web|internet|redes/, GlobalOutlined],
  [/program|software|desenvolvimento/, CodeOutlined],
  [/tecnologia|informatica|computa/, LaptopOutlined],
  [/matematica|contab|financ/, CalculatorOutlined],
  [/saude|enferm|medic/, MedicineBoxOutlined],
  [/quimica|fisica|biolog|ciencia/, ExperimentOutlined],
  [/idioma|lingua|ingles|espanhol/, TranslationOutlined],
  [/design|arte|music/, BgColorsOutlined],
  [/gestao|administra|negocio|empreend|vendas/, ShopOutlined],
  [/educa|pedagog|ensino/, ReadOutlined],
];

export function getAreaStyle(area: { id: number; nome: string }) {
  const nome = area.nome.normalize("NFD").replace(/[\u0300-\u036f]/g, "").toLowerCase();

  return {
    cor: cores[area.id % cores.length],
    Icon: icones.find(([palavras]) => palavras.test(nome))?.[1] ?? BookOutlined,
  };
}
