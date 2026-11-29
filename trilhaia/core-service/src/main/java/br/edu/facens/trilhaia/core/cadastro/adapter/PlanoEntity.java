package br.edu.facens.trilhaia.core.cadastro.adapter;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "plano_estudo")
public class PlanoEntity {
    @Id UUID id;
    UUID colaboradorId;
    @Column(length = 4000) String conteudo;
    Instant criadoEm;
}
