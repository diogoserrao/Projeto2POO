package aeroporto;

/** Representa uma porta de embarque, situada num terminal. */
public class PortaEmbarque extends Recurso {

    private final String terminal;

    public PortaEmbarque(String identificacao, String terminal) {
        super(identificacao);
        if (terminal == null || terminal.isBlank()) {
            throw new IllegalArgumentException("O terminal é obrigatório.");
        }
        this.terminal = terminal;
    }

    public String getTerminal() {
        return terminal;
    }
}
