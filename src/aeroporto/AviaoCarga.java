package aeroporto;

/** Avião de transporte de carga. */
public class AviaoCarga extends Aviao {

    public AviaoCarga(String matricula, String modelo, int capacidade, CompanhiaAerea companhia) {
        super(matricula, modelo, capacidade, companhia);
    }

    @Override
    protected int getPrioridadeBase() {
        return 5;
    }
}