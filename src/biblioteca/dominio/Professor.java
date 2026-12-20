package biblioteca.dominio;

/** Membro do tipo Professor. */
public class Professor extends Membro {

    public Professor(String nome, String matricula) {
        super(nome, matricula);
    }

    @Override
    public String getTipo() {
        return "Professor";
    }
}
