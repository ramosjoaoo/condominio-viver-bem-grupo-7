package gui;

import excecao.RegraNegocioException;
import java.io.IOException;
import java.util.List;
import javax.swing.JTextField;
import modelo.Responsavel;

final class PainelResponsaveis extends PainelLista {
    private final JTextField nomeBusca;

    PainelResponsaveis(JanelaPrincipal janela) {
        super(janela, "Código", "Nome", "Telefone");
        botao("Novo responsável", () -> editar(null));
        botao("Editar", () -> editar(servico().buscarResponsavel(codigoSelecionado())));
        botao("Remover", this::remover);
        nomeBusca = busca("Nome");
    }

    @Override
    void atualizar() throws RegraNegocioException {
        String termo = nomeBusca.getText().strip();
        List<Responsavel> pessoas = termo.isEmpty() ? servico().listarResponsaveis()
                : servico().buscarResponsavel(termo);
        linhas.setRowCount(0);
        for (Responsavel pessoa : pessoas) {
            linhas.addRow(new Object[]{pessoa.getCodigo(), pessoa.getNome(), pessoa.getTelefone()});
        }
    }

    private void editar(Responsavel pessoa) {
        boolean novo = pessoa == null;
        Formulario f = new Formulario();
        int sugestao = novo ? proximo(servico().listarResponsaveis(), Responsavel::getCodigo) : pessoa.getCodigo();
        JTextField codigo = f.texto("Código", sugestao);
        codigo.setEditable(novo);
        JTextField nome = f.texto("Nome", novo ? "" : pessoa.getNome());
        JTextField telefone = f.texto("Telefone (opcional)", novo ? "" : pessoa.getTelefone());
        f.apresentar(janela, novo ? "Novo responsável" : "Editar responsável", "Salvar", () -> {
            int id = Formulario.codigo(codigo);
            salvar(s -> {
                if (novo) {
                    s.cadastrarResponsavel(id, nome.getText(), telefone.getText());
                } else {
                    s.alterarResponsavel(id, nome.getText(), telefone.getText());
                }
            }, "Responsável salvo.");
            nomeBusca.setText("");
            atualizar();
            selecionar(id);
        });
    }

    private void remover() throws RegraNegocioException, IOException {
        int codigo = codigoSelecionado();
        if (confirmar("Remover " + servico().buscarResponsavel(codigo).getNome() + "?")) {
            salvar(s -> s.removerResponsavel(codigo), "Responsável removido.");
        }
    }
}
