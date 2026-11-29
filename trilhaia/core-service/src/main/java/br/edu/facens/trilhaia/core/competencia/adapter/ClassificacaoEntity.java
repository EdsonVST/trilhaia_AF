package br.edu.facens.trilhaia.core.competencia.adapter;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "classificacao")
public class ClassificacaoEntity {
    @Id UUID id;
    UUID colaboradorId;
    String nivel;
    double confianca;
    String versaoModelo;
    double notaAvaliacao;
    Instant criadaEm;
}
