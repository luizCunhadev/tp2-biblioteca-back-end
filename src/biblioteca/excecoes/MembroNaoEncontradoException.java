package biblioteca.excecoes;

/** Matricula de membro inexistente (fluxo alternativo C do UC02). */
public class MembroNaoEncontradoException extends BibliotecaException {

    public MembroNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
