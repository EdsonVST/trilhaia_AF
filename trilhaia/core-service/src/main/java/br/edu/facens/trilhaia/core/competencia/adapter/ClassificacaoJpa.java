package br.edu.facens.trilhaia.core.competencia.adapter;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface ClassificacaoJpa extends JpaRepository<ClassificacaoEntity, UUID> {
    List<ClassificacaoEntity> findByColaboradorIdOrderByCriadaEmDesc(UUID colaboradorId);
}
