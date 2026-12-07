package modelo;

import excecao.RegraNegocioException;
import java.math.BigDecimal;

public enum TipoUnidade {
    APARTAMENTO("Apartamento"), COBERTURA("Cobertura"), SALA_COMERCIAL("Sala comercial");

    private final String nome;

    TipoUnidade(String nome) {
        this.nome = nome;
    }

    public Unidade criar(int codigo, String identificacao, BigDecimal taxa, Responsavel responsavel)
            throws RegraNegocioException {
        return switch (this) {
            case APARTAMENTO -> new Apartamento(codigo, identificacao, taxa, responsavel);
            case COBERTURA -> new Cobertura(codigo, identificacao, taxa, responsavel);
            case SALA_COMERCIAL -> new SalaComercial(codigo, identificacao, taxa, responsavel);
        };
    }

    public static TipoUnidade deNome(String nome) throws RegraNegocioException {
        for (TipoUnidade tipo : values()) {
            if (tipo.nome.equals(nome)) {
                return tipo;
            }
        }
        throw new RegraNegocioException("Tipo de unidade desconhecido: " + nome);
    }

    @Override
    public String toString() {
        return nome;
    }
}
