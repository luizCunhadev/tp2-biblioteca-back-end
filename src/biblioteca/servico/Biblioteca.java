package biblioteca.servico;

import biblioteca.dominio.EstadoConservacao;
import biblioteca.dominio.Emprestimo;
import biblioteca.dominio.Exemplar;
import biblioteca.dominio.Livro;
import biblioteca.dominio.Membro;
import biblioteca.dominio.RegrasBiblioteca;
import biblioteca.dominio.Reserva;
import biblioteca.excecoes.CadastroDuplicadoException;
import biblioteca.excecoes.DadosInvalidosException;
import biblioteca.excecoes.EmprestimoNaoEncontradoException;
import biblioteca.excecoes.ExemplarIndisponivelException;
import biblioteca.excecoes.ExemplarNaoEncontradoException;
import biblioteca.excecoes.LimiteEmprestimosException;
import biblioteca.excecoes.LivroNaoEncontradoException;
import biblioteca.excecoes.MembroNaoEncontradoException;
import biblioteca.excecoes.ReservaDuplicadaException;
import biblioteca.excecoes.ReservaNaoPermitidaException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Queue;

/**
 * Fachada do sistema: guarda as coleções e realiza os casos de uso
 * (UC01 a UC05). As regras de negócio vêm de {@link RegrasBiblioteca}.
 */
public class Biblioteca {

    private final Map<String, Livro> livros = new LinkedHashMap<>();        // chave: ISBN
    private final Map<String, Membro> membros = new LinkedHashMap<>();      // chave: matrícula
    private final Map<String, Exemplar> exemplares = new LinkedHashMap<>(); // chave: patrimônio
    private final List<Emprestimo> emprestimos = new ArrayList<>();
    private final Map<String, Queue<Reserva>> reservas = new LinkedHashMap<>(); // chave: ISBN; FIFO (RF11)

    // ---------------------------------------------------------------- UC05

    public void cadastrarLivro(Livro livro) throws CadastroDuplicadoException {
        if (livros.containsKey(livro.getIsbn())) {
            throw new CadastroDuplicadoException("Ja existe livro com o ISBN " + livro.getIsbn() + ".");
        }
        livros.put(livro.getIsbn(), livro);
        reservas.put(livro.getIsbn(), new LinkedList<>());
    }

    public Exemplar cadastrarExemplar(String isbn, String codigoPatrimonio, EstadoConservacao estado)
            throws LivroNaoEncontradoException, CadastroDuplicadoException {
        Livro livro = buscarLivro(isbn);
        if (exemplares.containsKey(codigoPatrimonio)) {
            throw new CadastroDuplicadoException("Ja existe exemplar com o patrimonio " + codigoPatrimonio + ".");
        }
        Exemplar exemplar = livro.criarExemplar(codigoPatrimonio, estado);
        exemplares.put(exemplar.getCodigoPatrimonio(), exemplar);
        return exemplar;
    }

    public void cadastrarMembro(Membro membro) throws CadastroDuplicadoException {
        if (membros.containsKey(membro.getMatricula())) {
            throw new CadastroDuplicadoException("Ja existe membro com a matricula " + membro.getMatricula() + ".");
        }
        membros.put(membro.getMatricula(), membro);
    }

    // ---------------------------------------------------------------- UC01

    public List<Livro> consultarAcervo(String termo) {
        List<Livro> encontrados = new ArrayList<>();
        for (Livro livro : livros.values()) {
            if (livro.correspondeA(termo)) {
                encontrados.add(livro);
            }
        }
        return encontrados;
    }

    public List<Livro> listarAcervo() {
        return Collections.unmodifiableList(new ArrayList<>(livros.values()));
    }

    // ---------------------------------------------------------------- UC02

    public Emprestimo registrarEmprestimo(String matricula, String codigoPatrimonio, LocalDate dataRetirada)
            throws MembroNaoEncontradoException, ExemplarNaoEncontradoException,
                   ExemplarIndisponivelException, LimiteEmprestimosException {
        Membro membro = buscarMembro(matricula);
        Exemplar exemplar = buscarExemplar(codigoPatrimonio);

        if (!exemplar.estaDisponivel()) {
            throw new ExemplarIndisponivelException("O exemplar " + codigoPatrimonio
                    + " ja esta emprestado. Considere reservar o livro.");
        }
        if (RegrasBiblioteca.limiteAtingido(contarEmprestimosAtivos(membro))) {
            throw new LimiteEmprestimosException("O membro ja atingiu o limite de "
                    + RegrasBiblioteca.LIMITE_EMPRESTIMOS_ATIVOS + " emprestimos ativos.");
        }

        Emprestimo emprestimo = new Emprestimo(exemplar, membro, dataRetirada);
        exemplar.marcarEmprestado();
        emprestimos.add(emprestimo);
        removerReservaDoMembro(exemplar.getLivro(), membro);
        return emprestimo;
    }

    // ---------------------------------------------------------------- UC03

    public ResultadoDevolucao registrarDevolucao(String codigoPatrimonio, LocalDate dataDevolucao)
            throws EmprestimoNaoEncontradoException, DadosInvalidosException {
        Emprestimo emprestimo = localizarEmprestimoAtivo(codigoPatrimonio);
        if (dataDevolucao.isBefore(emprestimo.getDataRetirada())) {
            throw new DadosInvalidosException("A data de devolucao nao pode ser anterior a retirada ("
                    + emprestimo.getDataRetirada() + ").");
        }

        long dias = emprestimo.diasDeAtraso(dataDevolucao);
        var multa = RegrasBiblioteca.calcularMulta(dias);
        emprestimo.encerrar(dataDevolucao, multa);
        emprestimo.getExemplar().marcarDisponivel();

        Reserva proxima = proximaReserva(emprestimo.getExemplar().getLivro());
        return new ResultadoDevolucao(emprestimo, dias, multa, proxima);
    }

    // ---------------------------------------------------------------- UC04

    public Reserva reservarLivro(String matricula, String isbn, LocalDate dataReserva)
            throws MembroNaoEncontradoException, LivroNaoEncontradoException,
                   ReservaNaoPermitidaException, ReservaDuplicadaException {
        Membro membro = buscarMembro(matricula);
        Livro livro = buscarLivro(isbn);

        if (livro.getTotalExemplares() == 0) {
            throw new ReservaNaoPermitidaException("O livro ainda nao tem exemplares cadastrados.");
        }
        if (livro.temExemplarDisponivel()) {
            throw new ReservaNaoPermitidaException("Ha exemplar disponivel; solicite o emprestimo.");
        }
        if (possuiReserva(livro, membro)) {
            throw new ReservaDuplicadaException("O membro ja possui reserva para este livro.");
        }

        Reserva reserva = new Reserva(livro, membro, dataReserva);
        reservas.get(livro.getIsbn()).add(reserva);
        return reserva;
    }

    // ------------------------------------------------------------- consultas

    public List<Emprestimo> listarEmprestimosAtivos() {
        List<Emprestimo> ativos = new ArrayList<>();
        for (Emprestimo e : emprestimos) {
            if (e.estaAtivo()) {
                ativos.add(e);
            }
        }
        return ativos;
    }

    public List<Reserva> listarReservas(String isbn) throws LivroNaoEncontradoException {
        buscarLivro(isbn);
        return new ArrayList<>(reservas.get(isbn));
    }

    // ------------------------------------------------------ métodos internos

    private Membro buscarMembro(String matricula) throws MembroNaoEncontradoException {
        Membro membro = membros.get(matricula);
        if (membro == null) {
            throw new MembroNaoEncontradoException("Membro com matricula " + matricula + " nao encontrado.");
        }
        return membro;
    }

    private Exemplar buscarExemplar(String codigoPatrimonio) throws ExemplarNaoEncontradoException {
        Exemplar exemplar = exemplares.get(codigoPatrimonio);
        if (exemplar == null) {
            throw new ExemplarNaoEncontradoException("Exemplar com patrimonio " + codigoPatrimonio + " nao encontrado.");
        }
        return exemplar;
    }

    private Livro buscarLivro(String isbn) throws LivroNaoEncontradoException {
        Livro livro = livros.get(isbn);
        if (livro == null) {
            throw new LivroNaoEncontradoException("Livro com ISBN " + isbn + " nao encontrado.");
        }
        return livro;
    }

    private int contarEmprestimosAtivos(Membro membro) {
        int total = 0;
        for (Emprestimo e : emprestimos) {
            if (e.estaAtivo() && e.getMembro() == membro) {
                total++;
            }
        }
        return total;
    }

    private Emprestimo localizarEmprestimoAtivo(String codigoPatrimonio) throws EmprestimoNaoEncontradoException {
        for (Emprestimo e : emprestimos) {
            if (e.estaAtivo() && e.getExemplar().getCodigoPatrimonio().equals(codigoPatrimonio)) {
                return e;
            }
        }
        throw new EmprestimoNaoEncontradoException("Nao ha emprestimo ativo para o patrimonio "
                + codigoPatrimonio.toUpperCase(Locale.ROOT) + ".");
    }

    /** S4 - o primeiro da fila tem prioridade; null se não há reservas. */
    private Reserva proximaReserva(Livro livro) {
        return reservas.get(livro.getIsbn()).peek();
    }

    private boolean possuiReserva(Livro livro, Membro membro) {
        for (Reserva r : reservas.get(livro.getIsbn())) {
            if (r.getMembro() == membro) {
                return true;
            }
        }
        return false;
    }

    private void removerReservaDoMembro(Livro livro, Membro membro) {
        reservas.get(livro.getIsbn()).removeIf(r -> r.getMembro() == membro);
    }
}
