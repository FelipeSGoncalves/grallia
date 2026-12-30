package ifpr.edu.br.mooc.catalogo.service;

import ifpr.edu.br.mooc.catalogo.KnowledgeArea;
import ifpr.edu.br.mooc.catalogo.repository.KnowledgeAreaRepository;
import ifpr.edu.br.mooc.usuarios.TeachingAreas;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
class TeachingAreasImpl implements TeachingAreas {

    private final KnowledgeAreaRepository knowledgeAreaRepository;

    @Override
    public Optional<String> findName(Long areaId) {
        return knowledgeAreaRepository.findById(areaId)
                .filter(KnowledgeArea::getVisible)
                .map(KnowledgeArea::getName);
    }
}
