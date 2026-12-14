package modelo;

import excecoes.RecursoOcupadoException;

/** Contrato de tudo o que pode ser ocupado por um aviao (pistas, portas...). */
public interface Reservavel {

    void ocupar(Aviao aviao) throws RecursoOcupadoException;

    void libertar();

    boolean estaLivre();
}
