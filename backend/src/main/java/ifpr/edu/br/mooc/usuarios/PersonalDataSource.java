package ifpr.edu.br.mooc.usuarios;

/**
 * Dados pessoais guardados por outro módulo, para o arquivo que a pessoa baixa no perfil. Quem passar a guardar
 * dados de uma pessoa precisa implementar esta interface.
 */
public interface PersonalDataSource {

    /** Nome da seção no arquivo. */
    String section();

    Object collect(Long userId);
}
