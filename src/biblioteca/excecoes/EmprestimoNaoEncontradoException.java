package biblioteca.excecoes;

/** Nao ha emprestimo ativo para o exemplar (fluxo alternativo B do UC03). */
public class EmprestimoNaoEncontradoException extends BibliotecaException {

    public EmprestimoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
