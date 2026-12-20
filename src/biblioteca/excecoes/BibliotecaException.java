package biblioteca.excecoes;

/** Raiz das exceções de negócio do sistema (checada: obriga o chamador a tratar). */
public class BibliotecaException extends Exception {

    public BibliotecaException(String mensagem) {
        super(mensagem);
    }
}
