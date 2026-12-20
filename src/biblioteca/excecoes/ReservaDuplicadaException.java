package biblioteca.excecoes;

/** Membro ja possui reserva para o livro (S3, fluxo alternativo B do UC04). */
public class ReservaDuplicadaException extends BibliotecaException {

    public ReservaDuplicadaException(String mensagem) {
        super(mensagem);
    }
}
