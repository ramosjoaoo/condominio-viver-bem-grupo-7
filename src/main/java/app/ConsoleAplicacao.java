package app;

import excecao.RegraNegocioException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;
import modelo.Apartamento;
import modelo.CobrancaMensal;
import modelo.Cobertura;
import modelo.ItemCobranca;
import modelo.Responsavel;
import modelo.SalaComercial;
import modelo.Unidade;
import servico.CondominioService;

public class ConsoleAplicacao {
    private final CondominioService servico;
    private Scanner entrada;
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter
            .ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter FORMATO_MES = DateTimeFormatter
            .ofPattern("MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    public ConsoleAplicacao(CondominioService servico) {
        this.servico = servico;
    }

    public void executar() {
        System.out.println("CONDOMÍNIO VIVER BEM - CONSOLE DO DOMÍNIO");
        System.out.println("O modo de console usa dados temporários em memória.");
        try (Scanner leitor = new Scanner(System.in, StandardCharsets.UTF_8)) {
            entrada = leitor;
            boolean continuar = true;
            while (continuar) {
                try {
                    System.out.println("\n1 - Responsáveis\n2 - Unidades\n3 - Reservas do salão"
                            + "\n4 - Cobranças\n5 - Carregar exemplo\n0 - Sair");
                    int opcao = lerInteiro("Opção: ");
                    if (opcao == 1) {
                        menuResponsaveis();
                    } else if (opcao == 2) {
                        menuUnidades();
                    } else if (opcao == 3) {
                        menuReservas();
                    } else if (opcao == 4) {
                        menuCobrancas();
                    } else if (opcao == 5) {
                        YearMonth mes = DadosExemplo.carregar(servico);
                        System.out.println("Exemplo carregado. Reservas em " + mes.format(FORMATO_MES));
                    } else if (opcao == 0) {
                        continuar = false;
                    } else {
                        System.out.println("Opção inválida.");
                    }
                } catch (RegraNegocioException erro) {
                    System.out.println("Não foi possível concluir: " + erro.getMessage());
                } catch (NumberFormatException erro) {
                    System.out.println("Número inválido. Use inteiros nos códigos e 300,00 nos valores.");
                } catch (DateTimeParseException erro) {
                    System.out.println("Data inválida. Use dd/mm/aaaa para datas ou mm/aaaa para o mês.");
                } catch (NoSuchElementException erro) {
                    System.out.println("\nEntrada encerrada.");
                    continuar = false;
                }
            }
        }
        System.out.println("Sistema encerrado.");
    }

    private void menuResponsaveis() throws RegraNegocioException {
        System.out.println("\nRESPONSÁVEIS\n1 - Cadastrar\n2 - Listar\n3 - Buscar por código"
                + "\n4 - Buscar por nome\n5 - Alterar\n6 - Remover\n0 - Voltar");
        int opcao = lerInteiro("Opção: ");
        if (opcao == 1) {
            int codigo = lerInteiro("Código: ");
            String nome = lerTexto("Nome: ");
            String telefone = lerTexto("Telefone (opcional): ");
            System.out.println("Cadastrado: " + servico.cadastrarResponsavel(codigo, nome, telefone));
        } else if (opcao == 2) {
            exibirLista(servico.listarResponsaveis());
        } else if (opcao == 3) {
            System.out.println(servico.buscarResponsavel(lerInteiro("Código: ")));
        } else if (opcao == 4) {
            exibirLista(servico.buscarResponsavel(lerTexto("Nome ou parte do nome: ")));
        } else if (opcao == 5) {
            int codigo = lerInteiro("Código: ");
            String nome = lerTexto("Novo nome: ");
            String telefone = lerTexto("Novo telefone (opcional): ");
            servico.alterarResponsavel(codigo, nome, telefone);
            System.out.println("Responsável alterado.");
        } else if (opcao == 6) {
            servico.removerResponsavel(lerInteiro("Código: "));
            System.out.println("Responsável removido.");
        } else if (opcao != 0) {
            System.out.println("Opção inválida.");
        }
    }

    private void menuUnidades() throws RegraNegocioException {
        System.out.println("\nUNIDADES\n1 - Cadastrar\n2 - Listar\n3 - Buscar por código"
                + "\n4 - Buscar por identificação\n5 - Alterar\n6 - Remover\n0 - Voltar");
        int opcao = lerInteiro("Opção: ");
        if (opcao == 1) {
            cadastrarUnidade();
        } else if (opcao == 2) {
            exibirUnidades(servico.listarUnidades());
        } else if (opcao == 3) {
            exibirUnidades(List.of(servico.buscarUnidade(lerInteiro("Código: "))));
        } else if (opcao == 4) {
            exibirUnidades(servico.buscarUnidade(lerTexto("Identificação ou parte dela: ")));
        } else if (opcao == 5) {
            int codigo = lerInteiro("Código: ");
            String identificacao = lerTexto("Nova identificação: ");
            BigDecimal taxa = lerDinheiro("Nova taxa-base: ");
            int responsavel = lerInteiro("Código do responsável: ");
            servico.alterarUnidade(codigo, identificacao, taxa, responsavel);
            System.out.println("Unidade alterada.");
        } else if (opcao == 6) {
            servico.removerUnidade(lerInteiro("Código: "));
            System.out.println("Unidade removida.");
        } else if (opcao != 0) {
            System.out.println("Opção inválida.");
        }
    }

    private void cadastrarUnidade() throws RegraNegocioException {
        int tipo = lerInteiro("Tipo: 1 - Apartamento | 2 - Cobertura | 3 - Sala comercial: ");
        if (tipo < 1 || tipo > 3) {
            System.out.println("Tipo inválido.");
            return;
        }
        int codigo = lerInteiro("Código: ");
        String identificacao = lerTexto("Identificação: ");
        BigDecimal taxa = lerDinheiro("Taxa-base (ex.: 300,00): ");
        Responsavel responsavel = servico.buscarResponsavel(lerInteiro("Código do responsável: "));
        Unidade unidade;
        if (tipo == 1) {
            unidade = new Apartamento(codigo, identificacao, taxa, responsavel);
        } else if (tipo == 2) {
            unidade = new Cobertura(codigo, identificacao, taxa, responsavel);
        } else {
            unidade = new SalaComercial(codigo, identificacao, taxa, responsavel);
        }
        servico.cadastrarUnidade(unidade);
        System.out.println("Unidade cadastrada.");
    }

    private void menuReservas() throws RegraNegocioException {
        System.out.println("\nRESERVAS\n1 - Reservar\n2 - Listar\n3 - Buscar por código"
                + "\n4 - Cancelar\n0 - Voltar");
        int opcao = lerInteiro("Opção: ");
        if (opcao == 1) {
            int codigo = lerInteiro("Código da reserva: ");
            int unidade = lerInteiro("Código da unidade: ");
            LocalDate data = LocalDate.parse(lerTexto("Data (dd/mm/aaaa): "), FORMATO_DATA);
            BigDecimal valor = lerDinheiro("Valor da reserva (ex.: 150,00): ");
            System.out.println("Registrada: " + servico.reservarSalao(codigo, unidade, data, valor));
        } else if (opcao == 2) {
            exibirLista(servico.listarReservas());
        } else if (opcao == 3) {
            System.out.println(servico.buscarReserva(lerInteiro("Código: ")));
        } else if (opcao == 4) {
            servico.cancelarReserva(lerInteiro("Código: "));
            System.out.println("Reserva cancelada. A data foi liberada.");
        } else if (opcao != 0) {
            System.out.println("Opção inválida.");
        }
    }

    private void menuCobrancas() throws RegraNegocioException {
        System.out.println("\nCOBRANÇAS\n1 - Gerar\n2 - Relatório do mês"
                + "\n3 - Consultar detalhes\n0 - Voltar");
        int opcao = lerInteiro("Opção: ");
        if (opcao == 1) {
            int codigo = lerInteiro("Código da cobrança: ");
            int unidade = lerInteiro("Código da unidade: ");
            YearMonth competencia = lerCompetencia();
            exibirCobranca(servico.gerarCobranca(codigo, unidade, competencia));
        } else if (opcao == 2) {
            List<CobrancaMensal> cobrancas = servico.listarCobrancas(lerCompetencia());
            exibirLista(cobrancas);
            BigDecimal total = new BigDecimal("0.00");
            for (CobrancaMensal cobranca : cobrancas) {
                total = total.add(cobranca.getTotal());
            }
            System.out.println("Total do mês: " + formatarDinheiro(total));
        } else if (opcao == 3) {
            exibirCobranca(servico.buscarCobranca(lerInteiro("Código: ")));
        } else if (opcao != 0) {
            System.out.println("Opção inválida.");
        }
    }

    private void exibirUnidades(List<Unidade> unidades) {
        if (unidades.isEmpty()) {
            System.out.println("Nenhum registro encontrado.");
        }
        for (Unidade unidade : unidades) {
            System.out.println(unidade + " | Responsável: " + unidade.getResponsavel().getNome()
                    + " | Taxa: " + formatarDinheiro(unidade.calcularTaxa()));
        }
    }

    private void exibirCobranca(CobrancaMensal cobranca) {
        System.out.println(cobranca);
        for (ItemCobranca item : cobranca.getItens()) {
            System.out.println("  " + item);
        }
    }

    private void exibirLista(List<?> registros) {
        if (registros.isEmpty()) {
            System.out.println("Nenhum registro encontrado.");
        }
        for (Object registro : registros) {
            System.out.println(registro);
        }
    }

    private String formatarDinheiro(BigDecimal valor) {
        return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR")).format(valor);
    }

    private String lerTexto(String mensagem) {
        System.out.print(mensagem);
        return entrada.nextLine().strip();
    }

    private int lerInteiro(String mensagem) {
        return Integer.parseInt(lerTexto(mensagem));
    }

    private BigDecimal lerDinheiro(String mensagem) {
        String valor = lerTexto(mensagem);
        if (!valor.matches("[+-]?\\d+(?:[.,]\\d{1,2})?")) {
            throw new NumberFormatException("Formato monetário inválido.");
        }
        return new BigDecimal(valor.replace(',', '.'));
    }

    private YearMonth lerCompetencia() {
        return YearMonth.parse(lerTexto("Competência (mm/aaaa): "), FORMATO_MES);
    }
}
