package br.edu.facens.trilhaia.core.cadastro.application;

import br.edu.facens.trilhaia.core.cadastro.domain.Colaborador;
import br.edu.facens.trilhaia.core.cadastro.domain.Curso;
import br.edu.facens.trilhaia.core.cadastro.domain.PlanoEstudo;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Porta de saída: o caso de uso não sabe que existe JPA ou PostgreSQL. */
public interface CadastroRepositorio {
    Colaborador salvar(Colaborador colaborador);
    Optional<Colaborador> buscarColaborador(UUID id);
    List<Colaborador> listarColaboradores();
    boolean existeEmail(String email);
    Curso salvar(Curso curso);
    List<Curso> listarCursos();
    PlanoEstudo salvar(PlanoEstudo plano);
    List<PlanoEstudo> listarPlanos(UUID colaboradorId);
}
