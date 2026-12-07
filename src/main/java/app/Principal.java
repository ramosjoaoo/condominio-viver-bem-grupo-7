package app;

import excecao.RegraNegocioException;
import gui.JanelaPrincipal;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.time.Clock;
import javax.swing.*;
import servico.CondominioService;

public final class Principal {
    private Principal() {
    }

    public static void main(String[] args) {
        if (args.length == 1 && args[0].equals("--demo")) {
            try {
                Demonstracao.executar(new CondominioService());
            } catch (RegraNegocioException erro) {
                System.err.println(erro.getMessage());
                System.exit(1);
            }
            return;
        }
        if (args.length == 1 && args[0].equals("--console")) {
            new ConsoleAplicacao(new CondominioService()).executar();
            return;
        }
        if (args.length != 0) {
            System.err.println("Execute sem argumentos para abrir as telas, ou use --demo ou --console.");
            System.exit(1);
        }
        if (GraphicsEnvironment.isHeadless()) {
            System.err.println("Abra o sistema em uma sessão gráfica do Windows ou Linux.");
            System.exit(1);
        }
        SwingUtilities.invokeLater(Principal::abrirJanela);
    }

    private static void abrirJanela() {
        SessaoCondominio sessao = null;
        try {
            for (UIManager.LookAndFeelInfo tema : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(tema.getName())) {
                    UIManager.setLookAndFeel(tema.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | UnsupportedLookAndFeelException erro) {
            System.err.println("Usando o tema padrão do Swing.");
        }
        try {
            Path origem = Path.of(Principal.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            Path pasta = origem.toString().endsWith(".jar") ? origem.getParent() : Path.of(".");
            Path arquivo = pasta.resolve("dados").resolve("condominio.properties");
            sessao = new SessaoCondominio(arquivo, Clock.systemDefaultZone());
            new JanelaPrincipal(sessao).setVisible(true);
        } catch (IOException | RegraNegocioException | URISyntaxException erro) {
            if (sessao != null) {
                try {
                    sessao.close();
                } catch (IOException fechamento) {
                    erro.addSuppressed(fechamento);
                }
            }
            JOptionPane.showMessageDialog(null, "Não foi possível abrir o condomínio.\n" + erro.getMessage(),
                    "Falha ao iniciar", JOptionPane.ERROR_MESSAGE);
        }
    }
}
