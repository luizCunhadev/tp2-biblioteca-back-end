package biblioteca.dominio;

/** Membro do tipo Aluno. */
public class Aluno extends Membro {

    public Aluno(String nome, String matricula) {
        super(nome, matricula);
    }

    @Override
    public String getTipo() {
        return "Aluno";
    }
}
