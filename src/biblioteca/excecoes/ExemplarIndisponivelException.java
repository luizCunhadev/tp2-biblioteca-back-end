package biblioteca.excecoes;

/** Exemplar ja esta emprestado (RF07, fluxo alternativo B do UC02). */
public class ExemplarIndisponivelException extends BibliotecaException {

    public ExemplarIndisponivelException(String mensagem) {
        super(mensagem);
    }
}
