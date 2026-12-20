package biblioteca.servico;

import biblioteca.dominio.Emprestimo;
import biblioteca.dominio.Reserva;
import java.math.BigDecimal;

/**
 * Resultado de uma devolução: o empréstimo encerrado, os dias de atraso, a multa
 * e, se houver fila de reservas, a próxima reserva (S4).
 */
public record ResultadoDevolucao(Emprestimo emprestimo, long diasDeAtraso,
                                 BigDecimal multa, Reserva proximaReserva) {

    public boolean teveAtraso() {
        return diasDeAtraso > 0;
    }
}
