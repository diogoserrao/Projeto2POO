package gestao;

import excecoes.AeroportoException;
import excecoes.NaoEncontradoException;
import modelo.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Agrega e consulta os elementos base do aeroporto. */
public class Aeroporto {

    private final String nome;
    private final List<Aviao> avioes;
    private final List<Pista> pistas;
    private final List<PortaEmbarque> portas;
    private final List<Voo> voos;
    private final List<CompanhiaAerea> companhias;

    public Aeroporto(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome do aeroporto e obrigatorio.");
        }
        this.nome = nome;
        this.avioes = new ArrayList<>();
        this.pistas = new ArrayList<>();
        this.portas = new ArrayList<>();
        this.voos = new ArrayList<>();
        this.companhias = new ArrayList<>();
    }

    public String getNome() {
        return nome;
    }

    public void adicionarCompanhia(CompanhiaAerea companhia) {
        if (companhia == null) {
            throw new IllegalArgumentException("A companhia aerea e obrigatoria.");
        }
        companhias.add(companhia);
    }

    public CompanhiaAerea pesquisarCompanhia(String codigo) throws NaoEncontradoException {
        for (CompanhiaAerea companhia : companhias) {
            if (companhia.getCodigo().equalsIgnoreCase(codigo)) {
                return companhia;
            }
        }
        throw new NaoEncontradoException("Nao foi encontrada a companhia " + codigo + ".");
    }

    public void adicionarAviao(Aviao aviao) throws AeroportoException {
        if (aviao == null) {
            throw new IllegalArgumentException("O aviao e obrigatorio.");
        }
        if (pesquisarAviao(aviao.getMatricula()) != null) {
            throw new AeroportoException("Ja existe um aviao com essa matricula.");
        }
        avioes.add(aviao);
    }

    public void adicionarPista(Pista pista) {
        if (pista == null) {
            throw new IllegalArgumentException("A pista e obrigatoria.");
        }
        pistas.add(pista);
    }

    public void adicionarPorta(PortaEmbarque porta) {
        if (porta == null) {
            throw new IllegalArgumentException("A porta de embarque e obrigatoria.");
        }
        portas.add(porta);
    }

    public void adicionarVoo(Voo voo) {
        if (voo == null) {
            throw new IllegalArgumentException("O voo e obrigatorio.");
        }
        voos.add(voo);
    }

    public Aviao pesquisarAviao(String matricula) {
        for (Aviao aviao : avioes) {
            if (aviao.getMatricula().equalsIgnoreCase(matricula)) {
                return aviao;
            }
        }
        return null;
    }

    public List<Aviao> getAvioes() {
        return Collections.unmodifiableList(avioes);
    }

    public List<Pista> getPistas() {
        return Collections.unmodifiableList(pistas);
    }

    public List<PortaEmbarque> getPortas() {
        return Collections.unmodifiableList(portas);
    }

    public List<Voo> getVoos() {
        return Collections.unmodifiableList(voos);
    }

    public List<CompanhiaAerea> getCompanhias() {
        return Collections.unmodifiableList(companhias);
    }
}
