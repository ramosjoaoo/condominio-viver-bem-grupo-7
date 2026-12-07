package gui;

import app.SessaoCondominio;
import excecao.RegraNegocioException;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.ToIntFunction;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import modelo.Unidade;
import servico.CondominioService;

abstract class PainelLista extends JPanel {
    final JanelaPrincipal janela;
    final JPanel acoes = new JPanel(new FlowLayout(FlowLayout.LEADING, 6, 2));
    final DefaultTableModel linhas;
    final JTable tabela;
    private final NumberFormat moeda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));

    PainelLista(JanelaPrincipal janela, String... colunas) {
        super(new BorderLayout(0, 10));
        this.janela = janela;
        setBorder(BorderFactory.createEmptyBorder(14, 12, 12, 12));
        linhas = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
        tabela = new JTable(linhas);
        tabela.setFillsViewportHeight(true);
        tabela.setRowHeight(30);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getTableHeader().setReorderingAllowed(false);
        tabela.getColumnModel().getColumn(0).setMaxWidth(85);
        add(acoes, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
    }

    abstract void atualizar() throws RegraNegocioException;

    CondominioService servico() {
        return janela.sessao.consulta();
    }

    void botao(String texto, Formulario.Acao acao) {
        JButton botao = new JButton(texto);
        botao.addActionListener(evento -> janela.executar(acao));
        acoes.add(botao);
    }

    JTextField busca(String rotulo) {
        JTextField campo = new JTextField(14);
        JLabel label = new JLabel(rotulo);
        label.setLabelFor(campo);
        acoes.add(label);
        acoes.add(campo);
        campo.addActionListener(evento -> janela.executar(this::atualizar));
        botao("Buscar", this::atualizar);
        return campo;
    }

    void salvar(SessaoCondominio.Alteracao alteracao, String mensagem)
            throws IOException, RegraNegocioException {
        janela.sessao.alterar(alteracao);
        janela.atualizar(mensagem);
    }

    int codigoSelecionado() throws RegraNegocioException {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            throw new RegraNegocioException("Selecione uma linha da tabela.");
        }
        return (int) tabela.getValueAt(linha, 0);
    }

    void selecionar(int codigo) {
        for (int i = 0; i < tabela.getRowCount(); i++) {
            if ((int) tabela.getValueAt(i, 0) == codigo) {
                tabela.setRowSelectionInterval(i, i);
                tabela.scrollRectToVisible(tabela.getCellRect(i, 0, true));
                return;
            }
        }
    }

    boolean confirmar(String mensagem) {
        Object[] opcoes = {"Sim", "Voltar"};
        return JOptionPane.showOptionDialog(janela, mensagem, "Confirmar", JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE, null, opcoes, opcoes[1]) == 0;
    }

    <T> int proximo(List<T> dados, ToIntFunction<T> codigo) {
        return dados.stream().mapToInt(codigo).max().orElse(0) + 1;
    }

    List<Unidade> unidadesPorNome() {
        return servico().listarUnidades().stream()
                .sorted(Comparator.comparing(Unidade::getIdentificacao, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    String dinheiro(BigDecimal valor) {
        return moeda.format(valor);
    }
}
