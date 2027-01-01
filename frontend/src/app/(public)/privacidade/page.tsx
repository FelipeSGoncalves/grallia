import Link from "next/link";

import LegalPage, { PrivacyEmail } from "@/components/legal/LegalPage";
import { brand } from "@/lib/brand";
import { legal } from "@/lib/legal";

export default function PrivacyPage() {
  return (
    <LegalPage title="Política de privacidade">
      <p>
        Esta página explica quais dados pessoais a {brand.name} guarda, para que servem, por quanto tempo ficam e como
        você pode pedir para ver, corrigir ou apagar os seus. Ela segue a Lei Geral de Proteção de Dados (LGPD, Lei nº
        13.709/2018).
      </p>

      <h2>Quem responde pelos dados</h2>
      <p>
        {legal.controller ? <strong>{legal.controller}</strong> : "O responsável por esta instalação"} é quem decide
        como os dados são usados na {brand.name} (o controlador, na LGPD). Para qualquer assunto sobre os seus dados,
        escreva para <PrivacyEmail />.
      </p>

      <h2>Quais dados guardamos e para quê</h2>
      <ul>
        <li>
          <strong>Conta:</strong> nome, data de nascimento, e-mail e senha. O nome sai no certificado, a data confirma
          que você tem 18 anos ou mais e o e-mail serve para entrar e recuperar a senha. A senha é guardada
          embaralhada, de um jeito que nem nós conseguimos ler.
        </li>
        <li>
          <strong>Estudo:</strong> cursos em que você se inscreveu, tempo assistido, aulas concluídas e datas. Servem
          para mostrar o seu progresso e confirmar que o curso foi concluído.
        </li>
        <li>
          <strong>Certificado:</strong> nome, curso, carga horária, data de conclusão e campus, quando houver.
        </li>
        <li>
          <strong>Pedido para ser professor:</strong> só se você pedir. Inclui formação, instituição, experiência,
          proposta de curso e, se quiser, um link do seu perfil profissional.
        </li>
        <li>
          <strong>Aceite:</strong> a data e a versão dos termos de uso que você aceitou.
        </li>
        <li>
          <strong>Segurança:</strong> o endereço IP é usado por até uma hora para limitar tentativas de login e de
          cadastro. Os registros técnicos do sistema identificam a conta por um número, sem nome nem e-mail.
        </li>
      </ul>
      <p>
        Não pedimos CPF, endereço nem telefone. Não vendemos dados, não mostramos anúncios e não usamos ferramentas de
        rastreamento próprias.
      </p>

      <h2>Por que podemos usar esses dados</h2>
      <p>
        Os dados da conta, do estudo, do certificado e do pedido para ser professor são necessários para entregar o
        serviço que você pediu (art. 7º, V, da LGPD). Os de segurança protegem as contas e o sistema, o que é um
        interesse legítimo (art. 7º, IX).
      </p>

      <h2>Quem pode ver</h2>
      <ul>
        <li>
          <strong>A administração da {brand.name}</strong> vê os dados da conta, os pedidos de certificado e os pedidos
          para ser professor.
        </li>
        <li>
          <strong>Quem tiver o código ou o arquivo do seu certificado</strong> vê o nome, o curso, a carga horária, a
          data e o campus na página de verificação. É assim que uma empresa ou escola confirma que ele é verdadeiro.
        </li>
        <li>
          <strong>Todos os visitantes</strong> veem o nome do professor na página do curso dele.
        </li>
      </ul>

      <h2>Outros serviços que participam</h2>
      <ul>
        <li>
          <strong>YouTube (Google):</strong> os vídeos das aulas ficam lá. Ao abrir uma aula, o YouTube recebe o seu
          endereço IP e pode usar cookies próprios, conforme a{" "}
          <a href="https://policies.google.com/privacy?hl=pt-BR" target="_blank" rel="noopener noreferrer">
            política do Google
          </a>
          .
        </li>
        <li>
          <strong>Serviço de e-mail:</strong> recebe o seu endereço de e-mail para entregar os links de confirmação do cadastro e
          de nova senha e o aviso de conta sem uso.
        </li>
        <li>
          <strong>Cloudflare:</strong> protege o site e faz a ligação entre o seu navegador e o nosso servidor. Por
          isso, os dados passam por ela.
        </li>
      </ul>
      <p>Essas empresas podem tratar os dados fora do Brasil. Também podemos ter de entregar dados por ordem judicial.</p>

      <h2>Cookies e dados no seu navegador</h2>
      <p>
        Usamos um único cookie, que mantém você conectado por até 12 horas e é apagado quando você sai. O navegador
        também guarda o tema escolhido e o último curso aberto, só para facilitar o uso. Nada disso serve para
        publicidade.
      </p>

      <h2>Por quanto tempo guardamos</h2>
      <ul>
        <li>Os dados da conta, do estudo e dos certificados ficam enquanto a conta existir.</li>
        <li>
          Você exclui a conta no seu perfil, e apagamos tudo isso na hora. O código e o QR Code dos seus certificados param de funcionar,
          mas o arquivo PDF que você guardou ainda pode ser conferido na página de verificação.
        </li>
        <li>
          Uma conta de aluno ou professor que fica 2 anos sem uso é apagada do mesmo jeito. Avisamos por e-mail pelo menos
          30 dias antes, e basta entrar para mantê-la. Contas suspensas não entram nessa regra: para apagar a sua, escreva
          para o e-mail de contato.
        </li>
        <li>Se você for professor, os cursos que criou continuam no site, sem o seu nome.</li>
        <li>As cópias de segurança podem manter os dados apagados por até 30 dias.</li>
        <li>Um cadastro sem o e-mail confirmado é apagado em cerca de 24 horas.</li>
        <li>O link de nova senha vale por 30 minutos.</li>
      </ul>

      <h2>Seus direitos</h2>
      <p>Pela LGPD (art. 18), você pode pedir, de graça:</p>
      <ul>
        <li>a confirmação de que usamos os seus dados e uma cópia deles;</li>
        <li>a correção do que estiver errado, inclusive o nome;</li>
        <li>a exclusão da conta e dos dados, ou o bloqueio do que for desnecessário;</li>
        <li>os dados em um formato que possa ser levado para outro serviço;</li>
        <li>a lista de com quem os dados foram compartilhados;</li>
        <li>a interrupção de um uso com o qual você não concorda.</li>
      </ul>
      <p>
        No seu perfil, você baixa uma cópia dos dados, corrige o e-mail e a data de nascimento e exclui a conta. Para o
        resto, como corrigir o nome, escreva para <PrivacyEmail />,
        de preferência do e-mail da sua conta. Respondemos em até 15 dias. Se a resposta não resolver, você pode
        reclamar à{" "}
        <a href="https://www.gov.br/anpd/pt-br" target="_blank" rel="noopener noreferrer">
          Agência Nacional de Proteção de Dados (ANPD)
        </a>
        .
      </p>

      <h2>Menores de idade</h2>
      <p>
        A {brand.name} é só para maiores de 18 anos. Se soubermos que uma conta é de uma criança ou de um adolescente,
        ela será apagada. Se você souber de um caso, avise pelo e-mail acima.
      </p>

      <h2>Segurança</h2>
      <p>
        O acesso é restrito, a conexão é criptografada e fazemos cópias de segurança. Nenhum sistema é totalmente
        seguro: se houver um vazamento que possa prejudicar você, avisaremos você e a ANPD.
      </p>

      <h2>Mudanças nesta política</h2>
      <p>
        A data no início da página mostra a versão em vigor. Mudanças importantes serão avisadas por e-mail ou no site
        antes de valer. Veja também os <Link href="/termos">Termos de uso</Link>.
      </p>
    </LegalPage>
  );
}
