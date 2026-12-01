package aeroporto;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

/**
 * Lê um ficheiro de texto com um registo por linha, campos separados por ';'.
 * Linhas vazias ou iniciadas por '#' são ignoradas. Formatos:
 *   PISTA;id
 *   PORTA;id;terminal
 *   COMPANHIA;nome;codigo
 *   AVIAO;COMERCIAL|CARGA;matricula;modelo;capacidade;codigoCompanhia
 *   VOO;numero;origem;destino;yyyy-MM-ddTHH:mm;matriculaAviao
 *   PASSAGEIRO;numeroVoo;nome;documento
 */
public class LeitorTxt implements LeitorDados {

    @Override
    public void carregar(String ficheiro, Aeroporto aeroporto) throws IOException, AeroportoException {
        GestorVoos gestorVoos = new GestorVoos(aeroporto);
        try (BufferedReader leitor = new BufferedReader(new FileReader(ficheiro))) {
            String linha;
            int numeroLinha = 0;
            while ((linha = leitor.readLine()) != null) {
                numeroLinha++;
                linha = linha.trim();
                if (linha.isEmpty() || linha.startsWith("#")) {
                    continue;
                }
                try {
                    processarLinha(linha.split(";"), aeroporto, gestorVoos);
                } catch (AeroportoException e) {
                    throw new AeroportoException("Linha " + numeroLinha + ": " + e.getMessage());
                } catch (IllegalArgumentException | DateTimeParseException e) {
                    throw new AeroportoException("Linha " + numeroLinha + " inválida: " + e.getMessage());
                }
            }
        }
    }

    private void processarLinha(String[] c, Aeroporto aeroporto, GestorVoos gestorVoos)
            throws AeroportoException {
        for (int i = 0; i < c.length; i++) {
            c[i] = c[i].trim();
        }
        switch (c[0].toUpperCase()) {
            case "PISTA" -> {
                exigirCampos(c, 2);
                aeroporto.adicionarPista(new Pista(c[1]));
            }
            case "PORTA" -> {
                exigirCampos(c, 3);
                aeroporto.adicionarPorta(new PortaEmbarque(c[1], c[2]));
            }
            case "COMPANHIA" -> {
                exigirCampos(c, 3);
                aeroporto.adicionarCompanhia(new CompanhiaAerea(c[1], c[2]));
            }
            case "AVIAO" -> {
                exigirCampos(c, 6);
                aeroporto.adicionarAviao(criarAviao(c, aeroporto));
            }
            case "VOO" -> {
                exigirCampos(c, 6);
                gestorVoos.criarVoo(c[1], c[2], c[3], LocalDateTime.parse(c[4]), c[5]);
            }
            case "PASSAGEIRO" -> {
                exigirCampos(c, 4);
                gestorVoos.registarPassageiro(c[1], new Passageiro(c[2], c[3]));
            }
            default -> throw new AeroportoException("tipo de registo desconhecido: " + c[0]);
        }
    }

    private Aviao criarAviao(String[] c, Aeroporto aeroporto) throws AeroportoException {
        CompanhiaAerea companhia = procurarCompanhia(c[5], aeroporto);
        int capacidade = Integer.parseInt(c[4]);
        return switch (c[1].toUpperCase()) {
            case "COMERCIAL" -> new AviaoComercial(c[2], c[3], capacidade, companhia);
            case "CARGA" -> new AviaoCarga(c[2], c[3], capacidade, companhia);
            default -> throw new AeroportoException("tipo de avião desconhecido: " + c[1]);
        };
    }

    private CompanhiaAerea procurarCompanhia(String codigo, Aeroporto aeroporto) throws NaoEncontradoException {
        for (CompanhiaAerea companhia : aeroporto.getCompanhias()) {
            if (companhia.getCodigo().equalsIgnoreCase(codigo)) {
                return companhia;
            }
        }
        throw new NaoEncontradoException("não foi encontrada a companhia " + codigo + ".");
    }

    private void exigirCampos(String[] campos, int esperado) throws AeroportoException {
        if (campos.length != esperado) {
            throw new AeroportoException("o registo " + campos[0] + " precisa de " + esperado + " campos.");
        }
    }
}