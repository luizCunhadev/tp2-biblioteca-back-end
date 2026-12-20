package biblioteca.excecoes;

/** Membro ja tem 3 emprestimos ativos (RN03, fluxo alternativo A do UC02). */
public class LimiteEmprestimosException extends BibliotecaException {

    public LimiteEmprestimosException(String mensagem) {
        super(mensagem);
    }
}
