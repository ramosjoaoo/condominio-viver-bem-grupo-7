package app;

import excecao.RegraNegocioException;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.OverlappingFileLockException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Clock;
import persistencia.ArquivoCondominio;
import servico.CondominioService;

public final class SessaoCondominio implements AutoCloseable {
    @FunctionalInterface
    public interface Alteracao {
        void aplicar(CondominioService servico) throws RegraNegocioException;
    }

    private final FileChannel trava;
    private final ArquivoCondominio arquivo;
    private CondominioService servico;

    public SessaoCondominio(Path caminho, Clock relogio) throws IOException {
        Path destino = caminho.toAbsolutePath();
        Files.createDirectories(destino.getParent());
        arquivo = new ArquivoCondominio(destino, relogio);
        Path caminhoTrava = destino.resolveSibling(destino.getFileName() + ".lock");
        trava = FileChannel.open(caminhoTrava, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
        try {
            try {
                if (trava.tryLock() == null) {
                    throw new IOException("O condomínio já está aberto em outra janela.");
                }
            } catch (OverlappingFileLockException erro) {
                throw new IOException("O condomínio já está aberto em outra janela.", erro);
            }
            try {
                servico = arquivo.ler();
            } catch (NoSuchFileException erro) {
                servico = new CondominioService(relogio);
                arquivo.salvar(servico);
            }
        } catch (IOException | RuntimeException erro) {
            trava.close();
            throw erro;
        }
    }

    public CondominioService consulta() {
        return servico;
    }

    public void alterar(Alteracao operacao) throws IOException, RegraNegocioException {
        CondominioService candidato = arquivo.ler();
        operacao.aplicar(candidato);
        arquivo.salvar(candidato);
        servico = candidato;
    }

    @Override
    public void close() throws IOException {
        trava.close();
    }
}
