package br.edu.facens.trilhaia.core.cadastro.domain;

import java.util.List;
import java.util.UUID;

public record Colaborador(UUID id, String nome, String email, String cargo, List<String> interesses) {

    public Colaborador {
        if (nome == null || nome.isBlank()) throw new IllegalArgumentException("Nome é obrigatório");
        if (email == null || !email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+"))
            throw new IllegalArgumentException("E-mail inválido");
        email = email.toLowerCase();
        interesses = interesses == null ? List.of()
                : interesses.stream().map(String::trim).filter(s -> !s.isEmpty()).toList();
    }
}
