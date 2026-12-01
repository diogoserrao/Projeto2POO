package aeroporto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Representa um voo: dados da viagem, avião, pista/porta atribuídas e estado atual. */
public class Voo {

    private final String numero;
    private final String origem;
    private final String destino;
    private LocalDateTime horario;
    private EstadoVoo estado;
    private final Aviao aviao;
    private Pista pista;
    private PortaEmbarque porta;
    private final List<Passageiro> passageiros;

    public Voo(String numero, String origem, String destino, LocalDateTime horario, Aviao aviao) {
        if (numero == null || numero.isBlank() || origem == null || origem.isBlank()
                || destino == null || destino.isBlank()) {
            throw new IllegalArgumentException("O número, a origem e o destino são obrigatórios.");
        }
        if (horario == null) {
            throw new IllegalArgumentException("O horário é obrigatório.");
        }
        if (aviao == null) {
            throw new IllegalArgumentException("O avião é obrigatório.");
        }

        this.numero = numero;
        this.origem = origem;
        this.destino = destino;
        this.horario = horario;
        this.aviao = aviao;
        this.estado = EstadoVoo.AGENDADO;
        this.passageiros = new ArrayList<>();
    }

    public String getNumero() {
        return numero;
    }

    public String getOrigem() {
        return origem;
    }

    public String getDestino() {
        return destino;
    }

    public LocalDateTime getHorario() {
        return horario;
    }

    public void setHorario(LocalDateTime horario) {
        if (horario == null) {
            throw new IllegalArgumentException("O horário é obrigatório.");
        }
        this.horario = horario;
    }

    public EstadoVoo getEstado() {
        return estado;
    }

    /** Um voo cancelado ou concluído já não pode mudar de estado. */
    public void setEstado(EstadoVoo novoEstado) throws AeroportoException {
        if (novoEstado == null) {
            throw new IllegalArgumentException("O estado é obrigatório.");
        }
        if (estado == EstadoVoo.CANCELADO || estado == EstadoVoo.CONCLUIDO) {
            throw new AeroportoException("O voo " + numero + " já terminou e não pode mudar de estado.");
        }
        this.estado = novoEstado;
    }

    public Aviao getAviao() {
        return aviao;
    }

    public Pista getPista() {
        return pista;
    }

    public void setPista(Pista pista) {
        this.pista = pista;
    }

    public PortaEmbarque getPorta() {
        return porta;
    }

    public void setPorta(PortaEmbarque porta) {
        this.porta = porta;
    }

    public List<Passageiro> getPassageiros() {
        return Collections.unmodifiableList(passageiros);
    }

    /** Associa um passageiro ao voo, respeitando a capacidade do avião e evitando duplicados. */
    public void adicionarPassageiro(Passageiro passageiro) throws AeroportoException {
        if (passageiro == null) {
            throw new IllegalArgumentException("O passageiro é obrigatório.");
        }
        if (passageiros.size() >= aviao.getCapacidade()) {
            throw new AeroportoException("O voo " + numero + " está cheio.");
        }
        for (Passageiro p : passageiros) {
            if (p.getDocumento().equalsIgnoreCase(passageiro.getDocumento())) {
                throw new AeroportoException("O passageiro já está registado no voo " + numero + ".");
            }
        }
        passageiros.add(passageiro);
    }

    /** Embarca todos os passageiros registados e devolve quantos embarcaram. */
    public int embarcarPassageiros() {
        for (Passageiro p : passageiros) {
            p.embarcar();
        }
        return passageiros.size();
    }

    /** Desembarca todos os passageiros registados e devolve quantos desembarcaram. */
    public int desembarcarPassageiros() {
        for (Passageiro p : passageiros) {
            p.desembarcar();
        }
        return passageiros.size();
    }
}