package servico;

import excecao.RegraNegocioException;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import modelo.CobrancaMensal;
import modelo.ReservaSalao;
import modelo.Responsavel;
import modelo.Unidade;
import modelo.Validacao;

public class CondominioService {
    private final List<Responsavel> responsaveis = new ArrayList<>();
    private final List<Unidade> unidades = new ArrayList<>();
    private final List<ReservaSalao> reservas = new ArrayList<>();
    private final CobrancaService cobrancaService;
    private final Clock relogio;

    public CondominioService() {
        this(Clock.systemDefaultZone());
    }

    public CondominioService(Clock relogio) {
        this.relogio = Objects.requireNonNull(relogio, "O relógio é obrigatório.");
        this.cobrancaService = new CobrancaService();
    }

    public LocalDate getHoje() {
        return LocalDate.now(relogio);
    }

    public Responsavel cadastrarResponsavel(int codigo, String nome)
            throws RegraNegocioException {
        return adicionarResponsavel(new Responsavel(codigo, nome));
    }

    public Responsavel cadastrarResponsavel(int codigo, String nome, String telefone)
            throws RegraNegocioException {
        return adicionarResponsavel(new Responsavel(codigo, nome, telefone));
    }

    private Responsavel adicionarResponsavel(Responsavel responsavel)
            throws RegraNegocioException {
        for (Responsavel cadastrado : responsaveis) {
            if (cadastrado.getCodigo() == responsavel.getCodigo()) {
                throw new RegraNegocioException("Já existe um responsável com esse código.");
            }
        }
        responsaveis.add(responsavel);
        return responsavel;
    }

    public List<Responsavel> listarResponsaveis() {
        return List.copyOf(responsaveis);
    }

    public Responsavel buscarResponsavel(int codigo) throws RegraNegocioException {
        for (Responsavel responsavel : responsaveis) {
            if (responsavel.getCodigo() == codigo) {
                return responsavel;
            }
        }
        throw new RegraNegocioException("Responsável não encontrado.");
    }

    public List<Responsavel> buscarResponsavel(String nome) throws RegraNegocioException {
        String termo = Validacao.texto(nome, "O nome para busca").toLowerCase(Locale.ROOT);
        List<Responsavel> resultado = new ArrayList<>();
        for (Responsavel responsavel : responsaveis) {
            if (responsavel.getNome().toLowerCase(Locale.ROOT).contains(termo)) {
                resultado.add(responsavel);
            }
        }
        return List.copyOf(resultado);
    }

    public void alterarResponsavel(int codigo, String nome, String telefone)
            throws RegraNegocioException {
        buscarResponsavel(codigo).alterarDados(nome, telefone);
    }

    public void removerResponsavel(int codigo) throws RegraNegocioException {
        Responsavel responsavel = buscarResponsavel(codigo);
        for (Unidade unidade : unidades) {
            if (unidade.getResponsavel().getCodigo() == codigo) {
                throw new RegraNegocioException("O responsável possui unidade vinculada.");
            }
        }
        responsaveis.remove(responsavel);
    }

    public void cadastrarUnidade(Unidade unidade) throws RegraNegocioException {
        if (unidade == null) {
            throw new RegraNegocioException("A unidade é obrigatória.");
        }
        for (Unidade cadastrada : unidades) {
            if (cadastrada.getCodigo() == unidade.getCodigo()) {
                throw new RegraNegocioException("Já existe uma unidade com esse código.");
            }
        }
        validarIdentificacao(unidade.getIdentificacao(), -1);
        Responsavel responsavel = buscarResponsavel(unidade.getResponsavel().getCodigo());
        if (responsavel != unidade.getResponsavel()) {
            throw new RegraNegocioException("Use o responsável retornado pelo cadastro.");
        }
        unidades.add(unidade);
    }

    private void validarIdentificacao(String identificacao, int codigoIgnorado)
            throws RegraNegocioException {
        String texto = Validacao.texto(identificacao, "A identificação");
        for (Unidade unidade : unidades) {
            if (unidade.getCodigo() != codigoIgnorado
                    && unidade.getIdentificacao().equalsIgnoreCase(texto)) {
                throw new RegraNegocioException("Já existe uma unidade com essa identificação.");
            }
        }
    }

    public List<Unidade> listarUnidades() {
        return List.copyOf(unidades);
    }

    public Unidade buscarUnidade(int codigo) throws RegraNegocioException {
        for (Unidade unidade : unidades) {
            if (unidade.getCodigo() == codigo) {
                return unidade;
            }
        }
        throw new RegraNegocioException("Unidade não encontrada.");
    }

    public List<Unidade> buscarUnidade(String identificacao) throws RegraNegocioException {
        String termo = Validacao.texto(identificacao, "A identificação para busca")
                .toLowerCase(Locale.ROOT);
        List<Unidade> resultado = new ArrayList<>();
        for (Unidade unidade : unidades) {
            if (unidade.getIdentificacao().toLowerCase(Locale.ROOT).contains(termo)) {
                resultado.add(unidade);
            }
        }
        return List.copyOf(resultado);
    }

    public void alterarUnidade(int codigo, String identificacao, BigDecimal taxaBase,
            int codigoResponsavel) throws RegraNegocioException {
        Unidade unidade = buscarUnidade(codigo);
        Responsavel responsavel = buscarResponsavel(codigoResponsavel);
        validarIdentificacao(identificacao, codigo);
        unidade.alterarDados(identificacao, taxaBase, responsavel);
    }

    public void removerUnidade(int codigo) throws RegraNegocioException {
        Unidade unidade = buscarUnidade(codigo);
        for (ReservaSalao reserva : reservas) {
            if (reserva.getUnidade().getCodigo() == codigo) {
                throw new RegraNegocioException("A unidade possui histórico de reservas.");
            }
        }
        if (cobrancaService.possuiCobranca(codigo)) {
            throw new RegraNegocioException("A unidade possui cobrança registrada.");
        }
        unidades.remove(unidade);
    }

    public ReservaSalao reservarSalao(int codigo, int codigoUnidade, LocalDate data,
            BigDecimal valor) throws RegraNegocioException {
        Unidade unidade = buscarUnidade(codigoUnidade);
        ReservaSalao novaReserva = new ReservaSalao(codigo, data, valor, unidade);
        if (data.isBefore(getHoje())) {
            throw new RegraNegocioException("Não é possível reservar uma data passada.");
        }
        verificarCompetenciaAberta(codigoUnidade, YearMonth.from(data));
        return registrarReserva(novaReserva);
    }

    public ReservaSalao restaurarReserva(int codigo, int codigoUnidade, LocalDate data,
            BigDecimal valor, boolean cancelada) throws RegraNegocioException {
        ReservaSalao reserva = new ReservaSalao(codigo, data, valor, buscarUnidade(codigoUnidade));
        if (cancelada) {
            reserva.cancelar();
        }
        return registrarReserva(reserva);
    }

    private ReservaSalao registrarReserva(ReservaSalao novaReserva) throws RegraNegocioException {
        for (ReservaSalao reserva : reservas) {
            if (reserva.getCodigo() == novaReserva.getCodigo()) {
                throw new RegraNegocioException("Já existe uma reserva com esse código.");
            }
            if (!novaReserva.isCancelada() && !reserva.isCancelada()
                    && reserva.getData().equals(novaReserva.getData())) {
                throw new RegraNegocioException("O salão já está reservado nessa data.");
            }
        }
        reservas.add(novaReserva);
        return novaReserva;
    }

    private void verificarCompetenciaAberta(int codigoUnidade, YearMonth competencia)
            throws RegraNegocioException {
        if (cobrancaService.possuiCobranca(codigoUnidade, competencia)) {
            throw new RegraNegocioException("A competência está fechada para esta unidade.");
        }
    }

    public ReservaSalao buscarReserva(int codigo) throws RegraNegocioException {
        for (ReservaSalao reserva : reservas) {
            if (reserva.getCodigo() == codigo) {
                return reserva;
            }
        }
        throw new RegraNegocioException("Reserva não encontrada.");
    }

    public List<ReservaSalao> listarReservas() {
        return List.copyOf(reservas);
    }

    public void cancelarReserva(int codigo) throws RegraNegocioException {
        ReservaSalao reserva = buscarReserva(codigo);
        if (reserva.isCancelada()) {
            throw new RegraNegocioException("Esta reserva já está cancelada.");
        }
        if (!reserva.getData().isAfter(getHoje())) {
            throw new RegraNegocioException("O cancelamento só é permitido antes do dia reservado.");
        }
        verificarCompetenciaAberta(reserva.getUnidade().getCodigo(),
                YearMonth.from(reserva.getData()));
        reserva.cancelar();
    }

    public CobrancaMensal gerarCobranca(int codigo, int codigoUnidade, YearMonth competencia)
            throws RegraNegocioException {
        return cobrancaService.gerar(codigo, buscarUnidade(codigoUnidade), competencia, reservas);
    }

    public void restaurarCobranca(CobrancaMensal cobranca) throws RegraNegocioException {
        if (buscarUnidade(cobranca.getUnidade().getCodigo()) != cobranca.getUnidade()) {
            throw new RegraNegocioException("A unidade da cobrança não corresponde ao cadastro.");
        }
        cobrancaService.restaurar(cobranca);
    }

    public List<CobrancaMensal> listarTodasCobrancas() {
        return cobrancaService.listarTodas();
    }

    public CobrancaMensal buscarCobranca(int codigo) throws RegraNegocioException {
        return cobrancaService.buscar(codigo);
    }

    public List<CobrancaMensal> listarCobrancas(YearMonth competencia)
            throws RegraNegocioException {
        return cobrancaService.listar(competencia);
    }
}
