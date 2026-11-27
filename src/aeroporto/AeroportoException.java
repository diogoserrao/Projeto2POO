package aeroporto;

/** Base das exceções de regras de negócio do aeroporto. */
public class AeroportoException extends Exception {

    public AeroportoException(String mensagem) {
        super(mensagem);
    }
}