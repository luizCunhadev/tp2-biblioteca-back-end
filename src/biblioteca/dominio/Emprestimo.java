package biblioteca.dominio;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Empréstimo de um exemplar a um membro. Fica ativo até ser encerrado na devolução. */
public class Emprestimo {

    private final Exemplar exemplar;
    private final Membro membro;
    private final LocalDate dataRetirada;
    private final LocalDate dataPrevistaDevolucao;
    private LocalDate dataDevolucao;
    private BigDecimal multa = BigDecimal.ZERO;

    public Emprestimo(Exemplar exemplar, Membro membro, LocalDate dataRetirada) {
        this.exemplar = Validacao.naoNulo(exemplar, "exemplar");
        this.membro = Validacao.naoNulo(membro, "membro");
        this.dataRetirada = Validacao.naoNulo(dataRetirada, "data de retirada");
        this.dataPrevistaDevolucao =
                RegrasBiblioteca.calcularDataPrevista(dataRetirada, membro.getPrazoEmprestimoDias());
    }

    public boolean estaAtivo() {
        return dataDevolucao == null;
    }

    public long diasDeAtraso(LocalDate dataReferencia) {
        return RegrasBiblioteca.calcularDiasDeAtraso(dataPrevistaDevolucao, dataReferencia);
    }

    /** Encerra o empréstimo e registra a multa calculada (UC03). */
    public void encerrar(LocalDate dataDevolucao, BigDecimal multa) {
        if (!estaAtivo()) {
            throw new IllegalStateException("Emprestimo ja encerrado.");
        }
        this.dataDevolucao = Validacao.naoNulo(dataDevolucao, "data de devolucao");
        this.multa = Validacao.naoNulo(multa, "multa");
    }

    public Exemplar getExemplar() {
        return exemplar;
    }

    public Membro getMembro() {
        return membro;
    }

    public LocalDate getDataRetirada() {
        return dataRetirada;
    }

    public LocalDate getDataPrevistaDevolucao() {
        return dataPrevistaDevolucao;
    }

    public LocalDate getDataDevolucao() {
        return dataDevolucao;
    }

    public BigDecimal getMulta() {
        return multa;
    }

    @Override
    public String toString() {
        return exemplar.getCodigoPatrimonio() + " (" + exemplar.getLivro().getTitulo() + ") -> "
                + membro.getNome() + ", retirada " + dataRetirada + ", devolver ate " + dataPrevistaDevolucao;
    }
}
