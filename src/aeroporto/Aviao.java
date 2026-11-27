package aeroporto;

/** Base de todos os aviões registados no aeroporto. Cada tipo define a sua prioridade base. */
public abstract class Aviao {

    private static final int PRIORIDADE_EMERGENCIA = 100;

    private final String matricula;
    private final String modelo;
    private final int capacidade;
    private final CompanhiaAerea companhia;
    private boolean emergencia;

    protected Aviao(String matricula, String modelo, int capacidade, CompanhiaAerea companhia) {
        if (matricula == null || matricula.isBlank() || modelo == null || modelo.isBlank()) {
            throw new IllegalArgumentException("A matrícula e o modelo são obrigatórios.");
        }
        if (capacidade <= 0) {
            throw new IllegalArgumentException("A capacidade deve ser superior a zero.");
        }
        if (companhia == null) {
            throw new IllegalArgumentException("A companhia aérea é obrigatória.");
        }

        this.matricula = matricula;
        this.modelo = modelo;
        this.capacidade = capacidade;
        this.companhia = companhia;
    }

    public String getMatricula() {
        return matricula;
    }

    public String getModelo() {
        return modelo;
    }

    public int getCapacidade() {
        return capacidade;
    }

    public CompanhiaAerea getCompanhia() {
        return companhia;
    }

    public boolean isEmergencia() {
        return emergencia;
    }

    public void declararEmergencia() {
        this.emergencia = true;
    }

    public void terminarEmergencia() {
        this.emergencia = false;
    }

    /** Prioridade normal do tipo de avião (definida pelas subclasses). */
    protected abstract int getPrioridadeBase();

    /** Prioridade efetiva: um avião em emergência passa à frente de todos. */
    public int getPrioridade() {
        return emergencia ? PRIORIDADE_EMERGENCIA : getPrioridadeBase();
    }
}