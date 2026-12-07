package app;

import excecao.RegraNegocioException;
import java.math.BigDecimal;
import java.time.YearMonth;
import modelo.CobrancaMensal;
import modelo.ItemCobranca;
import modelo.ReservaSalao;
import modelo.Responsavel;
import modelo.Unidade;
import servico.CondominioService;

public final class Demonstracao {
    private Demonstracao() {
    }

    public static void executar(CondominioService servico) throws RegraNegocioException {
        YearMonth competencia = DadosExemplo.carregar(servico);
        System.out.println("CONDOMÍNIO VIVER BEM - DEMONSTRAÇÃO DO DOMÍNIO");
        System.out.println("Dados fictícios. Competência: " + competencia);
        System.out.println("\n1. HERANÇA E CÁLCULOS");
        for (Unidade unidade : servico.listarUnidades()) {
            System.out.println(unidade + " | Taxa: R$ " + unidade.calcularTaxa());
        }

        System.out.println("\n2. SOBRECARGA E BUSCA SEM DIFERENCIAR MAIÚSCULAS");
        System.out.println("Busca pelo código 1: " + servico.buscarResponsavel(1));
        for (Responsavel responsavel : servico.buscarResponsavel("aNA")) {
            System.out.println("Busca pelo nome aNA: " + responsavel);
        }

        System.out.println("\n3. RESERVAS E CANCELAMENTO");
        for (ReservaSalao reserva : servico.listarReservas()) {
            System.out.println(reserva);
        }
        try {
            servico.reservarSalao(4, 3, competencia.atDay(5), new BigDecimal("150.00"));
        } catch (RegraNegocioException erro) {
            System.out.println("Conflito tratado: " + erro.getMessage());
        }

        System.out.println("\n4. COBRANÇAS ORDENADAS PELA IDENTIFICAÇÃO");
        servico.gerarCobranca(3, 3, competencia);
        servico.gerarCobranca(2, 2, competencia);
        servico.gerarCobranca(1, 1, competencia);
        BigDecimal total = new BigDecimal("0.00");
        for (CobrancaMensal cobranca : servico.listarCobrancas(competencia)) {
            System.out.println(cobranca);
            for (ItemCobranca item : cobranca.getItens()) {
                System.out.println("  " + item);
            }
            total = total.add(cobranca.getTotal());
        }
        System.out.println("Total do mês: R$ " + total.toPlainString().replace('.', ','));

        System.out.println("\n5. REGRAS TRATADAS COM A EXCEÇÃO PERSONALIZADA");
        try {
            servico.gerarCobranca(4, 1, competencia);
        } catch (RegraNegocioException erro) {
            System.out.println("Duplicidade tratada: " + erro.getMessage());
        }
        try {
            servico.cancelarReserva(1);
        } catch (RegraNegocioException erro) {
            System.out.println("Cancelamento bloqueado: " + erro.getMessage());
        }
        try {
            servico.removerResponsavel(1);
        } catch (RegraNegocioException erro) {
            System.out.println("Remoção bloqueada: " + erro.getMessage());
        }

        System.out.println("\n6. VALORES HISTÓRICOS PRESERVADOS");
        servico.alterarUnidade(1, "AP-101", new BigDecimal("400.00"), 1);
        System.out.println("Nova taxa-base: R$ " + servico.buscarUnidade(1).getTaxaBase());
        System.out.println("Cobrança já gerada: " + servico.buscarCobranca(1));
        System.out.println("\nDemonstração concluída. Os dados deste exemplo de console são temporários.");
    }
}
