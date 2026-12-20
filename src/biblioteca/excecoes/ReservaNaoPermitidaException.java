package biblioteca.excecoes;

/** Livro tem exemplar disponivel ou nao tem exemplares (RN04, fluxo alternativo A do UC04). */
public class ReservaNaoPermitidaException extends BibliotecaException {

    public ReservaNaoPermitidaException(String mensagem) {
        super(mensagem);
    }
}
