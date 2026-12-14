
package gestao;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import excecoes.*;
import modelo.*;

/** Cria, consulta e atualiza os voos do aeroporto. */
public class GestorVoos {

    private final Aeroporto aeroporto;

    public GestorVoos(Aeroporto aeroporto) {
        this.aeroporto = aeroporto;
    }

    /** Cria um voo para um aviao ja registado. */
    public Voo criarVoo(String numero, String origem, String destino,
            LocalDateTime horario, String matriculaAviao)
            throws AeroportoException {

        if (existeVoo(numero)) {
            throw new AeroportoException(
                    "Ja existe um voo com o numero " + numero + ".");
        }

        Aviao aviao = aeroporto.pesquisarAviao(matriculaAviao);

        if (aviao == null) {
            throw new NaoEncontradoException(
                    "Nao foi encontrado o aviao " + matriculaAviao + ".");
        }

        Voo voo = new Voo(numero, origem, destino, horario, aviao);
        aeroporto.adicionarVoo(voo);

        return voo;
    }

    public Voo pesquisar(String numero) throws NaoEncontradoException {
        for (Voo voo : aeroporto.getVoos()) {
            if (voo.getNumero().equalsIgnoreCase(numero)) {
                return voo;
            }
        }

        throw new NaoEncontradoException(
                "Nao foi encontrado o voo " + numero + ".");
    }

    public List<Voo> listar() {
        return aeroporto.getVoos();
    }

    public List<Voo> listarPorEstado(EstadoVoo estado) {
        List<Voo> resultado = new ArrayList<>();

        for (Voo voo : aeroporto.getVoos()) {
            if (voo.getEstado() == estado) {
                resultado.add(voo);
            }
        }

        return resultado;
    }

    public List<Voo> pesquisarPassageiro(String documento) {
        List<Voo> resultado = new ArrayList<>();
        for (Voo voo : aeroporto.getVoos()) {
            for (Passageiro passageiro : voo.getPassageiros()) {
                if (passageiro.getDocumento().equalsIgnoreCase(documento)) {
                    resultado.add(voo);
                    break;
                }
            }
        }
        return resultado;
    }

    public void atualizarEstado(String numero, EstadoVoo estado)
            throws AeroportoException {
        Voo voo = pesquisar(numero);
        voo.setEstado(estado);
        if (estado == EstadoVoo.CANCELADO && voo.getPorta() != null) {
            voo.getPorta().libertar();
            voo.setPorta(null);
        }
    }

    public void atualizarHorario(String numero, LocalDateTime horario)
            throws NaoEncontradoException {
        pesquisar(numero).setHorario(horario);
    }

    /** Regista um passageiro apenas num voo que aceite novos passageiros. */
    public void registarPassageiro(String numeroVoo, Passageiro passageiro)
            throws AeroportoException {

        Voo voo = pesquisar(numeroVoo);

        EstadoVoo estado = voo.getEstado();

        if (estado != EstadoVoo.AGENDADO
                && estado != EstadoVoo.ATRASADO
                && estado != EstadoVoo.ATERRADO) {

            throw new AeroportoException(
                    "Nao e possivel registar passageiros no voo "
                    + numeroVoo + " porque esta no estado " + estado + ".");
        }

        voo.adicionarPassageiro(passageiro);
    }

    private boolean existeVoo(String numero) {
        for (Voo voo : aeroporto.getVoos()) {
            if (voo.getNumero().equalsIgnoreCase(numero)) {
                return true;
            }
        }

        return false;
    }
}
