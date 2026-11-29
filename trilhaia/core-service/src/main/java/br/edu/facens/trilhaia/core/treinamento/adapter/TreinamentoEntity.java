package br.edu.facens.trilhaia.core.treinamento.adapter;

import br.edu.facens.trilhaia.core.treinamento.domain.StatusTreinamento;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "treinamento")
public class TreinamentoEntity {
    @Id UUID id;
    int amostras;
    @Enumerated(EnumType.STRING) @Column(length = 20) StatusTreinamento status;
    Instant criadoEm;
    Instant atualizadoEm;
    @Column(length = 500) String mensagem;
    Double acuracia;
    @Column(length = 2000) String historico;
}
