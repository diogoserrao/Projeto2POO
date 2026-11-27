package aeroporto;

import java.util.ArrayList;
import java.util.List;

/** Lógica comum de gestão de recursos (pistas, portas): pesquisar, ocupar, libertar e listar. */
public abstract class GestorRecursos<T extends Recurso> {

    /** Cada gestor indica onde estão os recursos que gere. */
    protected abstract List<T> getRecursos();

    public List<T> listar() {
        return getRecursos();
    }

    public List<T> listarLivres() {
        List<T> livres = new ArrayList<>();
        for (T recurso : getRecursos()) {
            if (recurso.estaLivre()) {
                livres.add(recurso);
            }
        }
        return livres;
    }

    public T pesquisar(String identificacao) throws NaoEncontradoException {
        for (T recurso : getRecursos()) {
            if (recurso.getIdentificacao().equalsIgnoreCase(identificacao)) {
                return recurso;
            }
        }
        throw new NaoEncontradoException("Não foi encontrado o recurso " + identificacao + ".");
    }

    /** Ocupa o recurso com o avião; falha se não existir ou já estiver ocupado. */
    public void ocupar(String identificacao, Aviao aviao) throws AeroportoException {
        pesquisar(identificacao).ocupar(aviao);
    }

    public void libertar(String identificacao) throws NaoEncontradoException {
        pesquisar(identificacao).libertar();
    }
}