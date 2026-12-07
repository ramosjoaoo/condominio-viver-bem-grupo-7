package modelo;

import excecao.RegraNegocioException;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class Cobertura extends Unidade {
    public Cobertura(int codigo, String identificacao, BigDecimal taxaBase,
            Responsavel responsavel) throws RegraNegocioException {
        super(codigo, identificacao, taxaBase, responsavel);
    }

    @Override
    public BigDecimal calcularTaxa() {
        return getTaxaBase().multiply(new BigDecimal("1.50"))
                .setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getTipo() {
        return "Cobertura";
    }
}
