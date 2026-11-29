package br.edu.facens.trilhaia.ia.domain;

import java.util.List;

/** Somente o necessário para a IA: sem nome nem e-mail (minimização de dados, RNF03). */
public record Perfil(String cargo, List<String> interesses, String nivel) {
}
