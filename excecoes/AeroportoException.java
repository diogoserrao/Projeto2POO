package excecoes;

/** Base das excecoes de regras de negocio do aeroporto. */
public class AeroportoException extends Exception {

    private static final long serialVersionUID = 1L;

    public AeroportoException(String mensagem) {
        super(mensagem);
    }
}
