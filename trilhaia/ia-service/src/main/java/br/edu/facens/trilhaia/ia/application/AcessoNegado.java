package br.edu.facens.trilhaia.ia.application;

public class AcessoNegado extends RuntimeException {
    public AcessoNegado(String mensagem) {
        super(mensagem);
    }
}
