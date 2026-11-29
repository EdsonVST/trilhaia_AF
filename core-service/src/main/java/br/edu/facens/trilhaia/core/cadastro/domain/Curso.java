package br.edu.facens.trilhaia.core.cadastro.domain;

import java.util.UUID;

public record Curso(UUID id, String titulo, String descricao, Nivel nivel, int cargaHoraria) {

    public Curso {
        if (titulo == null || titulo.isBlank()) throw new IllegalArgumentException("Título é obrigatório");
        if (nivel == null) throw new IllegalArgumentException("Nível é obrigatório");
        if (cargaHoraria <= 0) throw new IllegalArgumentException("Carga horária deve ser positiva");
    }
}
