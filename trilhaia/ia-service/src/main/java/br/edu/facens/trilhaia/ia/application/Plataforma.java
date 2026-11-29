package br.edu.facens.trilhaia.ia.application;

import br.edu.facens.trilhaia.ia.domain.Curso;
import br.edu.facens.trilhaia.ia.domain.Perfil;

import java.util.List;
import java.util.UUID;

/** Porta para o core-service. */
public interface Plataforma {
    Perfil perfil(UUID colaboradorId);
    List<Curso> cursos();
    void registrarPlano(UUID colaboradorId, String conteudo);
}
