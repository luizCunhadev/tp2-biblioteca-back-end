package biblioteca.dominio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Obra do acervo. Compõe seus exemplares físicos: um Exemplar só é criado
 * por meio do Livro (composição).
 */
public class Livro {

    private final String titulo;
    private final String autor;
    private final String isbn;
    private final List<Exemplar> exemplares = new ArrayList<>();

    public Livro(String titulo, String autor, String isbn) {
        this.titulo = Validacao.textoObrigatorio(titulo, "titulo");
        this.autor = Validacao.textoObrigatorio(autor, "autor");
        this.isbn = Validacao.textoObrigatorio(isbn, "isbn");
    }

    /** RF02 - cria um exemplar já vinculado a este livro. */
    public Exemplar criarExemplar(String codigoPatrimonio, EstadoConservacao estado) {
        Exemplar exemplar = new Exemplar(codigoPatrimonio, estado, this);
        exemplares.add(exemplar);
        return exemplar;
    }

    public int contarDisponiveis() {
        int total = 0;
        for (Exemplar e : exemplares) {
            if (e.estaDisponivel()) {
                total++;
            }
        }
        return total;
    }

    public boolean temExemplarDisponivel() {
        return contarDisponiveis() > 0;
    }

    /** RF04 - busca por título, autor ou ISBN (sem diferenciar maiúsculas). */
    public boolean correspondeA(String termo) {
        String t = termo.toLowerCase(Locale.ROOT).trim();
        return titulo.toLowerCase(Locale.ROOT).contains(t)
                || autor.toLowerCase(Locale.ROOT).contains(t)
                || isbn.toLowerCase(Locale.ROOT).contains(t);
    }

    public String getTitulo() {
        return titulo;
    }

    public String getAutor() {
        return autor;
    }

    public String getIsbn() {
        return isbn;
    }

    public int getTotalExemplares() {
        return exemplares.size();
    }

    public List<Exemplar> getExemplares() {
        return Collections.unmodifiableList(exemplares);
    }

    @Override
    public String toString() {
        return titulo + " - " + autor + " (ISBN " + isbn + ")";
    }
}
