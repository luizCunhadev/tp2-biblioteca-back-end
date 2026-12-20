package biblioteca.dominio;

/** Estado de conservação de um exemplar físico. */
public enum EstadoConservacao {
    NOVO("Novo"),
    BOM("Bom"),
    REGULAR("Regular"),
    DANIFICADO("Danificado");

    private final String descricao;

    EstadoConservacao(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
