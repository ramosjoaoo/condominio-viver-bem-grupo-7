package modelo;

import excecao.RegraNegocioException;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class SalaComercial extends Unidade {
    public SalaComercial(int codigo, String identificacao, BigDecimal taxaBase,
            Responsavel responsavel) throws RegraNegocioException {
        super(codigo, identificacao, taxaBase, responsavel);
    }

    @Override
    public BigDecimal calcularTaxa() {
        return getTaxaBase().multiply(new BigDecimal("1.20"))
                .setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getTipo() {
        return "Sala comercial";
    }
}
