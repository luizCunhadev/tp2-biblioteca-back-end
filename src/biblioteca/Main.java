package biblioteca;

import biblioteca.dominio.Aluno;
import biblioteca.dominio.EstadoConservacao;
import biblioteca.dominio.Emprestimo;
import biblioteca.dominio.Funcionario;
import biblioteca.dominio.Livro;
import biblioteca.dominio.Membro;
import biblioteca.dominio.Professor;
import biblioteca.dominio.Reserva;
import biblioteca.excecoes.BibliotecaException;
import biblioteca.servico.Biblioteca;
import biblioteca.servico.ResultadoDevolucao;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;

/** Interface de console (RNF02). Só lê entradas, chama a Biblioteca e mostra mensagens. */
public class Main {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final Scanner ENTRADA = new Scanner(System.in);

    public static void main(String[] args) {
        Biblioteca biblioteca = new Biblioteca();
        carregarDadosDeExemplo(biblioteca);

        try {
            int opcao;
            do {
                exibirMenu();
                opcao = lerInteiro("Escolha uma opcao: ");
                executar(opcao, biblioteca);
            } while (opcao != 0);
        } catch (NoSuchElementException e) {
            System.out.println("\nEntrada encerrada. Saindo do sistema.");
        }
    }

    private static void exibirMenu() {
        System.out.println();
        System.out.println("==================================");
        System.out.println(" SISTEMA DE BIBLIOTECA UNIVERSITARIA");
        System.out.println("==================================");
        System.out.println("1 - Consultar acervo");
        System.out.println("2 - Realizar emprestimo");
        System.out.println("3 - Registrar devolucao");
        System.out.println("4 - Reservar livro");
        System.out.println("5 - Cadastrar livro");
        System.out.println("6 - Cadastrar exemplar");
        System.out.println("7 - Cadastrar membro");
        System.out.println("8 - Listar emprestimos ativos");
        System.out.println("0 - Sair");
    }

    private static void executar(int opcao, Biblioteca biblioteca) {
        try {
            switch (opcao) {
                case 1 -> consultarAcervo(biblioteca);
                case 2 -> realizarEmprestimo(biblioteca);
                case 3 -> registrarDevolucao(biblioteca);
                case 4 -> reservarLivro(biblioteca);
                case 5 -> cadastrarLivro(biblioteca);
                case 6 -> cadastrarExemplar(biblioteca);
                case 7 -> cadastrarMembro(biblioteca);
                case 8 -> listarEmprestimos(biblioteca);
                case 0 -> System.out.println("Encerrando o sistema.");
                default -> System.out.println("Opcao invalida. Escolha um numero do menu.");
            }
        } catch (BibliotecaException e) {
            System.out.println("Operacao nao realizada: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("Dado invalido: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------- casos de uso

    private static void consultarAcervo(Biblioteca biblioteca) {
        String termo = lerTexto("Titulo, autor ou ISBN (vazio lista tudo): ");
        List<Livro> livros = termo.isEmpty() ? biblioteca.listarAcervo() : biblioteca.consultarAcervo(termo);
        if (livros.isEmpty()) {
            System.out.println("Nenhum livro encontrado.");
            return;
        }
        for (Livro livro : livros) {
            System.out.println("- " + livro + " | disponiveis: " + livro.contarDisponiveis()
                    + " de " + livro.getTotalExemplares());
        }
    }

    private static void realizarEmprestimo(Biblioteca biblioteca) throws BibliotecaException {
        System.out.println("--- EMPRESTIMO ---");
        String matricula = lerTexto("Matricula do membro: ");
        String patrimonio = lerTexto("Codigo de patrimonio do exemplar: ");
        Emprestimo e = biblioteca.registrarEmprestimo(matricula, patrimonio, LocalDate.now());
        System.out.println("Emprestimo registrado para " + e.getMembro().getNome() + ".");
        System.out.println("Devolver ate: " + e.getDataPrevistaDevolucao().format(FORMATO_DATA));
    }

    private static void registrarDevolucao(Biblioteca biblioteca) throws BibliotecaException {
        System.out.println("--- DEVOLUCAO ---");
        String patrimonio = lerTexto("Codigo de patrimonio do exemplar: ");
        LocalDate data = lerData("Data da devolucao (dd/MM/aaaa, vazio = hoje): ");
        ResultadoDevolucao r = biblioteca.registrarDevolucao(patrimonio, data);
        if (r.teveAtraso()) {
            System.out.println("Devolucao com " + r.diasDeAtraso() + " dia(s) de atraso.");
            System.out.println("Multa: " + formatarValor(r.multa()));
        } else {
            System.out.println("Devolucao dentro do prazo. Sem multa.");
        }
        if (r.proximaReserva() != null) {
            System.out.println("Livro reservado: primeiro da fila e " + r.proximaReserva().getMembro().getNome() + ".");
        }
    }

    private static void reservarLivro(Biblioteca biblioteca) throws BibliotecaException {
        System.out.println("--- RESERVA ---");
        String matricula = lerTexto("Matricula do membro: ");
        String isbn = lerTexto("ISBN do livro: ");
        Reserva r = biblioteca.reservarLivro(matricula, isbn, LocalDate.now());
        System.out.println("Reserva registrada: " + r);
        System.out.println("Posicao na fila: " + biblioteca.listarReservas(isbn).size());
    }

    private static void cadastrarLivro(Biblioteca biblioteca) throws BibliotecaException {
        String titulo = lerTexto("Titulo: ");
        String autor = lerTexto("Autor: ");
        String isbn = lerTexto("ISBN: ");
        biblioteca.cadastrarLivro(new Livro(titulo, autor, isbn));
        System.out.println("Livro cadastrado.");
    }

    private static void cadastrarExemplar(Biblioteca biblioteca) throws BibliotecaException {
        String isbn = lerTexto("ISBN do livro: ");
        String patrimonio = lerTexto("Codigo de patrimonio: ");
        System.out.println("Estado: 1-Novo 2-Bom 3-Regular 4-Danificado");
        int estado = lerInteiro("Estado: ");
        if (estado < 1 || estado > EstadoConservacao.values().length) {
            System.out.println("Estado invalido. Use um numero de 1 a 4.");
            return;
        }
        biblioteca.cadastrarExemplar(isbn, patrimonio, EstadoConservacao.values()[estado - 1]);
        System.out.println("Exemplar cadastrado.");
    }

    private static void cadastrarMembro(Biblioteca biblioteca) throws BibliotecaException {
        String nome = lerTexto("Nome: ");
        String matricula = lerTexto("Matricula: ");
        System.out.println("Tipo: 1-Aluno 2-Professor 3-Funcionario");
        int tipo = lerInteiro("Tipo: ");
        Membro membro;
        switch (tipo) {
            case 1 -> membro = new Aluno(nome, matricula);
            case 2 -> membro = new Professor(nome, matricula);
            case 3 -> membro = new Funcionario(nome, matricula);
            default -> {
                System.out.println("Tipo invalido. Use 1, 2 ou 3.");
                return;
            }
        }
        biblioteca.cadastrarMembro(membro);
        System.out.println("Membro cadastrado: " + membro);
    }

    private static void listarEmprestimos(Biblioteca biblioteca) {
        List<Emprestimo> ativos = biblioteca.listarEmprestimosAtivos();
        if (ativos.isEmpty()) {
            System.out.println("Nenhum emprestimo ativo.");
        }
        for (Emprestimo e : ativos) {
            System.out.println("- " + e);
        }
    }

    // --------------------------------------------------------------- entrada

    private static String lerTexto(String mensagem) {
        System.out.print(mensagem);
        return ENTRADA.nextLine().trim();
    }

    private static int lerInteiro(String mensagem) {
        while (true) {
            try {
                return Integer.parseInt(lerTexto(mensagem));
            } catch (NumberFormatException e) {
                System.out.println("Entrada invalida. Digite um numero inteiro.");
            }
        }
    }

    private static LocalDate lerData(String mensagem) {
        while (true) {
            String texto = lerTexto(mensagem);
            if (texto.isEmpty()) {
                return LocalDate.now();
            }
            try {
                return LocalDate.parse(texto, FORMATO_DATA);
            } catch (DateTimeParseException e) {
                System.out.println("Data invalida. Use o formato dd/MM/aaaa.");
            }
        }
    }

    private static String formatarValor(BigDecimal valor) {
        return String.format(Locale.of("pt", "BR"), "R$ %,.2f", valor);
    }

    // ------------------------------------------------------------ dados demo

    private static void carregarDadosDeExemplo(Biblioteca biblioteca) {
        try {
            biblioteca.cadastrarLivro(new Livro("Clean Code", "Robert C. Martin", "9780132350884"));
            biblioteca.cadastrarLivro(new Livro("UML Essencial", "Martin Fowler", "9788577808076"));
            biblioteca.cadastrarLivro(new Livro("Estruturas de Dados", "Nina Edelweiss", "9788582601976"));
            biblioteca.cadastrarExemplar("9780132350884", "PAT-001", EstadoConservacao.BOM);
            biblioteca.cadastrarExemplar("9780132350884", "PAT-002", EstadoConservacao.NOVO);
            biblioteca.cadastrarExemplar("9788577808076", "PAT-003", EstadoConservacao.REGULAR);
            biblioteca.cadastrarExemplar("9788582601976", "PAT-004", EstadoConservacao.BOM);
            biblioteca.cadastrarMembro(new Aluno("Ana Souza", "A001"));
            biblioteca.cadastrarMembro(new Professor("Carlos Lima", "P001"));
            biblioteca.cadastrarMembro(new Funcionario("Marta Dias", "F001"));
        } catch (BibliotecaException e) {
            System.out.println("Falha ao carregar dados de exemplo: " + e.getMessage());
        }
    }
}
