package aeroporto;

/** Avião de transporte de passageiros. */
public class AviaoComercial extends Aviao {

    public AviaoComercial(String matricula, String modelo, int capacidade, CompanhiaAerea companhia) {
        super(matricula, modelo, capacidade, companhia);
    }

    @Override
    protected int getPrioridadeBase() {
        return 10;
    }
}
