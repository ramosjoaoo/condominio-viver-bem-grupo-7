package testes;

import app.DadosExemplo;
import app.SessaoCondominio;
import excecao.RegraNegocioException;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.Comparator;
import modelo.CobrancaMensal;

public final class TestesPersistencia {
    private static final Clock NOVEMBRO = Clock.fixed(Instant.parse("2026-11-26T12:00:00Z"), ZoneOffset.UTC);
    private static final Clock JANEIRO = Clock.fixed(Instant.parse("2027-01-26T12:00:00Z"), ZoneOffset.UTC);
    private static final YearMonth DEZEMBRO = YearMonth.of(2026, 12);

    private TestesPersistencia() {
    }

    public static void main(String[] args) throws Exception {
        Path pasta = Files.createTempDirectory("viver-bem-teste-");
        Path arquivo = pasta.resolve("condominio.properties");
        try {
            testarGravacao(arquivo);
            testarReabertura(arquivo);
            testarCorrompido(arquivo);
            System.out.println("APROVADO: persistência, vínculos, histórico, falhas e reabertura.");
        } finally {
            try (var caminhos = Files.walk(pasta)) {
                for (Path caminho : caminhos.sorted(Comparator.reverseOrder()).toList()) {
                    Files.deleteIfExists(caminho);
                }
            }
        }
    }

    private static void testarGravacao(Path arquivo) throws Exception {
        try (SessaoCondominio sessao = new SessaoCondominio(arquivo, NOVEMBRO)) {
            conferir(sessao.consulta().listarUnidades().isEmpty(), "Primeiro início");
            sessao.alterar(DadosExemplo::carregar);
            sessao.alterar(s -> s.gerarCobranca(1, 1, DEZEMBRO));
            sessao.alterar(s -> s.alterarUnidade(1, "AP-999", new BigDecimal("400"), 2));
            sessao.alterar(s -> s.cadastrarResponsavel(4, "Teste = A; B", ""));
            String antes = Files.readString(arquivo);
            try {
                sessao.alterar(s -> {
                    s.cadastrarResponsavel(5, "Temporário");
                    s.gerarCobranca(2, 1, DEZEMBRO);
                });
                throw new AssertionError("Deveria impedir a cobrança duplicada.");
            } catch (RegraNegocioException erro) {
                conferir(erro.getMessage().contains("competência"), "Duplicidade");
            }
            conferir(sessao.consulta().listarResponsaveis().size() == 4, "Falha não altera a sessão");
            conferir(antes.equals(Files.readString(arquivo)), "Falha não altera o arquivo");
        }
    }

    private static void testarReabertura(Path arquivo) throws Exception {
        try (SessaoCondominio sessao = new SessaoCondominio(arquivo, JANEIRO)) {
            var servico = sessao.consulta();
            conferir(servico.buscarResponsavel(4).getNome().equals("Teste = A; B"), "Texto UTF-8");
            conferir(servico.listarReservas().size() == 3 && servico.buscarReserva(3).isCancelada(),
                    "Reservas históricas e cancelamento");
            conferir(servico.buscarReserva(1).getUnidade() == servico.buscarUnidade(1), "Unidade canônica");
            conferir(servico.buscarUnidade(1).getResponsavel() == servico.buscarResponsavel(2), "Responsável canônico");
            CobrancaMensal cobranca = servico.buscarCobranca(1);
            conferir(cobranca.getItens().size() == 2, "Itens restaurados");
            conferir(cobranca.getTotal().compareTo(new BigDecimal("450")) == 0, "Valor histórico");
            conferir(cobranca.getIdentificacaoUnidade().equals("AP-101"), "Identificação histórica");
            conferir(servico.buscarUnidade(1).getIdentificacao().equals("AP-999"), "Identificação atual");
            conferir(servico.buscarUnidade(1).calcularTaxa().compareTo(new BigDecimal("400")) == 0, "Nova base");
            try (SessaoCondominio outra = new SessaoCondominio(arquivo, JANEIRO)) {
                throw new AssertionError("Duas sessões abertas no mesmo arquivo.");
            } catch (IOException erro) {
                conferir(erro.getMessage().contains("outra janela"), "Sessão concorrente");
            }
        }
    }

    private static void testarCorrompido(Path arquivo) throws IOException {
        String texto = "formato=1\nresponsaveis=1\nresponsavel.0.codigo=codigo-invalido\n";
        Files.writeString(arquivo, texto);
        try (SessaoCondominio ignorada = new SessaoCondominio(arquivo, JANEIRO)) {
            throw new AssertionError("Deveria recusar arquivo corrompido.");
        } catch (IOException esperado) {
            conferir(Files.readString(arquivo).equals(texto), "Arquivo corrompido preservado");
        }
    }

    private static void conferir(boolean condicao, String teste) {
        if (!condicao) {
            throw new AssertionError(teste);
        }
    }
}
