package gui;

import excecao.RegraNegocioException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import modelo.CobrancaMensal;
import modelo.ItemCobranca;
import modelo.Unidade;

final class PainelCobrancas extends PainelLista {
    private final JTextField mesBusca = new JTextField(8);
    private final JLabel totalMes = new JLabel();
    private final JLabel tituloItens = new JLabel("Itens da cobrança");
    private final DefaultTableModel itens = new DefaultTableModel(new String[]{"Descrição", "Valor"}, 0) {
        @Override
        public boolean isCellEditable(int linha, int coluna) {
            return false;
        }
    };
    private YearMonth competencia;
    private List<CobrancaMensal> visiveis = List.of();

    PainelCobrancas(JanelaPrincipal janela) {
        super(janela, "Código", "Unidade", "Competência", "Total da cobrança");
        competencia = servico().listarTodasCobrancas().stream().map(CobrancaMensal::getCompetencia)
                .max(YearMonth::compareTo).orElse(YearMonth.from(servico().getHoje()).plusMonths(1));
        mostrarMes(competencia);
        botao("Gerar cobrança", this::gerar);
        JLabel rotulo = new JLabel("Competência (mm/aaaa)");
        rotulo.setLabelFor(mesBusca);
        acoes.add(rotulo);
        acoes.add(mesBusca);
        botao("Ver mês", this::filtrar);
        mesBusca.addActionListener(e -> janela.executar(this::filtrar));

        JTable detalhe = new JTable(itens);
        detalhe.setRowHeight(27);
        detalhe.setFillsViewportHeight(true);
        detalhe.getColumnModel().getColumn(1).setMaxWidth(150);
        JPanel rodape = new JPanel(new BorderLayout(0, 6));
        tituloItens.setFont(tituloItens.getFont().deriveFont(Font.BOLD));
        JPanel faixa = new JPanel(new BorderLayout());
        faixa.add(tituloItens, BorderLayout.WEST);
        faixa.add(totalMes, BorderLayout.EAST);
        totalMes.setForeground(new Color(24, 95, 76));
        rodape.add(faixa, BorderLayout.NORTH);
        JScrollPane rolagem = new JScrollPane(detalhe);
        rolagem.setPreferredSize(new Dimension(300, 132));
        rodape.add(rolagem, BorderLayout.CENTER);
        add(rodape, BorderLayout.SOUTH);
        tabela.getSelectionModel().addListSelectionListener(e -> atualizarItens());
    }

    void mostrarMes(YearMonth mes) {
        competencia = mes;
        mesBusca.setText(mes.format(Formulario.MES));
    }

    private void filtrar() throws RegraNegocioException {
        mostrarMes(Formulario.mes(mesBusca));
        atualizar();
    }

    @Override
    void atualizar() throws RegraNegocioException {
        visiveis = servico().listarCobrancas(competencia);
        linhas.setRowCount(0);
        BigDecimal total = BigDecimal.ZERO;
        for (CobrancaMensal c : visiveis) {
            linhas.addRow(new Object[]{c.getCodigo(), c.getIdentificacaoUnidade(),
                    competencia.format(Formulario.MES), dinheiro(c.getTotal())});
            total = total.add(c.getTotal());
        }
        totalMes.setText("Total do mês   " + dinheiro(total));
        if (!visiveis.isEmpty()) {
            tabela.setRowSelectionInterval(0, 0);
        }
        atualizarItens();
    }

    private void atualizarItens() {
        itens.setRowCount(0);
        int linha = tabela.getSelectedRow();
        if (linha < 0 || linha >= visiveis.size()) {
            tituloItens.setText("Itens da cobrança");
            return;
        }
        CobrancaMensal cobranca = visiveis.get(linha);
        tituloItens.setText("Itens da cobrança " + cobranca.getCodigo() + "   ·   " + cobranca.getIdentificacaoUnidade());
        for (ItemCobranca item : cobranca.getItens()) {
            itens.addRow(new Object[]{item.getDescricao(), dinheiro(item.getValor())});
        }
    }

    private void gerar() throws RegraNegocioException {
        List<Unidade> unidades = unidadesPorNome();
        if (unidades.isEmpty()) {
            throw new RegraNegocioException("Cadastre uma unidade antes de gerar a cobrança.");
        }
        Formulario f = new Formulario();
        JTextField codigo = f.texto("Código", proximo(servico().listarTodasCobrancas(), CobrancaMensal::getCodigo));
        JComboBox<Unidade> unidade = f.escolha("Unidade", unidades);
        JTextField mes = f.texto("Competência (mm/aaaa)", competencia.format(Formulario.MES));
        f.apresentar(janela, "Gerar cobrança mensal", "Gerar", () -> {
            int id = Formulario.codigo(codigo);
            int idUnidade = unidade.getItemAt(unidade.getSelectedIndex()).getCodigo();
            YearMonth selecionado = Formulario.mes(mes);
            salvar(s -> s.gerarCobranca(id, idUnidade, selecionado), "Cobrança gerada.");
            mostrarMes(selecionado);
            atualizar();
            selecionar(id);
        });
    }
}
