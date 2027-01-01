import Link from "next/link";

import LegalPage, { PrivacyEmail } from "@/components/legal/LegalPage";
import { brand } from "@/lib/brand";
import { legal } from "@/lib/legal";

export default function TermsPage() {
  return (
    <LegalPage title="Termos de uso">
      <p>
        Estas são as regras para usar a {brand.name}, mantida por{" "}
        {legal.controller ? <strong>{legal.controller}</strong> : "quem administra esta instalação"}. Ao criar uma
        conta, você concorda com elas.
      </p>

      <h2>Quem pode usar</h2>
      <p>
        Qualquer pessoa pode ver o catálogo. Para estudar e receber certificados, é preciso criar uma conta e ter 18
        anos ou mais. Os cursos e os certificados são gratuitos.
      </p>

      <h2>Sua conta</h2>
      <ul>
        <li>Use seus dados verdadeiros. O nome do cadastro sai no certificado e você não pode trocá-lo depois.</li>
        <li>Se o nome estiver errado, peça a correção pelo e-mail no fim desta página.</li>
        <li>A conta é só sua. Guarde a senha e não empreste o acesso.</li>
      </ul>

      <h2>Certificados</h2>
      <ul>
        <li>
          O certificado é de <strong>curso livre</strong>. Ele não é diploma, não equivale a curso técnico, de graduação
          ou de pós-graduação e não habilita para uma profissão.
        </li>
        <li>Quem recebe o certificado, como uma empresa ou escola, decide se o aceita e para quê.</li>
        <li>Ele só é emitido depois de assistir às aulas e de o pedido ser aprovado.</li>
        <li>Um certificado obtido com fraude pode ser cancelado.</li>
      </ul>

      <h2>O que não é permitido</h2>
      <ul>
        <li>Usar o nome ou os dados de outra pessoa.</li>
        <li>Burlar o registro das aulas, falsificar certificados ou usar robôs para criar contas.</li>
        <li>Tentar acessar dados de outras pessoas ou atrapalhar o funcionamento do site.</li>
        <li>Publicar conteúdo ilegal, ofensivo ou que viole os direitos de alguém.</li>
      </ul>
      <p>
        Se encontrar uma falha de segurança, avise pelo e-mail abaixo antes de divulgá-la. Nós agradecemos.
      </p>

      <h2>Professores</h2>
      <ul>
        <li>O perfil de professor depende de aprovação e pode ser retirado.</li>
        <li>O professor responde pelo que publica e só pode usar material próprio ou que tenha autorização para usar.</li>
        <li>O conteúdo continua sendo dele. Ao publicar, ele permite que a {brand.name} o mostre no site.</li>
        <li>Os cursos passam por aprovação antes de entrar no catálogo e podem ser retirados depois.</li>
      </ul>

      <h2>Conteúdo e código</h2>
      <p>
        Os vídeos ficam no YouTube e pertencem aos autores. O programa que faz a {brand.name} funcionar é software
        livre, sob a licença AGPL-3.0, e o{" "}
        <a href={brand.sourceUrl} target="_blank" rel="noopener noreferrer">
          código-fonte
        </a>{" "}
        é público. Se um curso usar algo seu sem permissão, escreva para nós com o link da página.
      </p>

      <h2>Funcionamento do site</h2>
      <p>
        A {brand.name} é um projeto gratuito. Cuidamos para que funcione bem, mas ela pode ficar fora do ar, mudar ou
        ser encerrada, e um curso pode sair do catálogo. Se for encerrada, avisaremos antes, para você baixar os seus
        certificados. Isso não tira nenhum direito que a lei garante a você.
      </p>

      <h2>Suspensão e encerramento da conta</h2>
      <p>
        Você pode excluir a conta quando quiser, no seu perfil. Podemos suspender contas que não sigam estas regras. Quem
        discordar da suspensão pode pedir uma nova análise por e-mail.
      </p>

      <h2>Mudanças, lei e contato</h2>
      <p>
        A data no início da página mostra a versão em vigor. Mudanças importantes serão avisadas por e-mail ou no site
        antes de valer. Estes termos seguem as leis do Brasil. Os dados pessoais são tratados conforme a{" "}
        <Link href="/privacidade">Política de privacidade</Link>. Dúvidas: <PrivacyEmail />.
      </p>
    </LegalPage>
  );
}
