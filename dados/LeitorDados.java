package dados;

import java.io.IOException;
import excecoes.AeroportoException;
import gestao.Aeroporto;

/** Contrato para carregar dados iniciais no aeroporto, seja qual for a origem (ficheiro txt, etc.). */
public interface LeitorDados {

    void carregar(String ficheiro, Aeroporto aeroporto) throws IOException, AeroportoException;
}
