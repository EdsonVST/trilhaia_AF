package br.edu.facens.trilhaia.core.cadastro.adapter;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface ColaboradorJpa extends JpaRepository<ColaboradorEntity, UUID> {
    boolean existsByEmail(String email);
}
