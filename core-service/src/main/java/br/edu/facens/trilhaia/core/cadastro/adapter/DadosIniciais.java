package br.edu.facens.trilhaia.core.cadastro.adapter;

import br.edu.facens.trilhaia.core.cadastro.application.CadastroService;
import br.edu.facens.trilhaia.core.cadastro.domain.Nivel;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/** Carga inicial para a demonstração. */
@Component
public class DadosIniciais implements CommandLineRunner {

    private final CadastroService servico;

    DadosIniciais(CadastroService servico) {
        this.servico = servico;
    }

    @Override
    public void run(String... args) {
        if (!servico.listarCursos().isEmpty()) return;
        servico.cadastrarCurso("Lógica de Programação", "Fundamentos de algoritmos, variáveis e estruturas de controle", Nivel.INICIANTE, 20);
        servico.cadastrarCurso("Introdução à Nuvem", "Conceitos de cloud computing, serviços e segurança básica", Nivel.INICIANTE, 16);
        servico.cadastrarCurso("LGPD na Prática", "Proteção de dados pessoais, consentimento e segurança da informação", Nivel.INICIANTE, 8);
        servico.cadastrarCurso("APIs REST com Spring Boot", "Desenvolvimento de APIs Java, testes e arquitetura hexagonal", Nivel.INTERMEDIARIO, 32);
        servico.cadastrarCurso("DevOps com Docker e CI/CD", "Contêineres, pipelines de integração e entrega contínua, qualidade", Nivel.INTERMEDIARIO, 24);
        servico.cadastrarCurso("Python para Machine Learning", "Dados, modelos de classificação e avaliação com scikit-learn", Nivel.INTERMEDIARIO, 40);
        servico.cadastrarCurso("Arquitetura de Microsserviços", "Gateway, mensageria com RabbitMQ, resiliência e observabilidade", Nivel.AVANCADO, 40);
        servico.cadastrarCurso("Agentes de IA e RAG", "Recuperação de documentos, embeddings e agentes com ferramentas", Nivel.AVANCADO, 24);
        servico.cadastrarColaborador("Ana Demonstração", "ana@empresa.com", "Desenvolvedora Backend", List.of("java", "microsserviços", "devops"));
        servico.cadastrarColaborador("Bruno Demonstração", "bruno@empresa.com", "Analista de Dados", List.of("python", "machine learning"));
    }
}
