package biblioteca.dominio;

/**
 * Utilitário de validação usado pelos construtores do domínio.
 * Evita repetir as mesmas checagens em cada classe.
 */
final class Validacao {

    private Validacao() {
    }

    static String textoObrigatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("O campo '" + campo + "' e obrigatorio.");
        }
        return valor.trim();
    }

    static <T> T naoNulo(T valor, String campo) {
        if (valor == null) {
            throw new IllegalArgumentException("O campo '" + campo + "' e obrigatorio.");
        }
        return valor;
    }
}
