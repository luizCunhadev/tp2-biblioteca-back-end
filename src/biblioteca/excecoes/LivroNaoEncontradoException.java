package biblioteca.excecoes;

/** ISBN inexistente no acervo. */
public class LivroNaoEncontradoException extends BibliotecaException {

    public LivroNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
