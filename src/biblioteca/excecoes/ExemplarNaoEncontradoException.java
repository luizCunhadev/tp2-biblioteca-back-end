package biblioteca.excecoes;

/** Codigo de patrimonio inexistente (fluxo alternativo C do UC02). */
public class ExemplarNaoEncontradoException extends BibliotecaException {

    public ExemplarNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
