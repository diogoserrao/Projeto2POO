package aeroporto;

/** Lançada quando um avião, voo, pista, porta ou passageiro não existe. */
public class NaoEncontradoException extends AeroportoException {

    public NaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}