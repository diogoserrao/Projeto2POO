package modelo;

import excecoes.*;

/** Base comum dos recursos do aeroporto que um aviao pode ocupar. */
public abstract class Recurso implements Reservavel {

    private final String identificacao;
    private Aviao aviaoAtual;

    protected Recurso(String identificacao) {
        if (identificacao == null || identificacao.isBlank()) {
            throw new IllegalArgumentException("A identificacao do recurso e obrigatoria.");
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
            throw new IllegalArgumentException("O aviao e obrigatorio.");
        }
        if (!estaLivre()) {
            throw new RecursoOcupadoException("O recurso " + identificacao + " ja esta ocupado.");
        }
        aviaoAtual = aviao;
    }

    @Override
    public void libertar() {
        aviaoAtual = null;
    }
}
