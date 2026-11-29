package br.edu.facens.trilhaia.core.treinamento.domain;

/** A ordem importa: o status só avança, nunca volta. */
public enum StatusTreinamento {
    PENDENTE, ENFILEIRADO, PROCESSANDO, CONCLUIDO, FALHOU;

    public boolean podeIrPara(StatusTreinamento novo) {
        boolean terminal = this == CONCLUIDO || this == FALHOU;
        return !terminal && novo.ordinal() > this.ordinal();
    }
}
