package aeroporto;

import java.io.IOException;

/** Ponto de entrada: cria o aeroporto, carrega os dados e arranca o menu. */
public class Main {

    public static void main(String[] args) {
        Aeroporto aeroporto = new Aeroporto("Aeroporto da Madeira");

        LeitorDados leitor = new LeitorTxt();
        try {
            leitor.carregar("dados.txt", aeroporto);
            System.out.println("Dados carregados de dados.txt.");
        } catch (IOException e) {
            System.out.println("Não foi possível ler dados.txt: " + e.getMessage());
        } catch (AeroportoException e) {
            System.out.println("Erro nos dados: " + e.getMessage());
        }

        GestorVoos gestorVoos = new GestorVoos(aeroporto);
        GestorPistas gestorPistas = new GestorPistas(aeroporto);
        GestorPortas gestorPortas = new GestorPortas(aeroporto);
        Simulador simulador = new Simulador(gestorVoos, gestorPistas, gestorPortas);

        new Menu(aeroporto, gestorVoos, gestorPistas, gestorPortas, simulador).iniciar();
    }
}