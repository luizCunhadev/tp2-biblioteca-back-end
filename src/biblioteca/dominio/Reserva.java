package biblioteca.dominio;

import java.time.LocalDate;

/** Reserva de um livro por um membro, com a data em que foi feita (RF11). */
public class Reserva {

    private final Livro livro;
    private final Membro membro;
    private final LocalDate dataReserva;

    public Reserva(Livro livro, Membro membro, LocalDate dataReserva) {
        this.livro = Validacao.naoNulo(livro, "livro");
        this.membro = Validacao.naoNulo(membro, "membro");
        this.dataReserva = Validacao.naoNulo(dataReserva, "data da reserva");
    }

    public Livro getLivro() {
        return livro;
    }

    public Membro getMembro() {
        return membro;
    }

    public LocalDate getDataReserva() {
        return dataReserva;
    }

    @Override
    public String toString() {
        return membro.getNome() + " reservou \"" + livro.getTitulo() + "\" em " + dataReserva;
    }
}
