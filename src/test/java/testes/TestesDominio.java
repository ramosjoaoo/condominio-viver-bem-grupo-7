package testes;

import excecao.RegraNegocioException;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import modelo.Apartamento;
import modelo.CobrancaMensal;
import modelo.Cobertura;
import modelo.ItemCobranca;
import modelo.ReservaSalao;
import modelo.Responsavel;
import modelo.SalaComercial;
import modelo.Unidade;
import servico.CondominioService;

public final class TestesDominio {
    private static int verificacoes;
    private static final Clock RELOGIO = Clock.fixed(Instant.parse("2026-11-23T15:00:00Z"),
            ZoneId.of("America/Sao_Paulo"));
    private static final YearMonth MES = YearMonth.of(2026, 12);

    private TestesDominio() {
    }

    public static void main(String[] args) throws Exception {
        testarModelos();
        testarCadastros();
        testarReservas();
        testarCobrancas();
        testarComposicao();
        testarNovoSubtipo();
        System.out.println("APROVADO: " + verificacoes + " verificações de domínio.");
    }

    private static void testarModelos() throws Exception {
        Responsavel pessoa = new Responsavel(1, " Ana ");
        verificar(pessoa.getNome().equals("Ana"), "Nome normalizado");
        verificar(pessoa.getTelefone().isEmpty(), "Construtor sem telefone");
        valor("300.00", new Apartamento(1, "A", decimal("300"), pessoa).calcularTaxa());
        valor("450.00", new Cobertura(2, "C", decimal("300"), pessoa).calcularTaxa());
        valor("360.00", new SalaComercial(3, "S", decimal("300"), pessoa).calcularTaxa());
        valor("450.02", new Cobertura(4, "C2", decimal("300.01"), pessoa).calcularTaxa());
        esperarRegra("positivo", () -> new Responsavel(0, "Ana"));
        esperarRegra("em branco", () -> new Responsavel(1, "  "));
        esperarRegra("em branco", () -> new Apartamento(1, " ", decimal("300"), pessoa));
        esperarRegra("positivo", () -> new Apartamento(1, "A", decimal("0"), pessoa));
        esperarRegra("positivo", () -> new Apartamento(1, "A", decimal("-1"), pessoa));
        esperarRegra("positivo", () -> new Apartamento(1, "A", decimal("0.001"), pessoa));
        esperarRegra("responsável", () -> new Apartamento(1, "A", decimal("300"), null));
        esperarRegra("obrigatório", () -> new Apartamento(1, "A", null, pessoa));
        esperarRegra("obrigatória", () -> new ReservaSalao(1, null, decimal("150"), null));
        System.out.println("OK - modelos, valores e validações");
    }

    private static void testarCadastros() throws Exception {
        CondominioService servico = novoServico();
        Responsavel ana = servico.buscarResponsavel(1);
        verificar(servico.buscarResponsavel("  aNA ").size() == 1, "Busca ignora caixa e bordas");
        verificar(servico.buscarResponsavel("inexistente").isEmpty(), "Busca sem resultado");
        esperarRegra("código", () -> servico.cadastrarResponsavel(1, "Outra"));
        esperarRegra("não encontrado", () -> servico.buscarResponsavel(99));
        esperarRegra("em branco", () -> servico.buscarResponsavel(" "));
        servico.alterarResponsavel(1, "Ana Maria", "");
        verificar(ana.getNome().equals("Ana Maria"), "Alteração preserva a associação");
        esperarRegra("em branco", () -> servico.alterarResponsavel(1, "", "outro"));
        verificar(ana.getTelefone().equals(""), "Alteração inválida não é parcial");
        esperarRegra("vinculada", () -> servico.removerResponsavel(1));
        esperarRegra("identificação", () -> servico.cadastrarUnidade(
                new Apartamento(4, "  ap-101 ", decimal("300"), ana)));
        esperarRegra("código", () -> servico.cadastrarUnidade(
                new Apartamento(1, "AP-999", decimal("300"), ana)));
        esperarRegra("não encontrado", () -> servico.cadastrarUnidade(
                new Apartamento(4, "AP-999", decimal("300"), new Responsavel(99, "Externo"))));
        esperarRegra("retornado", () -> servico.cadastrarUnidade(
                new Apartamento(4, "AP-999", decimal("300"), new Responsavel(1, "Duplicado"))));
        verificar(servico.buscarUnidade("aP").size() == 1, "Busca de unidade sem diferenciar caixa");
        esperarRegra("identificação", () -> servico.alterarUnidade(1, "cb-201", decimal("400"), 2));
        verificar(servico.buscarUnidade(1).getResponsavel() == ana, "Falha preserva responsável");
        esperarRegra("positivo", () -> servico.alterarUnidade(1, "AP-900", decimal("-1"), 2));
        verificar(servico.buscarUnidade(1).getIdentificacao().equals("AP-101"), "Falha preserva identificação");
        servico.alterarUnidade(1, "AP-102", decimal("310"), 2);
        verificar(servico.buscarUnidade(1).getResponsavel().getCodigo() == 2, "Substituição do responsável");
        servico.removerResponsavel(1);
        verificar(servico.listarResponsaveis().size() == 2, "Remoção após desvincular");
        servico.removerUnidade(1);
        verificar(servico.listarUnidades().size() == 2, "Remoção de unidade sem histórico");
        esperarListaProtegida(() -> servico.listarUnidades().clear());
        esperarListaProtegida(() -> servico.listarResponsaveis().clear());
        System.out.println("OK - CRUD, sobrecarga, busca e vínculos");
    }

    private static void testarReservas() throws Exception {
        CondominioService servico = novoServico();
        ReservaSalao reserva = servico.reservarSalao(1, 1, MES.atDay(5), decimal("150"));
        esperarRegra("reservado", () -> servico.reservarSalao(2, 2, MES.atDay(5), decimal("150")));
        esperarRegra("código", () -> servico.reservarSalao(1, 2, MES.atDay(6), decimal("150")));
        esperarRegra("passada", () -> servico.reservarSalao(2, 2,
                servico.getHoje().minusDays(1), decimal("150")));
        esperarRegra("obrigatória", () -> servico.reservarSalao(2, 2, null, decimal("150")));
        esperarRegra("positivo", () -> servico.reservarSalao(2, 2, MES.atDay(6), decimal("0")));
        esperarRegra("não encontrada", () -> servico.reservarSalao(2, 99, MES.atDay(6), decimal("150")));
        verificar(servico.listarReservas().size() == 1, "Falhas não inserem reservas");
        servico.cancelarReserva(1);
        verificar(reserva.isCancelada(), "Cancelamento mantém objeto no histórico");
        valor("0.00", reserva.calcularTaxa());
        esperarRegra("já está cancelada", () -> servico.cancelarReserva(1));
        servico.reservarSalao(2, 2, MES.atDay(5), decimal("150"));
        verificar(servico.listarReservas().size() == 2, "Data liberada sem excluir histórico");
        esperarRegra("histórico", () -> servico.removerUnidade(1));
        servico.reservarSalao(3, 3, servico.getHoje(), decimal("150"));
        esperarRegra("antes do dia", () -> servico.cancelarReserva(3));
        servico.gerarCobranca(1, 2, MES);
        esperarRegra("fechada", () -> servico.cancelarReserva(2));
        esperarRegra("fechada", () -> servico.reservarSalao(4, 2, MES.atDay(10), decimal("150")));
        servico.reservarSalao(4, 3, MES.atDay(10), decimal("150"));
        verificar(servico.buscarReserva(4).getUnidade().getCodigo() == 3, "Fechamento é por unidade");
        servico.reservarSalao(5, 2, MES.plusMonths(1).atDay(10), decimal("150"));
        verificar(servico.buscarReserva(5).getData().getMonthValue() == 1, "Outro mês continua aberto");
        esperarListaProtegida(() -> servico.listarReservas().clear());
        esperarRegra("não encontrada", () -> servico.buscarReserva(99));
        System.out.println("OK - reservas, datas, cancelamentos e fechamento");
    }

    private static void testarCobrancas() throws Exception {
        CondominioService servico = novoServico();
        servico.reservarSalao(1, 1, MES.atDay(5), decimal("150"));
        servico.reservarSalao(2, 1, MES.atDay(6), decimal("150"));
        servico.cancelarReserva(2);
        servico.reservarSalao(3, 2, MES.atDay(7), decimal("150"));
        servico.reservarSalao(4, 1, MES.plusMonths(1).atDay(5), decimal("200"));
        servico.gerarCobranca(3, 3, MES);
        servico.gerarCobranca(2, 2, MES);
        CobrancaMensal primeira = servico.gerarCobranca(1, 1, MES);
        valor("450.00", primeira.getTotal());
        verificar(primeira.getItens().size() == 2, "Somente reserva ativa da unidade e do mês");
        valor("600.00", servico.buscarCobranca(2).getTotal());
        valor("360.00", servico.buscarCobranca(3).getTotal());
        List<CobrancaMensal> relatorio = servico.listarCobrancas(MES);
        verificar(relatorio.get(0).getIdentificacaoUnidade().equals("AP-101"), "Ordenação: apartamento");
        verificar(relatorio.get(1).getIdentificacaoUnidade().equals("CB-201"), "Ordenação: cobertura");
        verificar(relatorio.get(2).getIdentificacaoUnidade().equals("SC-301"), "Ordenação: sala");
        esperarRegra("nesta competência", () -> servico.gerarCobranca(4, 1, MES));
        esperarRegra("código", () -> servico.gerarCobranca(1, 1, MES.plusMonths(1)));
        esperarRegra("competência", () -> servico.gerarCobranca(4, 1, null));
        verificar(servico.listarCobrancas(MES).size() == 3, "Falhas não geram cobranças parciais");
        esperarRegra("cobrança", () -> servico.removerUnidade(3));
        servico.alterarUnidade(1, "AP-999", decimal("400"), 2);
        valor("450.00", primeira.getTotal());
        verificar(primeira.getIdentificacaoUnidade().equals("AP-101"), "Identificação histórica preservada");
        verificar(primeira.getItens().get(0).getDescricao().contains("AP-101"), "Descrição histórica preservada");
        valor("600.00", servico.gerarCobranca(4, 1, MES.plusMonths(1)).getTotal());
        verificar(servico.listarCobrancas(MES.minusMonths(1)).isEmpty(), "Relatório de mês vazio");
        esperarRegra("obrigatória", () -> servico.listarCobrancas(null));
        esperarRegra("não encontrada", () -> servico.buscarCobranca(99));
        esperarListaProtegida(() -> primeira.getItens().clear());
        esperarListaProtegida(() -> relatorio.clear());
        System.out.println("OK - cobrança polimórfica, filtros, histórico e relatório");
    }

    private static void testarComposicao() throws Exception {
        Unidade unidade = novoServico().buscarUnidade(1);
        List<ItemCobranca> origem = new ArrayList<>();
        origem.add(new ItemCobranca("Taxa", decimal("300")));
        CobrancaMensal cobranca = new CobrancaMensal(1, MES, unidade, origem);
        verificar(cobranca.getItens().get(0) != origem.get(0), "Cobrança cria seus próprios itens");
        origem.clear();
        valor("300.00", cobranca.getTotal());
        esperarRegra("pelo menos", () -> new CobrancaMensal(2, MES, unidade, List.of()));
        esperarRegra("obrigatória", () -> new CobrancaMensal(2, null, unidade, cobranca.getItens()));
        esperarRegra("unidade", () -> new CobrancaMensal(2, MES, null, cobranca.getItens()));
        esperarRegra("em branco", () -> new ItemCobranca("", decimal("100")));
        System.out.println("OK - composição e proteção dos itens");
    }

    private static void testarNovoSubtipo() throws Exception {
        CondominioService servico = novoServico();
        Unidade especial = new Unidade(4, "ES-401", decimal("300"), servico.buscarResponsavel(1)) {
            @Override
            public BigDecimal calcularTaxa() {
                return decimal("725.00");
            }

            @Override
            public String getTipo() {
                return "Unidade de teste";
            }
        };
        servico.cadastrarUnidade(especial);
        servico.reservarSalao(1, 4, MES.atDay(15), decimal("150"));
        valor("875.00", servico.gerarCobranca(1, 4, MES).getTotal());
        System.out.println("OK - novo subtipo funciona sem alterar os serviços");
    }

    private static CondominioService novoServico() throws RegraNegocioException {
        CondominioService servico = new CondominioService(RELOGIO);
        Responsavel ana = servico.cadastrarResponsavel(1, "Ana de Teste");
        Responsavel bruno = servico.cadastrarResponsavel(2, "Cadastro B", "");
        Responsavel carla = servico.cadastrarResponsavel(3, "Cadastro C");
        servico.cadastrarUnidade(new SalaComercial(3, "SC-301", decimal("300"), carla));
        servico.cadastrarUnidade(new Cobertura(2, "CB-201", decimal("300"), bruno));
        servico.cadastrarUnidade(new Apartamento(1, "AP-101", decimal("300"), ana));
        return servico;
    }

    private static BigDecimal decimal(String valor) {
        return new BigDecimal(valor);
    }

    private static void valor(String esperado, BigDecimal obtido) {
        verificar(decimal(esperado).compareTo(obtido) == 0,
                "Esperado " + esperado + ", obtido " + obtido);
    }

    private static void verificar(boolean condicao, String descricao) {
        if (!condicao) {
            throw new AssertionError(descricao);
        }
        verificacoes++;
    }

    private static void esperarRegra(String trecho, Acao acao) throws Exception {
        try {
            acao.executar();
        } catch (RegraNegocioException erro) {
            verificar(erro.getMessage().contains(trecho), "Mensagem inesperada: " + erro.getMessage());
            return;
        }
        throw new AssertionError("Era esperada uma regra contendo: " + trecho);
    }

    private static void esperarListaProtegida(Acao acao) throws Exception {
        try {
            acao.executar();
        } catch (UnsupportedOperationException erro) {
            verificacoes++;
            return;
        }
        throw new AssertionError("A lista deveria ser protegida contra alteração externa.");
    }

    @FunctionalInterface
    private interface Acao {
        void executar() throws Exception;
    }
}
