package ifpr.edu.br.mooc.usuarios;

/**
 * A conta vai ser excluída. Publicado dentro da transação, antes da exclusão. As inscrições e os certificados não
 * precisam dele: o banco os apaga junto com a conta (migration V14).
 */
public record UserDeletedEvent(Long userId) {
}
