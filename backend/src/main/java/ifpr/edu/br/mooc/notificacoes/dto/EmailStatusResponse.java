package ifpr.edu.br.mooc.notificacoes.dto;

/**
 * @param sender remetente das mensagens, ou nulo se o envio está desligado
 */
public record EmailStatusResponse(boolean enabled, String sender) {
}
