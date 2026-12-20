package biblioteca.excecoes;

/** Livro, exemplar ou membro ja cadastrado (UC05). */
public class CadastroDuplicadoException extends BibliotecaException {

    public CadastroDuplicadoException(String mensagem) {
        super(mensagem);
    }
}
