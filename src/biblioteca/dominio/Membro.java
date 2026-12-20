package biblioteca.dominio;

/**
 * Membro da biblioteca. Classe abstrata: todo membro é aluno, professor
 * ou funcionário. As subclasses sobrescrevem {@link #getTipo()}.
 */
public abstract class Membro {

    private final String nome;
    private final String matricula;

    protected Membro(String nome, String matricula) {
        this.nome = Validacao.textoObrigatorio(nome, "nome");
        this.matricula = Validacao.textoObrigatorio(matricula, "matricula");
    }

    /** Polimorfismo: cada subclasse informa o seu tipo. */
    public abstract String getTipo();

    /**
     * Prazo de empréstimo em dias. Hoje é igual para todos os tipos (S2);
     * uma subclasse pode sobrescrever se a regra mudar.
     */
    public int getPrazoEmprestimoDias() {
        return RegrasBiblioteca.PRAZO_PADRAO_DIAS;
    }

    public String getNome() {
        return nome;
    }

    public String getMatricula() {
        return matricula;
    }

    @Override
    public String toString() {
        return getTipo() + " " + nome + " (matricula " + matricula + ")";
    }
}
