package gestao;

import modelo.Pista;

import java.util.List;

/** Gere a utilizacao das pistas do aeroporto. */
public class GestorPistas extends GestorRecursos<Pista> {

    private final Aeroporto aeroporto;

    public GestorPistas(Aeroporto aeroporto) {
        this.aeroporto = aeroporto;
    }

    @Override
    protected List<Pista> getRecursos() {
        return aeroporto.getPistas();
    }
}
