
package modelo;

import excecoes.AeroportoException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Representa um voo e gere os seus dados e passageiros. */
public class Voo {

    private final String numero;
    private final String origem;
    private final String destino;
    private LocalDateTime horario;
    private EstadoVoo estado;
    private final Aviao aviao;
    private PortaEmbarque porta;
    private final List<Passageiro> passageiros;

    public Voo(String numero, String origem, String destino,
            LocalDateTime horario, Aviao aviao) {

        if (numero == null || numero.isBlank()
                || origem == null || origem.isBlank()
                || destino == null || destino.isBlank()) {
            throw new IllegalArgumentException(
                    "O numero, a origem e o destino sao obrigatorios.");
        }

        if (horario == null) {
            throw new IllegalArgumentException("O horario e obrigatorio.");
        }

        if (aviao == null) {
            throw new IllegalArgumentException("O aviao e obrigatorio.");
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
            throw new IllegalArgumentException(
                    "O horario e obrigatorio.");
        }

        this.horario = horario;
    }

    public EstadoVoo getEstado() {
        return estado;
    }

    /**
     * Altera o estado do voo apenas quando
     * a transicao e permitida.
     */
    public void setEstado(EstadoVoo novoEstado)
            throws AeroportoException {

        if (novoEstado == null) {
            throw new IllegalArgumentException(
                    "O estado e obrigatorio.");
        }

        if (novoEstado == estado) {
            return;
        }

        boolean transicaoValida = switch (estado) {

            case AGENDADO ->
                novoEstado == EstadoVoo.ATRASADO
                || novoEstado == EstadoVoo.ATERRADO
                || novoEstado == EstadoVoo.CANCELADO;

            case ATRASADO ->
                novoEstado == EstadoVoo.AGENDADO
                || novoEstado == EstadoVoo.ATERRADO
                || novoEstado == EstadoVoo.CANCELADO;

            case ATERRADO ->
                novoEstado == EstadoVoo.EM_EMBARQUE
                || novoEstado == EstadoVoo.CANCELADO;

            case EM_EMBARQUE ->
                novoEstado == EstadoVoo.EM_VOO
                || novoEstado == EstadoVoo.CANCELADO;

            case EM_VOO ->
                novoEstado == EstadoVoo.CONCLUIDO;

            case CANCELADO, CONCLUIDO -> false;
        };

        if (!transicaoValida) {
            throw new AeroportoException(
                    "Transicao de estado invalida para o voo "
                    + numero + ": nao e permitido passar de "
                    + estado + " para " + novoEstado + ".");
        }

        this.estado = novoEstado;
    }

    public Aviao getAviao() {
        return aviao;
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

    /** Adiciona um passageiro respeitando a capacidade e evitando duplicados. */
    public void adicionarPassageiro(Passageiro passageiro)
            throws AeroportoException {

        if (passageiro == null) {
            throw new IllegalArgumentException(
                    "O passageiro e obrigatorio.");
        }

        if (passageiros.size() >= aviao.getCapacidade()) {
            throw new AeroportoException(
                    "O voo " + numero + " esta cheio.");
        }

        for (Passageiro p : passageiros) {
            if (p.getDocumento().equalsIgnoreCase(
                    passageiro.getDocumento())) {

                throw new AeroportoException(
                        "O passageiro ja esta registado no voo "
                        + numero + ".");
            }
        }

        passageiros.add(passageiro);
    }

    /** Embarca todos os passageiros registados. */
    public int embarcarPassageiros() {
        for (Passageiro p : passageiros) {
            p.embarcar();
        }

        return passageiros.size();
    }

    /** Desembarca todos os passageiros registados. */
    public int desembarcarPassageiros() {
        for (Passageiro p : passageiros) {
            p.desembarcar();
        }

        return passageiros.size();
    }
}
