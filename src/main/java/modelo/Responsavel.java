package modelo;

import excecao.RegraNegocioException;

public final class Responsavel {
    private final int codigo;
    private String nome;
    private String telefone;

    public Responsavel(int codigo, String nome) throws RegraNegocioException {
        this(codigo, nome, "");
    }

    public Responsavel(int codigo, String nome, String telefone) throws RegraNegocioException {
        this.codigo = Validacao.codigo(codigo);
        alterarDados(nome, telefone);
    }

    public int getCodigo() {
        return codigo;
    }

    public String getNome() {
        return nome;
    }

    public String getTelefone() {
        return telefone;
    }

    public void alterarDados(String nome, String telefone) throws RegraNegocioException {
        String nomeValidado = Validacao.texto(nome, "O nome");
        String telefoneValidado = telefone == null ? "" : telefone.strip();
        this.nome = nomeValidado;
        this.telefone = telefoneValidado;
    }

    @Override
    public String toString() {
        return codigo + " - " + nome + " | Telefone: "
                + (telefone.isEmpty() ? "não informado" : telefone);
    }
}
