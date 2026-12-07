package modelo;

import excecao.RegraNegocioException;
import java.math.BigDecimal;
import java.math.RoundingMode;

public final class Validacao {
    private Validacao() {
    }

    public static int codigo(int codigo) throws RegraNegocioException {
        if (codigo <= 0) {
            throw new RegraNegocioException("O código deve ser positivo.");
        }
        return codigo;
    }

    public static String texto(String texto, String campo) throws RegraNegocioException {
        if (texto == null || texto.strip().isEmpty()) {
            throw new RegraNegocioException(campo + " não pode ficar em branco.");
        }
        return texto.strip();
    }

    public static BigDecimal dinheiro(BigDecimal valor) throws RegraNegocioException {
        if (valor == null) {
            throw new RegraNegocioException("O valor é obrigatório.");
        }
        BigDecimal ajustado = valor.setScale(2, RoundingMode.HALF_UP);
        if (ajustado.signum() <= 0) {
            throw new RegraNegocioException("O valor deve ser positivo, com pelo menos R$ 0,01.");
        }
        return ajustado;
    }
}
