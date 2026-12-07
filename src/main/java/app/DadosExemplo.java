package app;

import excecao.RegraNegocioException;
import java.math.BigDecimal;
import java.time.YearMonth;
import modelo.Apartamento;
import modelo.Cobertura;
import modelo.Responsavel;
import modelo.SalaComercial;
import servico.CondominioService;

public final class DadosExemplo {
    private DadosExemplo() {
    }

    public static YearMonth carregar(CondominioService servico) throws RegraNegocioException {
        if (!servico.listarResponsaveis().isEmpty() || !servico.listarUnidades().isEmpty()
                || !servico.listarReservas().isEmpty()) {
            throw new RegraNegocioException("Carregue o exemplo em uma sessão sem cadastros.");
        }
        YearMonth competencia = YearMonth.from(servico.getHoje()).plusMonths(1);
        Responsavel ana = servico.cadastrarResponsavel(1, "Ana de Teste", "");
        Responsavel bruno = servico.cadastrarResponsavel(2, "Cadastro B");
        Responsavel carla = servico.cadastrarResponsavel(3, "Cadastro C", "");
        BigDecimal taxaBase = new BigDecimal("300.00");

        servico.cadastrarUnidade(new SalaComercial(3, "SC-301", taxaBase, carla));
        servico.cadastrarUnidade(new Cobertura(2, "CB-201", taxaBase, bruno));
        servico.cadastrarUnidade(new Apartamento(1, "AP-101", taxaBase, ana));
        servico.reservarSalao(1, 1, competencia.atDay(5), new BigDecimal("150.00"));
        servico.reservarSalao(2, 2, competencia.atDay(6), new BigDecimal("150.00"));
        servico.reservarSalao(3, 1, competencia.atDay(7), new BigDecimal("150.00"));
        servico.cancelarReserva(3);
        return competencia;
    }
}
