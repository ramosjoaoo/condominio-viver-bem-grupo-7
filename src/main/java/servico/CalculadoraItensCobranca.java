package servico;

import excecao.RegraNegocioException;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import modelo.ItemCobranca;
import modelo.ReservaSalao;
import modelo.Taxavel;
import modelo.Unidade;

public final class CalculadoraItensCobranca {
    public List<ItemCobranca> calcular(Unidade unidade, YearMonth competencia,
            List<ReservaSalao> reservas) throws RegraNegocioException {
        List<Taxavel> lancamentos = new ArrayList<>();
        lancamentos.add(unidade);
        for (ReservaSalao reserva : reservas) {
            if (reserva == null) {
                throw new RegraNegocioException("A lista contém uma reserva inválida.");
            }
            if (reserva.getUnidade().getCodigo() == unidade.getCodigo()
                    && YearMonth.from(reserva.getData()).equals(competencia)
                    && !reserva.isCancelada()) {
                lancamentos.add(reserva);
            }
        }

        List<ItemCobranca> itens = new ArrayList<>();
        for (Taxavel lancamento : lancamentos) {
            itens.add(new ItemCobranca(lancamento.toString(), lancamento.calcularTaxa()));
        }
        return itens;
    }
}
