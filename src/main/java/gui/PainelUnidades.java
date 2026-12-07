package gui;

import excecao.RegraNegocioException;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import modelo.Responsavel;
import modelo.TipoUnidade;
import modelo.Unidade;

final class PainelUnidades extends PainelLista {
    private final JTextField identificacaoBusca;

    PainelUnidades(JanelaPrincipal janela) {
        super(janela, "Código", "Unidade", "Tipo", "Responsável", "Taxa-base", "Taxa mensal");
        botao("Nova unidade", () -> editar(null));
        botao("Editar", () -> editar(servico().buscarUnidade(codigoSelecionado())));
        botao("Remover", this::remover);
        identificacaoBusca = busca("Identificação");
    }

    @Override
    void atualizar() throws RegraNegocioException {
        String termo = identificacaoBusca.getText().strip();
        List<Unidade> unidades = termo.isEmpty() ? unidadesPorNome() : servico().buscarUnidade(termo);
        linhas.setRowCount(0);
        for (Unidade u : unidades) {
            linhas.addRow(new Object[]{u.getCodigo(), u.getIdentificacao(), u.getTipo(),
                    u.getResponsavel().getNome(), dinheiro(u.getTaxaBase()), dinheiro(u.calcularTaxa())});
        }
    }

    private void editar(Unidade unidade) throws RegraNegocioException {
        List<Responsavel> pessoas = servico().listarResponsaveis();
        if (pessoas.isEmpty()) {
            throw new RegraNegocioException("Cadastre um responsável antes de criar a unidade.");
        }
        boolean nova = unidade == null;
        Formulario f = new Formulario();
        int sugestao = nova ? proximo(servico().listarUnidades(), Unidade::getCodigo) : unidade.getCodigo();
        JTextField codigo = f.texto("Código", sugestao);
        codigo.setEditable(nova);
        JComboBox<TipoUnidade> tipo = f.escolha("Tipo", List.of(TipoUnidade.values()));
        JTextField identificacao = f.texto("Identificação", nova ? "" : unidade.getIdentificacao());
        JTextField taxa = f.texto("Taxa-base (R$)", nova ? "300,00" : unidade.getTaxaBase().toPlainString());
        JComboBox<Responsavel> responsavel = f.escolha("Responsável", pessoas);
        if (!nova) {
            tipo.setSelectedItem(TipoUnidade.deNome(unidade.getTipo()));
            tipo.setEnabled(false);
            responsavel.setSelectedItem(unidade.getResponsavel());
        }
        f.apresentar(janela, nova ? "Nova unidade" : "Editar unidade", "Salvar", () -> {
            int id = Formulario.codigo(codigo);
            int idPessoa = responsavel.getItemAt(responsavel.getSelectedIndex()).getCodigo();
            BigDecimal base = Formulario.dinheiro(taxa);
            String nome = identificacao.getText();
            TipoUnidade categoria = tipo.getItemAt(tipo.getSelectedIndex());
            salvar(s -> {
                if (nova) {
                    s.cadastrarUnidade(categoria.criar(id, nome, base, s.buscarResponsavel(idPessoa)));
                } else {
                    s.alterarUnidade(id, nome, base, idPessoa);
                }
            }, "Unidade salva.");
            identificacaoBusca.setText("");
            atualizar();
            selecionar(id);
        });
    }

    private void remover() throws RegraNegocioException, IOException {
        int codigo = codigoSelecionado();
        if (confirmar("Remover a unidade " + servico().buscarUnidade(codigo).getIdentificacao() + "?")) {
            salvar(s -> s.removerUnidade(codigo), "Unidade removida.");
        }
    }
}
