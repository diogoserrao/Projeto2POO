
package gestao;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import excecoes.*;
import modelo.*;

/** Simula as operacoes do aeroporto: aterragem, embarque e descolagem dos voos. */
public class Simulador {

    private final GestorVoos gestorVoos;
    private final GestorPistas gestorPistas;
    private final GestorPortas gestorPortas;

    public Simulador(GestorVoos gestorVoos,
            GestorPistas gestorPistas,
            GestorPortas gestorPortas) {

        this.gestorVoos = gestorVoos;
        this.gestorPistas = gestorPistas;
        this.gestorPortas = gestorPortas;
    }

    /** Aterra um voo, liberta a pista e atribui uma porta de embarque. */
    public String aterrar(String numeroVoo) throws AeroportoException {

        Voo voo = gestorVoos.pesquisar(numeroVoo);

        exigirEstado(voo, EstadoVoo.AGENDADO, EstadoVoo.ATRASADO);

        Pista pista = primeiroLivre(
                gestorPistas.listarLivres(), "pista");

        PortaEmbarque porta = voo.getPorta();
        if (porta == null) {
            porta = primeiroLivre(
                    gestorPortas.listarLivres(), "porta de embarque");
        }

        // Ocupar a pista para realizar a aterragem.
        gestorPistas.ocupar(
                pista.getIdentificacao(), voo.getAviao());

        try {
            // Atualizar o estado do voo.
            voo.setEstado(EstadoVoo.ATERRADO);

            // Libertar a pista depois da aterragem.
            gestorPistas.libertar(pista.getIdentificacao());

        } catch (AeroportoException e) {
            gestorPistas.libertar(pista.getIdentificacao());
            throw e;
        }

        // Ocupar e atribuir a porta de embarque.
        if (voo.getPorta() == null) {
            gestorPortas.ocupar(
                    porta.getIdentificacao(), voo.getAviao());
            voo.setPorta(porta);
        }

        // Desembarcar os passageiros que estavam a bordo.
        int desembarcados = voo.desembarcarPassageiros();

        return "Voo " + voo.getNumero()
                + (voo.getAviao().isEmergencia()
                ? " [EMERGENCIA]" : "")
                + " aterrou na pista " + pista.getIdentificacao()
                + ", porta " + porta.getIdentificacao()
                + " (" + desembarcados
                + " passageiros desembarcados).";
    }

    /** Embarca os passageiros de um voo que ja aterrou. */
    public String embarcar(String numeroVoo)
            throws AeroportoException {

        Voo voo = gestorVoos.pesquisar(numeroVoo);

        exigirEstado(voo, EstadoVoo.ATERRADO);

        if (voo.getPorta() == null) {
            throw new AeroportoException(
                    "O voo " + numeroVoo
                    + " nao tem porta atribuida.");
        }

        // Alterar o estado para embarque.
        voo.setEstado(EstadoVoo.EM_EMBARQUE);

        int embarcados = voo.embarcarPassageiros();

        return "Voo " + voo.getNumero()
                + (voo.getAviao().isEmergencia()
                ? " [EMERGENCIA]" : "")
                + " em embarque na porta "
                + voo.getPorta().getIdentificacao()
                + " (" + embarcados + " passageiros).";
    }

    /** Descola o voo e liberta os recursos utilizados. */
    public String descolar(String numeroVoo)
            throws AeroportoException {

        Voo voo = gestorVoos.pesquisar(numeroVoo);

        exigirEstado(voo, EstadoVoo.EM_EMBARQUE);

        if (voo.getPorta() == null) {
            throw new AeroportoException(
                    "O voo " + numeroVoo
                    + " nao tem porta atribuida.");
        }

        Pista pista = primeiroLivre(
                gestorPistas.listarLivres(), "pista");

        // Ocupar a pista para a descolagem.
        gestorPistas.ocupar(
                pista.getIdentificacao(), voo.getAviao());

        try {
            // O voo inicia a descolagem.
            voo.setEstado(EstadoVoo.EM_VOO);

            // Libertar a porta de embarque.
            gestorPortas.libertar(
                    voo.getPorta().getIdentificacao());

            voo.setPorta(null);

            // Concluir a operacao.
            voo.setEstado(EstadoVoo.CONCLUIDO);

        } finally {
            // A pista fica sempre livre apos a operacao.
            gestorPistas.libertar(pista.getIdentificacao());
        }

        return "Voo " + voo.getNumero()
                + (voo.getAviao().isEmergencia()
                ? " [EMERGENCIA]" : "")
                + " descolou da pista "
                + pista.getIdentificacao()
                + " e concluiu.";
    }

    /**
     * Simula todos os voos pendentes.
     * As emergencias tem prioridade, seguindo-se o horario.
     */
    public List<String> simularTodos() {

        List<Voo> pendentes = new ArrayList<>();

        for (Voo voo : gestorVoos.listar()) {

            if (voo.getEstado() == EstadoVoo.AGENDADO
                    || voo.getEstado() == EstadoVoo.ATRASADO) {

                pendentes.add(voo);
            }
        }

        // Prioridade superior para voos de emergencia.
        pendentes.sort(
                Comparator.comparingInt(
                        (Voo v) -> v.getAviao().getPrioridade())
                        .reversed()
                        .thenComparing(Voo::getHorario)
        );

        List<String> registo = new ArrayList<>();

        for (Voo voo : pendentes) {

            try {
                registo.add(aterrar(voo.getNumero()));

                registo.add(embarcar(voo.getNumero()));

                registo.add(descolar(voo.getNumero()));

            } catch (AeroportoException e) {

                registo.add(
                        "Voo " + voo.getNumero()
                        + " interrompido: " + e.getMessage());
            }
        }

        if (registo.isEmpty()) {
            registo.add(
                    "Nao ha voos pendentes para simular.");
        }

        return registo;
    }

    /** Verifica se o voo esta num dos estados permitidos. */
    private void exigirEstado(
            Voo voo, EstadoVoo... permitidos)
            throws AeroportoException {

        if (!Arrays.asList(permitidos)
                .contains(voo.getEstado())) {

            throw new AeroportoException(
                    "O voo " + voo.getNumero()
                    + " esta em estado " + voo.getEstado()
                    + " e nao pode fazer esta operacao.");
        }
    }

    /** Devolve o primeiro recurso livre ou lanca uma excecao. */
    private <T extends Recurso> T primeiroLivre(
            List<T> livres, String tipo)
            throws RecursoOcupadoException {

        if (livres.isEmpty()) {
            throw new RecursoOcupadoException(
                    "Nao ha nenhuma " + tipo + " livre.");
        }

        return livres.get(0);
    }
}
