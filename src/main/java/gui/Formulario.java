package gui;

import excecao.RegraNegocioException;
import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import javax.swing.*;

final class Formulario extends JPanel {
    static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);
    static final DateTimeFormatter MES = DateTimeFormatter.ofPattern("MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    @FunctionalInterface
    interface Acao {
        void executar() throws RegraNegocioException, IOException;
    }

    private int linha;

    Formulario() {
        super(new GridBagLayout());
    }

    JTextField texto(String rotulo, Object valor) {
        JTextField campo = new JTextField(valor.toString(), 24);
        adicionar(rotulo, campo);
        return campo;
    }

    <T> JComboBox<T> escolha(String rotulo, List<T> opcoes) {
        JComboBox<T> campo = new JComboBox<>();
        opcoes.forEach(campo::addItem);
        adicionar(rotulo, campo);
        return campo;
    }

    private void adicionar(String texto, JComponent campo) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = linha++;
        g.anchor = GridBagConstraints.LINE_START;
        g.insets = new Insets(6, 4, 6, 12);
        JLabel rotulo = new JLabel(texto);
        rotulo.setLabelFor(campo);
        campo.getAccessibleContext().setAccessibleName(texto);
        add(rotulo, g);
        g.gridx = 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        add(campo, g);
    }

    boolean apresentar(Component dono, String titulo, String botao, Acao acao) {
        Object[] opcoes = {botao, "Voltar"};
        while (JOptionPane.showOptionDialog(dono, this, titulo, JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE, null, opcoes, opcoes[0]) == 0) {
            try {
                acao.executar();
                return true;
            } catch (RegraNegocioException | IOException erro) {
                JanelaPrincipal.mostrarErro(dono, erro);
            }
        }
        return false;
    }

    static int codigo(JTextField campo) throws RegraNegocioException {
        try {
            return Integer.parseInt(campo.getText().strip());
        } catch (NumberFormatException erro) {
            throw new RegraNegocioException("Informe um número inteiro no código.");
        }
    }

    static BigDecimal dinheiro(JTextField campo) throws RegraNegocioException {
        String valor = campo.getText().strip();
        if (!valor.matches("[+-]?[0-9]+([.,][0-9]{1,2})?")) {
            throw new RegraNegocioException("Informe o valor em reais, por exemplo 300,00.");
        }
        return new BigDecimal(valor.replace(',', '.'));
    }

    static LocalDate data(JTextField campo) throws RegraNegocioException {
        try {
            return LocalDate.parse(campo.getText().strip(), DATA);
        } catch (DateTimeParseException erro) {
            throw new RegraNegocioException("Informe uma data válida no formato dd/mm/aaaa.");
        }
    }

    static YearMonth mes(JTextField campo) throws RegraNegocioException {
        try {
            return YearMonth.parse(campo.getText().strip(), MES);
        } catch (DateTimeParseException erro) {
            throw new RegraNegocioException("Informe o mês e o ano no formato mm/aaaa.");
        }
    }
}
