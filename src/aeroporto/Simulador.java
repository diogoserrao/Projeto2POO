package aeroporto;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/** Simula as operações do aeroporto: aterragem, embarque e descolagem dos voos. */
public class Simulador {

    private final GestorVoos gestorVoos;
    private final GestorPistas gestorPistas;
    private final GestorPortas gestorPortas;

    public Simulador(GestorVoos gestorVoos, GestorPistas gestorPistas, GestorPortas gestorPortas) {
        this.gestorVoos = gestorVoos;
        this.gestorPistas = gestorPistas;
        this.gestorPortas = gestorPortas;
    }

    /** Aterra o voo numa pista livre, liberta a pista, atribui uma porta e desembarca os passageiros. */
    public String aterrar(String numeroVoo) throws AeroportoException {
        Voo voo = gestorVoos.pesquisar(numeroVoo);
        exigirEstado(voo, EstadoVoo.AGENDADO, EstadoVoo.ATRASADO, EstadoVoo.EM_VOO);

        Pista pista = primeiroLivre(gestorPistas.listarLivres(), "pista");
        PortaEmbarque porta = primeiroLivre(gestorPortas.listarLivres(), "porta de embarque");

        gestorPistas.ocupar(pista.getIdentificacao(), voo.getAviao());
        voo.setEstado(EstadoVoo.ATERRADO);
        gestorPistas.libertar(pista.getIdentificacao());

        gestorPortas.ocupar(porta.getIdentificacao(), voo.getAviao());
        voo.setPorta(porta);
        int desembarcados = voo.desembarcarPassageiros();

        return "Voo " + voo.getNumero() + (voo.getAviao().isEmergencia() ? " [EMERGÊNCIA]" : "")
                + " aterrou na pista " + pista.getIdentificacao() + ", porta " + porta.getIdentificacao()
                + " (" + desembarcados + " passageiros desembarcados).";
    }

    /** Embarca os passageiros do voo; o voo tem de estar numa porta. */
    public String embarcar(String numeroVoo) throws AeroportoException {
        Voo voo = gestorVoos.pesquisar(numeroVoo);
        exigirEstado(voo, EstadoVoo.ATERRADO);
        if (voo.getPorta() == null) {
            throw new AeroportoException("O voo " + numeroVoo + " não tem porta atribuída.");
        }
        voo.setEstado(EstadoVoo.EM_EMBARQUE);
        int embarcados = voo.embarcarPassageiros();
        return "Voo " + voo.getNumero() + " em embarque na porta " + voo.getPorta().getIdentificacao()
                + " (" + embarcados + " passageiros).";
    }

    /** Descola o voo numa pista livre e liberta a porta e a pista. */
    public String descolar(String numeroVoo) throws AeroportoException {
        Voo voo = gestorVoos.pesquisar(numeroVoo);
        exigirEstado(voo, EstadoVoo.EM_EMBARQUE);

        Pista pista = primeiroLivre(gestorPistas.listarLivres(), "pista");
        gestorPistas.ocupar(pista.getIdentificacao(), voo.getAviao());
        voo.setEstado(EstadoVoo.EM_VOO);

        gestorPortas.libertar(voo.getPorta().getIdentificacao());
        voo.setPorta(null);
        gestorPistas.libertar(pista.getIdentificacao());
        voo.setEstado(EstadoVoo.CONCLUIDO);

        return "Voo " + voo.getNumero() + " descolou da pista " + pista.getIdentificacao() + " e concluiu.";
    }

    /** Simula todos os voos pendentes, por ordem de prioridade do avião (emergências primeiro) e horário. */
    public List<String> simularTodos() {
        List<Voo> pendentes = new ArrayList<>();
        for (Voo voo : gestorVoos.listar()) {
            if (voo.getEstado() == EstadoVoo.AGENDADO || voo.getEstado() == EstadoVoo.ATRASADO) {
                pendentes.add(voo);
            }
        }
        pendentes.sort(Comparator.comparingInt((Voo v) -> v.getAviao().getPrioridade()).reversed()
                .thenComparing(Voo::getHorario));

        List<String> registo = new ArrayList<>();
        for (Voo voo : pendentes) {
            try {
                registo.add(aterrar(voo.getNumero()));
                registo.add(embarcar(voo.getNumero()));
                registo.add(descolar(voo.getNumero()));
            } catch (AeroportoException e) {
                registo.add("Voo " + voo.getNumero() + " interrompido: " + e.getMessage());
            }
        }
        if (registo.isEmpty()) {
            registo.add("Não há voos pendentes para simular.");
        }
        return registo;
    }

    private void exigirEstado(Voo voo, EstadoVoo... permitidos) throws AeroportoException {
        if (!Arrays.asList(permitidos).contains(voo.getEstado())) {
            throw new AeroportoException("O voo " + voo.getNumero() + " está em estado " + voo.getEstado()
                    + " e não pode fazer esta operação.");
        }
    }

    private <T extends Recurso> T primeiroLivre(List<T> livres, String tipo) throws RecursoOcupadoException {
        if (livres.isEmpty()) {
            throw new RecursoOcupadoException("Não há nenhuma " + tipo + " livre.");
        }
        return livres.get(0);
    }
}