package biblioteca.dominio;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Ponto único das regras de negócio (RNF05): prazo (RN01), multa por dia
 * corrido (RN02) e limite de empréstimos ativos (RN03).
 */
public final class RegrasBiblioteca {

    /** RN01 - prazo padrão de empréstimo, em dias. */
    public static final int PRAZO_PADRAO_DIAS = 14;

    /** RN03 - máximo de empréstimos ativos simultâneos por membro. */
    public static final int LIMITE_EMPRESTIMOS_ATIVOS = 3;

    /** S1 - valor fixo da multa por dia corrido de atraso (R$ 1,00). */
    public static final BigDecimal MULTA_POR_DIA = new BigDecimal("1.00");

    private RegrasBiblioteca() {
    }

    public static LocalDate calcularDataPrevista(LocalDate dataRetirada, int prazoDias) {
        return dataRetirada.plusDays(prazoDias);
    }

    public static boolean limiteAtingido(int emprestimosAtivos) {
        return emprestimosAtivos >= LIMITE_EMPRESTIMOS_ATIVOS;
    }

    /** S7 - devolver até o último dia do prazo não gera atraso. */
    public static long calcularDiasDeAtraso(LocalDate dataPrevista, LocalDate dataReferencia) {
        return Math.max(0, ChronoUnit.DAYS.between(dataPrevista, dataReferencia));
    }

    /** RN02 - multa = dias corridos de atraso x valor diário. */
    public static BigDecimal calcularMulta(long diasDeAtraso) {
        return MULTA_POR_DIA.multiply(BigDecimal.valueOf(diasDeAtraso));
    }
}
