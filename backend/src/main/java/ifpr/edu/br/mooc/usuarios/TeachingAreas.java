package ifpr.edu.br.mooc.usuarios;

import java.util.Optional;

/**
 * Áreas em que um professor pode ensinar. Quem responde é o catálogo, para as contas não dependerem dele.
 */
public interface TeachingAreas {

    /**
     * Nome da área, ou vazio se ela não existir ou estiver oculta.
     */
    Optional<String> findName(Long areaId);
}
