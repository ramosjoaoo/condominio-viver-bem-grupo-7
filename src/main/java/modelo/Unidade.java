package modelo;

import excecao.RegraNegocioException;
import java.math.BigDecimal;

public abstract class Unidade implements Taxavel {
    private final int codigo;
    private String identificacao;
    private BigDecimal taxaBase;
    private Responsavel responsavel;

    protected Unidade(int codigo, String identificacao, BigDecimal taxaBase,
            Responsavel responsavel) throws RegraNegocioException {
        this.codigo = Validacao.codigo(codigo);
        alterarDados(identificacao, taxaBase, responsavel);
    }

    public int getCodigo() {
        return codigo;
    }

    public String getIdentificacao() {
        return identificacao;
    }

    public BigDecimal getTaxaBase() {
        return taxaBase;
    }

    public Responsavel getResponsavel() {
        return responsavel;
    }

    public final void alterarDados(String identificacao, BigDecimal taxaBase,
            Responsavel responsavel) throws RegraNegocioException {
        String identificacaoValidada = Validacao.texto(identificacao, "A identificação");
        BigDecimal taxaValidada = Validacao.dinheiro(taxaBase);
        if (responsavel == null) {
            throw new RegraNegocioException("A unidade precisa de um responsável.");
        }
        this.identificacao = identificacaoValidada;
        this.taxaBase = taxaValidada;
        this.responsavel = responsavel;
    }

    public abstract String getTipo();

    @Override
    public abstract BigDecimal calcularTaxa();

    @Override
    public String toString() {
        return getTipo() + " " + identificacao + " (código " + codigo + ")";
    }
}
