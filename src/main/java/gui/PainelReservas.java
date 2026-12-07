package gui;

import excecao.RegraNegocioException;
import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import modelo.ReservaSalao;
import modelo.Unidade;

final class PainelReservas extends PainelLista {
    PainelReservas(JanelaPrincipal janela) {
        super(janela, "Código", "Data", "Unidade", "Valor", "Situação");
        botao("Nova reserva", this::reservar);
        botao("Cancelar reserva", this::cancelar);
    }

    @Override
    void atualizar() {
        linhas.setRowCount(0);
        for (ReservaSalao r : servico().listarReservas().stream()
                .sorted(Comparator.comparing(ReservaSalao::getData)).toList()) {
            linhas.addRow(new Object[]{r.getCodigo(), r.getData().format(Formulario.DATA),
                    r.getUnidade().getIdentificacao(), dinheiro(r.getValor()),
                    r.isCancelada() ? "Cancelada" : "Ativa"});
        }
    }

    private void reservar() throws RegraNegocioException {
        List<Unidade> unidades = unidadesPorNome();
        if (unidades.isEmpty()) {
            throw new RegraNegocioException("Cadastre uma unidade antes de reservar o salão.");
        }
        Formulario f = new Formulario();
        JTextField codigo = f.texto("Código", proximo(servico().listarReservas(), ReservaSalao::getCodigo));
        JComboBox<Unidade> unidade = f.escolha("Unidade", unidades);
        JTextField data = f.texto("Data (dd/mm/aaaa)", servico().getHoje().plusDays(1).format(Formulario.DATA));
        JTextField valor = f.texto("Valor (R$)", "150,00");
        f.apresentar(janela, "Nova reserva do salão", "Reservar", () -> {
            int id = Formulario.codigo(codigo);
            int idUnidade = unidade.getItemAt(unidade.getSelectedIndex()).getCodigo();
            salvar(s -> s.reservarSalao(id, idUnidade, Formulario.data(data),
                    Formulario.dinheiro(valor)), "Reserva registrada.");
            selecionar(id);
        });
    }

    private void cancelar() throws RegraNegocioException, IOException {
        int codigo = codigoSelecionado();
        if (confirmar("Cancelar a reserva " + codigo + "?")) {
            salvar(s -> s.cancelarReserva(codigo), "Reserva cancelada.");
            selecionar(codigo);
        }
    }
}
