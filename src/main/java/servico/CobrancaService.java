package servico;

import excecao.RegraNegocioException;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import modelo.CobrancaMensal;
import modelo.ItemCobranca;
import modelo.ReservaSalao;
import modelo.Unidade;
import modelo.Validacao;

public class CobrancaService {
    private final List<CobrancaMensal> cobrancas = new ArrayList<>();
    private final CalculadoraItensCobranca calculadora = new CalculadoraItensCobranca();

    public CobrancaMensal gerar(int codigo, Unidade unidade, YearMonth competencia,
            List<ReservaSalao> reservas) throws RegraNegocioException {
        Validacao.codigo(codigo);
        if (unidade == null || competencia == null || reservas == null) {
            throw new RegraNegocioException("Informe unidade, competência e lista de reservas.");
        }
        verificarDisponibilidade(codigo, unidade, competencia);
        List<ItemCobranca> itens = calculadora.calcular(unidade, competencia, reservas);
        CobrancaMensal cobranca = new CobrancaMensal(codigo, competencia, unidade, itens);
        cobrancas.add(cobranca);
        return cobranca;
    }

    void restaurar(CobrancaMensal cobranca) throws RegraNegocioException {
        verificarDisponibilidade(cobranca.getCodigo(), cobranca.getUnidade(), cobranca.getCompetencia());
        cobrancas.add(cobranca);
    }

    public List<CobrancaMensal> listarTodas() {
        return List.copyOf(cobrancas);
    }

    private void verificarDisponibilidade(int codigo, Unidade unidade, YearMonth competencia)
            throws RegraNegocioException {
        for (CobrancaMensal cobranca : cobrancas) {
            if (cobranca.getCodigo() == codigo) {
                throw new RegraNegocioException("Já existe uma cobrança com esse código.");
            }
        }
        if (possuiCobranca(unidade.getCodigo(), competencia)) {
            throw new RegraNegocioException("Esta unidade já possui cobrança nesta competência.");
        }
    }

    public boolean possuiCobranca(int codigoUnidade, YearMonth competencia) {
        for (CobrancaMensal cobranca : cobrancas) {
            if (cobranca.getUnidade().getCodigo() == codigoUnidade
                    && cobranca.getCompetencia().equals(competencia)) {
                return true;
            }
        }
        return false;
    }

    public boolean possuiCobranca(int codigoUnidade) {
        for (CobrancaMensal cobranca : cobrancas) {
            if (cobranca.getUnidade().getCodigo() == codigoUnidade) {
                return true;
            }
        }
        return false;
    }

    public CobrancaMensal buscar(int codigo) throws RegraNegocioException {
        for (CobrancaMensal cobranca : cobrancas) {
            if (cobranca.getCodigo() == codigo) {
                return cobranca;
            }
        }
        throw new RegraNegocioException("Cobrança não encontrada.");
    }

    public List<CobrancaMensal> listar(YearMonth competencia) throws RegraNegocioException {
        if (competencia == null) {
            throw new RegraNegocioException("A competência é obrigatória.");
        }
        List<CobrancaMensal> resultado = new ArrayList<>();
        for (CobrancaMensal cobranca : cobrancas) {
            if (cobranca.getCompetencia().equals(competencia)) {
                resultado.add(cobranca);
            }
        }
        resultado.sort(Comparator.comparing(CobrancaMensal::getIdentificacaoUnidade,
                String.CASE_INSENSITIVE_ORDER));
        return List.copyOf(resultado);
    }
}
