package br.edu.facens.trilhaia.core.shared;

public class ServicoIndisponivel extends RuntimeException {
    public ServicoIndisponivel(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
