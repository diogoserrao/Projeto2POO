package aeroporto;

/** Lançada ao tentar ocupar uma pista ou porta que já está ocupada. */
public class RecursoOcupadoException extends AeroportoException {

    public RecursoOcupadoException(String mensagem) {
        super(mensagem);
    }
}