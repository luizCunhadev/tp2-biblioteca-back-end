package biblioteca.dominio;

/** Cópia física de um livro. Construtor restrito ao pacote: quem cria é o Livro. */
public class Exemplar {

    private final String codigoPatrimonio;
    private final Livro livro;
    private EstadoConservacao estado;
    private boolean disponivel = true;

    Exemplar(String codigoPatrimonio, EstadoConservacao estado, Livro livro) {
        this.codigoPatrimonio = Validacao.textoObrigatorio(codigoPatrimonio, "codigo de patrimonio");
        this.estado = Validacao.naoNulo(estado, "estado de conservacao");
        this.livro = Validacao.naoNulo(livro, "livro");
    }

    public boolean estaDisponivel() {
        return disponivel;
    }

    public void marcarEmprestado() {
        this.disponivel = false;
    }

    public void marcarDisponivel() {
        this.disponivel = true;
    }

    public void setEstado(EstadoConservacao estado) {
        this.estado = Validacao.naoNulo(estado, "estado de conservacao");
    }

    public String getCodigoPatrimonio() {
        return codigoPatrimonio;
    }

    public EstadoConservacao getEstado() {
        return estado;
    }

    public Livro getLivro() {
        return livro;
    }

    @Override
    public String toString() {
        return codigoPatrimonio + " [" + estado.getDescricao() + ", "
                + (disponivel ? "disponivel" : "emprestado") + "]";
    }
}
