package br.edu.facens.trilhaia.core.cadastro.adapter;

import br.edu.facens.trilhaia.core.cadastro.domain.Nivel;
import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "curso")
public class CursoEntity {
    @Id UUID id;
    String titulo;
    @Column(length = 1000) String descricao;
    @Enumerated(EnumType.STRING) Nivel nivel;
    int cargaHoraria;
}
