package modelo;

import excecao.RegraNegocioException;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public final class CobrancaMensal {
    private final int codigo;
    private final YearMonth competencia;
    private final Unidade unidade;
    private final String identificacaoUnidade;
    private final List<ItemCobranca> itens;

    public CobrancaMensal(int codigo, YearMonth competencia, Unidade unidade,
            List<ItemCobranca> itens) throws RegraNegocioException {
        this(codigo, competencia, unidade, unidade == null ? null : unidade.getIdentificacao(), itens);
    }

    public CobrancaMensal(int codigo, YearMonth competencia, Unidade unidade,
            String identificacaoHistorica, List<ItemCobranca> itens) throws RegraNegocioException {
        this.codigo = Validacao.codigo(codigo);
        if (competencia == null) {
            throw new RegraNegocioException("A competência é obrigatória.");
        }
        if (unidade == null) {
            throw new RegraNegocioException("A cobrança precisa de uma unidade.");
        }
        if (itens == null || itens.isEmpty()) {
            throw new RegraNegocioException("A cobrança precisa de pelo menos um item.");
        }
        this.competencia = competencia;
        this.unidade = unidade;
        this.identificacaoUnidade = Validacao.texto(identificacaoHistorica, "A identificação da cobrança");
        this.itens = new ArrayList<>();
        for (ItemCobranca item : itens) {
            if (item == null) {
                throw new RegraNegocioException("O item da cobrança é obrigatório.");
            }
            this.itens.add(new ItemCobranca(item.getDescricao(), item.getValor()));
        }
    }

    public int getCodigo() {
        return codigo;
    }

    public YearMonth getCompetencia() {
        return competencia;
    }

    public Unidade getUnidade() {
        return unidade;
    }

    public String getIdentificacaoUnidade() {
        return identificacaoUnidade;
    }

    public List<ItemCobranca> getItens() {
        return List.copyOf(itens);
    }

    public BigDecimal getTotal() {
        BigDecimal total = new BigDecimal("0.00");
        for (ItemCobranca item : itens) {
            total = total.add(item.getValor());
        }
        return total;
    }

    @Override
    public String toString() {
        return "Cobrança " + codigo + " | " + identificacaoUnidade + " | " + competencia
                + " | R$ " + getTotal().toPlainString().replace('.', ',');
    }
}
