package br.edu.facens.trilhaia.core.cadastro.adapter;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "colaborador")
public class ColaboradorEntity {
    @Id UUID id;
    String nome;
    @Column(unique = true) String email;
    String cargo;
    @Column(length = 1000) String interesses;
}
