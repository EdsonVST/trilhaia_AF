package br.edu.facens.trilhaia.core.treinamento;

import br.edu.facens.trilhaia.core.treinamento.domain.StatusTreinamento;
import br.edu.facens.trilhaia.core.treinamento.domain.Treinamento;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TreinamentoTest {

    @Test
    void novaSolicitacaoComecaPendente() {
        assertEquals(StatusTreinamento.PENDENTE, Treinamento.novo(1000).getStatus());
    }

    @Test
    void statusNuncaVoltaEEstadoFinalNaoMuda() {
        Treinamento t = Treinamento.novo(1000);
        assertTrue(t.avancar(StatusTreinamento.PROCESSANDO, "ok", null));
        assertFalse(t.avancar(StatusTreinamento.ENFILEIRADO, "atrasado", null));
        assertTrue(t.avancar(StatusTreinamento.CONCLUIDO, "fim", 0.9));
        assertFalse(t.avancar(StatusTreinamento.FALHOU, "duplicado", null));
        assertEquals(0.9, t.getAcuracia());
    }

    @Test
    void rejeitaQuantidadeInvalida() {
        assertThrows(IllegalArgumentException.class, () -> Treinamento.novo(1));
    }
}
