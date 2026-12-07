package modelo;

import excecao.RegraNegocioException;
import java.math.BigDecimal;

public class Apartamento extends Unidade {
    public Apartamento(int codigo, String identificacao, BigDecimal taxaBase,
            Responsavel responsavel) throws RegraNegocioException {
        super(codigo, identificacao, taxaBase, responsavel);
    }

    @Override
    public BigDecimal calcularTaxa() {
        return getTaxaBase();
    }

    @Override
    public String getTipo() {
        return "Apartamento";
    }
}
