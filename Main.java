import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import dados.LeitorDados;
import dados.LeitorTxt;
import excecoes.AeroportoException;
import gestao.Aeroporto;
import gestao.GestorPistas;
import gestao.GestorPortas;
import gestao.GestorVoos;
import gestao.Simulador;
import ui.Menu;

/** Ponto de entrada: cria o aeroporto, carrega os dados e arranca o menu. */
public class Main {

    public static void main(String[] args) {
        Aeroporto aeroporto = new Aeroporto("Aeroporto da Madeira");

        LeitorDados leitor = new LeitorTxt();
        try {
            String ficheiroDados = localizarFicheiroDados();
            leitor.carregar(ficheiroDados, aeroporto);
            System.out.println("Dados carregados de " + ficheiroDados + ".");
        } catch (IOException e) {
            System.out.println("Nao foi possivel ler dados.txt: " + e.getMessage());
        } catch (AeroportoException e) {
            System.out.println("Erro nos dados: " + e.getMessage());
        }

        GestorVoos gestorVoos = new GestorVoos(aeroporto);
        GestorPistas gestorPistas = new GestorPistas(aeroporto);
        GestorPortas gestorPortas = new GestorPortas(aeroporto);
        Simulador simulador = new Simulador(gestorVoos, gestorPistas, gestorPortas);

        new Menu(aeroporto, gestorVoos, gestorPistas, gestorPortas, simulador).iniciar();
    }

    private static String localizarFicheiroDados() throws IOException {
        String[] candidatos = {
            "Dados.txt",
            "dados.txt",
            "src/main/java/aeroporto/Dados.txt",
            "src/main/java/aeroporto/dados.txt"
        };

        for (String candidato : candidatos) {
            Path caminho = Path.of(candidato);
            if (Files.isRegularFile(caminho)) {
                return caminho.toString();
            }
        }

        throw new IOException("Ficheiro Dados.txt nao encontrado. Verifique se esta em src/main/java/aeroporto.");
    }
}
