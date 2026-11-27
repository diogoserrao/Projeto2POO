package aeroporto;

/** Base comum dos recursos do aeroporto que um avião pode ocupar. */
public abstract class Recurso implements Reservavel {

    private final String identificacao;
    private Aviao aviaoAtual;

    protected Recurso(String identificacao) {
        if (identificacao == null || identificacao.isBlank()) {
            throw new IllegalArgumentException("A identificação do recurso é obrigatória.");
        }
        this.identificacao = identificacao;
    }

    public String getIdentificacao() {
        return identificacao;
    }

    public Aviao getAviaoAtual() {
        return aviaoAtual;
    }

    @Override
    public boolean estaLivre() {
        return aviaoAtual == null;
    }

    @Override
    public void ocupar(Aviao aviao) throws RecursoOcupadoException {
        if (aviao == null) {
            throw new IllegalArgumentException("O avião é obrigatório.");
        }
        if (!estaLivre()) {
            throw new RecursoOcupadoException("O recurso " + identificacao + " já está ocupado.");
        }
        aviaoAtual = aviao;
    }

    @Override
    public void libertar() {
        aviaoAtual = null;
    }
}