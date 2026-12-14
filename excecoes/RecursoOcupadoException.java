package excecoes;

/** Lancada ao tentar ocupar uma pista ou porta que ja esta ocupada. */
public class RecursoOcupadoException extends AeroportoException {

    private static final long serialVersionUID = 1L;

    public RecursoOcupadoException(String mensagem) {
        super(mensagem);
    }
}
