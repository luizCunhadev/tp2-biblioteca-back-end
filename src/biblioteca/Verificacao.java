package biblioteca;

import biblioteca.dominio.Aluno;
import biblioteca.dominio.EstadoConservacao;
import biblioteca.dominio.Funcionario;
import biblioteca.dominio.Livro;
import biblioteca.dominio.Membro;
import biblioteca.dominio.Professor;
import biblioteca.excecoes.*;
import biblioteca.servico.Biblioteca;
import biblioteca.servico.ResultadoDevolucao;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Verificação automática simples (sem framework): roda os cenários e imprime OK/FALHA. */
public class Verificacao {

    @FunctionalInterface
    interface Acao {
        void executar() throws Exception;
    }

    private static int falhas = 0;

    public static void main(String[] args) throws Exception {
        Biblioteca b = novaBiblioteca();
        LocalDate hoje = LocalDate.of(2026, 12, 1);

        // UC02 - empréstimo
        var emp = b.registrarEmprestimo("A001", "PAT-001", hoje);
        verificar("UC02: prazo de 14 dias", emp.getDataPrevistaDevolucao().equals(hoje.plusDays(14)));
        verificar("UC02: exemplar fica indisponivel", !emp.getExemplar().estaDisponivel());
        esperar("UC02-B: exemplar ja emprestado", ExemplarIndisponivelException.class,
                () -> b.registrarEmprestimo("P001", "PAT-001", hoje));
        esperar("UC02-C: matricula inexistente", MembroNaoEncontradoException.class,
                () -> b.registrarEmprestimo("X999", "PAT-002", hoje));
        esperar("UC02-C: patrimonio inexistente", ExemplarNaoEncontradoException.class,
                () -> b.registrarEmprestimo("A001", "PAT-999", hoje));
        b.registrarEmprestimo("A001", "PAT-002", hoje);
        b.registrarEmprestimo("A001", "PAT-003", hoje);
        esperar("UC02-A: limite de 3 emprestimos (RN03)", LimiteEmprestimosException.class,
                () -> b.registrarEmprestimo("A001", "PAT-004", hoje));

        // UC03 - devolução
        ResultadoDevolucao r1 = b.registrarDevolucao("PAT-001", hoje.plusDays(14));
        verificar("UC03: ultimo dia do prazo sem multa (S7)", r1.diasDeAtraso() == 0
                && r1.multa().compareTo(BigDecimal.ZERO) == 0);
        verificar("UC03: exemplar volta a ficar disponivel", r1.emprestimo().getExemplar().estaDisponivel());
        ResultadoDevolucao r2 = b.registrarDevolucao("PAT-002", hoje.plusDays(19));
        verificar("UC03-A: 5 dias de atraso = R$ 5,00 (RN02)", r2.diasDeAtraso() == 5
                && r2.multa().compareTo(new BigDecimal("5.00")) == 0);
        verificar("UC03-A: multa registrada no emprestimo", r2.emprestimo().getMulta().compareTo(new BigDecimal("5.00")) == 0);
        esperar("UC03-B: sem emprestimo ativo", EmprestimoNaoEncontradoException.class,
                () -> b.registrarDevolucao("PAT-001", hoje.plusDays(20)));
        esperar("UC03: data anterior a retirada", DadosInvalidosException.class,
                () -> b.registrarDevolucao("PAT-003", hoje.minusDays(1)));

        // UC04 - reserva (PAT-003 emprestado a A001; PAT-004 disponível)
        esperar("UC04-A: reserva com exemplar disponivel", ReservaNaoPermitidaException.class,
                () -> b.reservarLivro("P001", "9788582601976", hoje));
        b.registrarEmprestimo("P001", "PAT-004", hoje);
        b.reservarLivro("F001", "9788582601976", hoje);
        esperar("UC04-B: reserva duplicada", ReservaDuplicadaException.class,
                () -> b.reservarLivro("F001", "9788582601976", hoje));
        b.reservarLivro("A001", "9788582601976", hoje.plusDays(1));
        verificar("UC04: fila mantem ordem de chegada (RF11)",
                b.listarReservas("9788582601976").get(0).getMembro().getMatricula().equals("F001"));
        ResultadoDevolucao r3 = b.registrarDevolucao("PAT-004", hoje.plusDays(3));
        verificar("S4: primeiro da fila tem prioridade na devolucao",
                r3.proximaReserva() != null && r3.proximaReserva().getMembro().getMatricula().equals("F001"));

        // UC01 e UC05
        verificar("UC01: busca por titulo (sem diferenciar maiusculas)", b.consultarAcervo("clean").size() == 1);
        verificar("UC01: busca por autor", b.consultarAcervo("fowler").size() == 1);
        verificar("UC01: busca por ISBN", b.consultarAcervo("9788582601976").size() == 1);
        esperar("UC05: livro duplicado", CadastroDuplicadoException.class,
                () -> b.cadastrarLivro(new Livro("Outro", "Autor", "9780132350884")));
        esperar("UC05: membro duplicado", CadastroDuplicadoException.class,
                () -> b.cadastrarMembro(new Aluno("Outra Ana", "A001")));
        esperar("UC05: campo obrigatorio vazio", IllegalArgumentException.class,
                () -> new Aluno("   ", "A777"));

        // Polimorfismo
        Membro[] tipos = {new Aluno("a", "1"), new Professor("b", "2"), new Funcionario("c", "3")};
        verificar("Polimorfismo: getTipo()", tipos[0].getTipo().equals("Aluno")
                && tipos[1].getTipo().equals("Professor") && tipos[2].getTipo().equals("Funcionario"));

        System.out.println(falhas == 0 ? "\nTodos os cenarios passaram." : "\nFalhas: " + falhas);
        if (falhas > 0) {
            System.exit(1);
        }
    }

    private static Biblioteca novaBiblioteca() throws Exception {
        Biblioteca b = new Biblioteca();
        b.cadastrarLivro(new Livro("Clean Code", "Robert C. Martin", "9780132350884"));
        b.cadastrarLivro(new Livro("UML Essencial", "Martin Fowler", "9788577808076"));
        b.cadastrarLivro(new Livro("Estruturas de Dados", "Nina Edelweiss", "9788582601976"));
        b.cadastrarExemplar("9780132350884", "PAT-001", EstadoConservacao.BOM);
        b.cadastrarExemplar("9780132350884", "PAT-002", EstadoConservacao.NOVO);
        b.cadastrarExemplar("9788577808076", "PAT-003", EstadoConservacao.REGULAR);
        b.cadastrarExemplar("9788582601976", "PAT-004", EstadoConservacao.BOM);
        b.cadastrarMembro(new Aluno("Ana Souza", "A001"));
        b.cadastrarMembro(new Professor("Carlos Lima", "P001"));
        b.cadastrarMembro(new Funcionario("Marta Dias", "F001"));
        return b;
    }

    private static void verificar(String nome, boolean condicao) {
        System.out.println((condicao ? "[OK]    " : "[FALHA] ") + nome);
        if (!condicao) {
            falhas++;
        }
    }

    private static void esperar(String nome, Class<? extends Exception> tipo, Acao acao) {
        try {
            acao.executar();
            verificar(nome + " (excecao esperada nao ocorreu)", false);
        } catch (Exception e) {
            verificar(nome + " -> " + e.getClass().getSimpleName(), tipo.isInstance(e));
        }
    }
}
