package gestao;

import modelo.PortaEmbarque;

import java.util.List;

/** Gere a disponibilidade das portas de embarque do aeroporto. */
public class GestorPortas extends GestorRecursos<PortaEmbarque> {

    private final Aeroporto aeroporto;

    public GestorPortas(Aeroporto aeroporto) {
        this.aeroporto = aeroporto;
    }

    @Override
    protected List<PortaEmbarque> getRecursos() {
        return aeroporto.getPortas();
    }
}
