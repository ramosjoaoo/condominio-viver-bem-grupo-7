package modelo;

import excecao.RegraNegocioException;
import java.math.BigDecimal;
import java.time.LocalDate;

public class ReservaSalao implements Taxavel {
    private final int codigo;
    private final LocalDate data;
    private final BigDecimal valor;
    private final Unidade unidade;
    private boolean cancelada;

    public ReservaSalao(int codigo, LocalDate data, BigDecimal valor, Unidade unidade)
            throws RegraNegocioException {
        this.codigo = Validacao.codigo(codigo);
        if (data == null) {
            throw new RegraNegocioException("A data da reserva é obrigatória.");
        }
        if (unidade == null) {
            throw new RegraNegocioException("A reserva precisa de uma unidade.");
        }
        this.data = data;
        this.valor = Validacao.dinheiro(valor);
        this.unidade = unidade;
        this.cancelada = false;
    }

    public int getCodigo() {
        return codigo;
    }

    public LocalDate getData() {
        return data;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public Unidade getUnidade() {
        return unidade;
    }

    public boolean isCancelada() {
        return cancelada;
    }

    public void cancelar() throws RegraNegocioException {
        if (cancelada) {
            throw new RegraNegocioException("Esta reserva já está cancelada.");
        }
        cancelada = true;
    }

    @Override
    public BigDecimal calcularTaxa() {
        return cancelada ? new BigDecimal("0.00") : valor;
    }

    @Override
    public String toString() {
        return "Reserva " + codigo + " do salão em " + data + " - "
                + unidade.getIdentificacao() + (cancelada ? " (cancelada)" : " (ativa)");
    }
}
