package persistencia;

import excecao.RegraNegocioException;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Clock;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import modelo.CobrancaMensal;
import modelo.ItemCobranca;
import modelo.ReservaSalao;
import modelo.Responsavel;
import modelo.TipoUnidade;
import modelo.Unidade;
import servico.CondominioService;

public final class ArquivoCondominio {
    private final Path caminho;
    private final Clock relogio;

    public ArquivoCondominio(Path caminho, Clock relogio) {
        this.caminho = caminho.toAbsolutePath();
        this.relogio = relogio;
    }

    public CondominioService ler() throws IOException {
        Properties dados = new Properties();
        try (Reader leitor = Files.newBufferedReader(caminho, StandardCharsets.UTF_8)) {
            dados.load(leitor);
            if (!"1".equals(dados.getProperty("formato"))) {
                throw new IOException("Formato de dados desconhecido ou arquivo incompleto.");
            }
            CondominioService servico = new CondominioService(relogio);
            for (int i = 0; i < quantidade(dados, "responsaveis"); i++) {
                String p = "responsavel." + i + ".";
                servico.cadastrarResponsavel(inteiro(dados, p + "codigo"), campo(dados, p + "nome"),
                        campo(dados, p + "telefone"));
            }
            for (int i = 0; i < quantidade(dados, "unidades"); i++) {
                String p = "unidade." + i + ".";
                TipoUnidade tipo = TipoUnidade.deNome(campo(dados, p + "tipo"));
                Responsavel pessoa = servico.buscarResponsavel(inteiro(dados, p + "responsavel"));
                servico.cadastrarUnidade(tipo.criar(inteiro(dados, p + "codigo"),
                        campo(dados, p + "identificacao"), decimal(dados, p + "base"), pessoa));
            }
            for (int i = 0; i < quantidade(dados, "reservas"); i++) {
                String p = "reserva." + i + ".";
                String situacao = campo(dados, p + "situacao");
                if (!situacao.equals("ativa") && !situacao.equals("cancelada")) {
                    throw new IOException("Situação de reserva inválida em " + p + "situacao.");
                }
                servico.restaurarReserva(inteiro(dados, p + "codigo"), inteiro(dados, p + "unidade"),
                        LocalDate.parse(campo(dados, p + "data")), decimal(dados, p + "valor"),
                        situacao.equals("cancelada"));
            }
            for (int i = 0; i < quantidade(dados, "cobrancas"); i++) {
                String p = "cobranca." + i + ".";
                List<ItemCobranca> itens = new ArrayList<>();
                for (int j = 0; j < quantidade(dados, p + "itens"); j++) {
                    String item = p + "item." + j + ".";
                    itens.add(new ItemCobranca(campo(dados, item + "descricao"),
                            decimal(dados, item + "valor")));
                }
                servico.restaurarCobranca(new CobrancaMensal(inteiro(dados, p + "codigo"),
                        YearMonth.parse(campo(dados, p + "competencia")),
                        servico.buscarUnidade(inteiro(dados, p + "unidade")),
                        campo(dados, p + "identificacao"), itens));
            }
            return servico;
        } catch (RegraNegocioException | IllegalArgumentException | DateTimeException erro) {
            throw new IOException("Dados inválidos no arquivo: " + erro.getMessage(), erro);
        }
    }

    public void salvar(CondominioService servico) throws IOException {
        Properties dados = new Properties();
        dados.setProperty("formato", "1");
        List<Responsavel> pessoas = servico.listarResponsaveis();
        gravar(dados, "responsaveis", pessoas.size());
        for (int i = 0; i < pessoas.size(); i++) {
            Responsavel pessoa = pessoas.get(i);
            String p = "responsavel." + i + ".";
            gravar(dados, p + "codigo", pessoa.getCodigo());
            gravar(dados, p + "nome", pessoa.getNome());
            gravar(dados, p + "telefone", pessoa.getTelefone());
        }
        List<Unidade> unidades = servico.listarUnidades();
        gravar(dados, "unidades", unidades.size());
        for (int i = 0; i < unidades.size(); i++) {
            Unidade unidade = unidades.get(i);
            String p = "unidade." + i + ".";
            gravar(dados, p + "codigo", unidade.getCodigo());
            gravar(dados, p + "tipo", unidade.getTipo());
            gravar(dados, p + "identificacao", unidade.getIdentificacao());
            gravar(dados, p + "base", unidade.getTaxaBase().toPlainString());
            gravar(dados, p + "responsavel", unidade.getResponsavel().getCodigo());
        }
        List<ReservaSalao> reservas = servico.listarReservas();
        gravar(dados, "reservas", reservas.size());
        for (int i = 0; i < reservas.size(); i++) {
            ReservaSalao reserva = reservas.get(i);
            String p = "reserva." + i + ".";
            gravar(dados, p + "codigo", reserva.getCodigo());
            gravar(dados, p + "data", reserva.getData());
            gravar(dados, p + "valor", reserva.getValor().toPlainString());
            gravar(dados, p + "unidade", reserva.getUnidade().getCodigo());
            gravar(dados, p + "situacao", reserva.isCancelada() ? "cancelada" : "ativa");
        }
        List<CobrancaMensal> cobrancas = servico.listarTodasCobrancas();
        gravar(dados, "cobrancas", cobrancas.size());
        for (int i = 0; i < cobrancas.size(); i++) {
            CobrancaMensal cobranca = cobrancas.get(i);
            String p = "cobranca." + i + ".";
            gravar(dados, p + "codigo", cobranca.getCodigo());
            gravar(dados, p + "competencia", cobranca.getCompetencia());
            gravar(dados, p + "unidade", cobranca.getUnidade().getCodigo());
            gravar(dados, p + "identificacao", cobranca.getIdentificacaoUnidade());
            List<ItemCobranca> itens = cobranca.getItens();
            gravar(dados, p + "itens", itens.size());
            for (int j = 0; j < itens.size(); j++) {
                ItemCobranca item = itens.get(j);
                String prefixo = p + "item." + j + ".";
                gravar(dados, prefixo + "descricao", item.getDescricao());
                gravar(dados, prefixo + "valor", item.getValor().toPlainString());
            }
        }
        Path temporario = Files.createTempFile(caminho.getParent(), "condominio-", ".tmp");
        try {
            try (Writer escritor = Files.newBufferedWriter(temporario, StandardCharsets.UTF_8)) {
                dados.store(escritor, "Condominio Viver Bem");
            }
            try {
                Files.move(temporario, caminho, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException erro) {
                Files.move(temporario, caminho, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporario);
        }
    }

    private static void gravar(Properties dados, String chave, Object valor) {
        dados.setProperty(chave, valor.toString());
    }

    private static String campo(Properties dados, String chave) throws IOException {
        String valor = dados.getProperty(chave);
        if (valor == null) {
            throw new IOException("Campo ausente no arquivo: " + chave);
        }
        return valor;
    }

    private static int inteiro(Properties dados, String chave) throws IOException {
        return Integer.parseInt(campo(dados, chave));
    }

    private static int quantidade(Properties dados, String chave) throws IOException {
        int quantidade = inteiro(dados, chave);
        if (quantidade < 0) {
            throw new IOException("Quantidade inválida em " + chave);
        }
        return quantidade;
    }

    private static BigDecimal decimal(Properties dados, String chave) throws IOException {
        return new BigDecimal(campo(dados, chave));
    }
}
