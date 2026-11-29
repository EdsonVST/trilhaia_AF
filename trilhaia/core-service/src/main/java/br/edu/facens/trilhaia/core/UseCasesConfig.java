package br.edu.facens.trilhaia.core;

import br.edu.facens.trilhaia.core.cadastro.application.*;
import br.edu.facens.trilhaia.core.competencia.application.*;
import br.edu.facens.trilhaia.core.treinamento.application.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Liga os casos de uso (Java puro) aos adaptadores. */
@Configuration
public class UseCasesConfig {

    @Bean
    CadastroService cadastroService(CadastroRepositorio repositorio) {
        return new CadastroService(repositorio);
    }

    @Bean
    ClassificacaoService classificacaoService(CadastroService cadastro, ClassificadorCompetencia classificador,
                                              ClassificacaoRepositorio repositorio) {
        return new ClassificacaoService(cadastro, classificador, repositorio);
    }

    @Bean
    SolicitarTreinamentoService solicitarTreinamentoService(TreinamentoRepositorio repositorio,
                                                            PublicadorTreinamento publicador) {
        return new SolicitarTreinamentoService(repositorio, publicador);
    }

    @Bean
    AcompanharTreinamentoService acompanharTreinamentoService(TreinamentoRepositorio repositorio) {
        return new AcompanharTreinamentoService(repositorio);
    }
}
