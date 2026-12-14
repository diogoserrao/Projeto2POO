package excecoes;

/** Lancada quando um aviao, voo, pista, porta ou passageiro nao existe. */
public class NaoEncontradoException extends AeroportoException {

    private static final long serialVersionUID = 1L;

    public NaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
