package biblioteca.excecoes;

/** Dado de entrada invalido, como data de devolucao anterior a retirada. */
public class DadosInvalidosException extends BibliotecaException {

    public DadosInvalidosException(String mensagem) {
        super(mensagem);
    }
}
