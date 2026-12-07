package gui;

import app.DadosExemplo;
import app.SessaoCondominio;
import excecao.RegraNegocioException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.time.YearMonth;
import java.util.List;
import javax.swing.*;

public final class JanelaPrincipal extends JFrame {
    final SessaoCondominio sessao;
    private final JTabbedPane abas = new JTabbedPane();
    private final JButton exemplo = new JButton("Carregar exemplo");
    private final JLabel situacao = new JLabel(" ");
    private final PainelCobrancas cobrancas;
    private final List<PainelLista> paineis;

    public JanelaPrincipal(SessaoCondominio sessao) throws RegraNegocioException {
        super("Condomínio Viver Bem");
        this.sessao = sessao;
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        Color verde = new Color(25, 65, 62);
        JPanel topo = new JPanel(new BorderLayout(12, 0));
        topo.setBorder(BorderFactory.createEmptyBorder(17, 20, 17, 20));
        topo.setBackground(verde);
        JLabel nome = new JLabel("Condomínio Viver Bem");
        nome.setFont(nome.getFont().deriveFont(Font.BOLD, 23f));
        nome.setForeground(Color.WHITE);
        topo.add(nome, BorderLayout.WEST);
        exemplo.addActionListener(e -> executar(this::carregarExemplo));
        topo.add(exemplo, BorderLayout.EAST);
        add(topo, BorderLayout.NORTH);

        PainelResponsaveis responsaveis = new PainelResponsaveis(this);
        PainelUnidades unidades = new PainelUnidades(this);
        PainelReservas reservas = new PainelReservas(this);
        cobrancas = new PainelCobrancas(this);
        paineis = List.of(responsaveis, unidades, reservas, cobrancas);
        abas.addTab("Responsáveis", responsaveis);
        abas.addTab("Unidades", unidades);
        abas.addTab("Reservas do salão", reservas);
        abas.addTab("Cobranças", cobrancas);
        abas.setBorder(BorderFactory.createEmptyBorder(8, 9, 0, 9));
        add(abas, BorderLayout.CENTER);
        situacao.setBorder(BorderFactory.createEmptyBorder(8, 20, 9, 20));
        add(situacao, BorderLayout.SOUTH);
        atualizar(sessao.consulta().listarResponsaveis().isEmpty()
                ? "Cadastre o primeiro responsável ou carregue o exemplo."
                : "Dados carregados do arquivo.");
        setMinimumSize(new Dimension(760, 495));
        setSize(960, 610);
        setLocationRelativeTo(null);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent evento) {
                try {
                    sessao.close();
                } catch (IOException erro) {
                    mostrarErro(null, erro);
                }
            }
        });
    }

    private void carregarExemplo() throws IOException, RegraNegocioException {
        sessao.alterar(DadosExemplo::carregar);
        YearMonth mes = YearMonth.from(sessao.consulta().listarReservas().get(0).getData());
        cobrancas.mostrarMes(mes);
        atualizar("Exemplo carregado. Reservas em " + mes.format(Formulario.MES) + ".");
    }

    void atualizar(String mensagem) throws RegraNegocioException {
        for (PainelLista painel : paineis) {
            painel.atualizar();
        }
        exemplo.setEnabled(sessao.consulta().listarResponsaveis().isEmpty());
        situacao.setText(mensagem);
    }

    void executar(Formulario.Acao acao) {
        try {
            acao.executar();
        } catch (IOException | RegraNegocioException erro) {
            mostrarErro(this, erro);
        }
    }

    static void mostrarErro(java.awt.Component dono, Exception erro) {
        String mensagem = erro instanceof IOException
                ? "Não foi possível acessar o arquivo de dados.\n" + erro.getMessage()
                : erro.getMessage();
        JOptionPane.showMessageDialog(dono, mensagem, "Operação não concluída", JOptionPane.WARNING_MESSAGE);
    }
}
