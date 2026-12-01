package aeroporto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Cria, consulta e atualiza os voos do aeroporto. */
public class GestorVoos {

    private final Aeroporto aeroporto;

    public GestorVoos(Aeroporto aeroporto) {
        this.aeroporto = aeroporto;
    }

    /** Cria um voo para um avião já registado; falha se o número já existir ou o avião não for encontrado. */
    public Voo criarVoo(String numero, String origem, String destino, LocalDateTime horario,
            String matriculaAviao) throws AeroportoException {
        if (existeVoo(numero)) {
            throw new AeroportoException("Já existe um voo com o número " + numero + ".");
        }
        Aviao aviao = aeroporto.pesquisarAviao(matriculaAviao);
        if (aviao == null) {
            throw new NaoEncontradoException("Não foi encontrado o avião " + matriculaAviao + ".");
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
        throw new NaoEncontradoException("Não foi encontrado o voo " + numero + ".");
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

    public void atualizarEstado(String numero, EstadoVoo estado) throws AeroportoException {
        pesquisar(numero).setEstado(estado);
    }

    public void atualizarHorario(String numero, LocalDateTime horario) throws NaoEncontradoException {
        pesquisar(numero).setHorario(horario);
    }

    public void registarPassageiro(String numeroVoo, Passageiro passageiro) throws AeroportoException {
        pesquisar(numeroVoo).adicionarPassageiro(passageiro);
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