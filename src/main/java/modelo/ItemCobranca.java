package modelo;

import excecao.RegraNegocioException;
import java.math.BigDecimal;

public final class ItemCobranca {
    private final String descricao;
    private final BigDecimal valor;

    public ItemCobranca(String descricao, BigDecimal valor) throws RegraNegocioException {
        this.descricao = Validacao.texto(descricao, "A descrição do item");
        this.valor = Validacao.dinheiro(valor);
    }

    public String getDescricao() {
        return descricao;
    }

    public BigDecimal getValor() {
        return valor;
    }

    @Override
    public String toString() {
        return descricao + " | R$ " + valor.toPlainString().replace('.', ',');
    }
}
