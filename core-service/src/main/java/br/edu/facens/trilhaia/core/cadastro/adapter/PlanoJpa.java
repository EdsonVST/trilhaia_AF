package br.edu.facens.trilhaia.core.cadastro.adapter;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface PlanoJpa extends JpaRepository<PlanoEntity, UUID> {
    List<PlanoEntity> findByColaboradorIdOrderByCriadoEmDesc(UUID colaboradorId);
}
