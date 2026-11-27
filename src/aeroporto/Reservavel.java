package aeroporto;

/** Contrato de tudo o que pode ser ocupado por um avião (pistas, portas...). */
public interface Reservavel {

    void ocupar(Aviao aviao);

    void libertar();

    boolean estaLivre();
}
