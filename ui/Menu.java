package ui;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;
import excecoes.*;
import gestao.*;
import modelo.*;

/** Interface de consola: pede opcoes ao utilizador e delega nos gestores e no simulador. */
public class Menu {

    private final Scanner entrada = new Scanner(System.in);
    private final Aeroporto aeroporto;
    private final GestorVoos gestorVoos;
    private final GestorPistas gestorPistas;
    private final GestorPortas gestorPortas;
    private final Simulador simulador;

    public Menu(Aeroporto aeroporto, GestorVoos gestorVoos, GestorPistas gestorPistas,
            GestorPortas gestorPortas, Simulador simulador) {
        this.aeroporto = aeroporto;
        this.gestorVoos = gestorVoos;
        this.gestorPistas = gestorPistas;
        this.gestorPortas = gestorPortas;
        this.simulador = simulador;
    }

    public void iniciar() {
        int opcao;
        do {
            mostrarOpcoes();
            opcao = lerInteiro("Opcao: ");
            limparTerminal();
            try {
                executar(opcao);
            } catch (AeroportoException e) {
                System.out.println("Erro: " + semAcentos(e.getMessage()));
            } catch (IllegalArgumentException | DateTimeParseException e) {
                System.out.println("Dados invalidos: " + semAcentos(e.getMessage()));
            }
        } while (opcao != 0);
        System.out.println("Ate a proxima!");
    }

    /** Limpa o conteudo anterior do terminal antes de executar a nova opcao. */
    private void limparTerminal() {
        try {
            if (System.console() == null) {
                // Consolas integradas, como a do NetBeans, nao suportam cls/ANSI.
                System.out.print("\n".repeat(50));
                System.out.flush();
                return;
            }
            if (System.getProperty("os.name").toLowerCase().contains("win")) {
                new ProcessBuilder("cmd", "/c", "cls")
                        .inheritIO()
                        .start()
                        .waitFor();
            } else {
                System.out.print("\033[H\033[2J");
                System.out.flush();
            }
        } catch (IOException e) {
            // Alguns ambientes (por exemplo, o Output do NetBeans) nao permitem cls.
            System.out.println("\n".repeat(50));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void mostrarOpcoes() {
        System.out.println("\n===== " + aeroporto.getNome() + " =====");
        System.out.println(" 1 - Listar avioes          11 - Embarcar voo");
        System.out.println(" 2 - Listar voos            12 - Descolar voo");
        System.out.println(" 3 - Consultar voo          13 - Simular todos os voos");
        System.out.println(" 4 - Listar pistas          14 - Registar aviao");
        System.out.println(" 5 - Listar portas          15 - Pesquisar aviao");
        System.out.println(" 6 - Criar voo              16 - Pesquisar passageiro");
        System.out.println(" 7 - Registar passageiro    17 - Terminar emergencia");
        System.out.println(" 8 - Atualizar estado       18 - Atribuir porta a voo");
        System.out.println(" 9 - Declarar emergencia    19 - Atualizar horario de um voo");
        System.out.println("10 - Aterrar voo");
        System.out.println(" 0 - Sair");
    }

    private void executar(int opcao) throws AeroportoException {
        switch (opcao) {
            case 1 -> listarAvioes();
            case 2 -> listarVoos();
            case 3 -> consultarVoo();
            case 4 -> listarRecursos(gestorPistas.listar(), "Pista");
            case 5 -> listarRecursos(gestorPortas.listar(), "Porta");
            case 6 -> criarVoo();
            case 7 -> registarPassageiro();
            case 8 -> atualizarEstado();
            case 9 -> declararEmergencia();
            case 10 -> System.out.println(simulador.aterrar(lerTexto("Numero do voo: ")));
            case 11 -> System.out.println(simulador.embarcar(lerTexto("Numero do voo: ")));
            case 12 -> System.out.println(simulador.descolar(lerTexto("Numero do voo: ")));
            case 13 -> simulador.simularTodos().forEach(System.out::println);
            case 14 -> registarAviao();
            case 15 -> pesquisarAviao();
            case 16 -> pesquisarPassageiro();
            case 17 -> terminarEmergencia();
            case 18 -> atribuirPorta();
            case 19 -> atualizarHorario();
            case 0 -> { }
            default -> System.out.println("Opcao invalida.");
        }
    }

    private void listarAvioes() {
        for (Aviao a : aeroporto.getAvioes()) {
            System.out.println(a.getMatricula() + " | " + a.getModelo() + " | " + a.getCapacidade()
                    + " lugares | " + a.getCompanhia().getNome() + " | prioridade " + a.getPrioridade()
                    + (a.isEmergencia() ? " [EMERGENCIA]" : ""));
        }
    }

    private void registarAviao() throws AeroportoException {
        String tipo = lerTexto("Tipo (COMERCIAL/CARGA): ");
        String matricula = lerTexto("Matricula: ");
        String modelo = lerTexto("Modelo: ");
        int capacidade = lerInteiro("Capacidade: ");
        String codigo = lerTexto("Codigo da companhia: ");
        CompanhiaAerea companhia = aeroporto.pesquisarCompanhia(codigo);
        Aviao aviao = switch (semAcentos(tipo).toUpperCase()) {
            case "COMERCIAL" -> new AviaoComercial(matricula, modelo, capacidade, companhia);
            case "CARGA" -> new AviaoCarga(matricula, modelo, capacidade, companhia);
            default -> throw new IllegalArgumentException("tipo de aviao inexistente.");
        };
        aeroporto.adicionarAviao(aviao);
        System.out.println("Aviao " + matricula + " registado.");
    }

    private void pesquisarAviao() throws NaoEncontradoException {
        String matricula = lerTexto("Matricula: ");
        Aviao aviao = aeroporto.pesquisarAviao(matricula);
        if (aviao == null) {
            throw new NaoEncontradoException("Nao foi encontrado o aviao " + matricula + ".");
        }
        System.out.println(aviao.getMatricula() + " | " + aviao.getModelo() + " | "
                + aviao.getCapacidade() + " lugares | " + aviao.getCompanhia().getCodigo()
                + (aviao.isEmergencia() ? " | em emergencia" : " | sem emergencia"));
    }

    private void pesquisarPassageiro() throws NaoEncontradoException {
        String documento = lerTexto("Documento: ");
        List<Voo> voos = gestorVoos.pesquisarPassageiro(documento);
        if (voos.isEmpty()) {
            throw new NaoEncontradoException("Nao foi encontrado o passageiro " + documento + ".");
        }
        for (Voo voo : voos) {
            for (Passageiro passageiro : voo.getPassageiros()) {
                if (passageiro.getDocumento().equalsIgnoreCase(documento)) {
                    System.out.println(passageiro.getNome() + " | voo " + voo.getNumero()
                            + (passageiro.isABordo() ? " | a bordo" : " | nao esta a bordo"));
                }
            }
        }
    }

    private void terminarEmergencia() throws NaoEncontradoException {
        String matricula = lerTexto("Matricula do aviao: ");
        Aviao aviao = aeroporto.pesquisarAviao(matricula);
        if (aviao == null) {
            throw new NaoEncontradoException("Nao foi encontrado o aviao " + matricula + ".");
        }
        aviao.terminarEmergencia();
        System.out.println("Emergencia terminada para o aviao " + matricula + ".");
    }

    private void atribuirPorta() throws AeroportoException {
        Voo voo = gestorVoos.pesquisar(lerTexto("Numero do voo: "));
        if ((voo.getEstado() != EstadoVoo.AGENDADO
                && voo.getEstado() != EstadoVoo.ATRASADO
                && voo.getEstado() != EstadoVoo.ATERRADO)
                || voo.getPorta() != null) {
            throw new AeroportoException(
                    "O voo tem de estar AGENDADO, ATRASADO ou ATERRADO e sem porta atribuida.");
        }
        String id = lerTexto("Id da porta: ");
        PortaEmbarque porta = gestorPortas.pesquisar(id);
        gestorPortas.ocupar(id, voo.getAviao());
        voo.setPorta(porta);
        System.out.println("Porta " + id + " atribuida ao voo " + voo.getNumero() + ".");
    }

    private void atualizarHorario() throws NaoEncontradoException {
        String numero = lerTexto("Numero do voo: ");
        LocalDate data = LocalDate.parse(lerTexto("Data (yyyy-MM-dd): "));
        LocalTime hora = LocalTime.parse(lerTexto("Hora (HH:mm): "));
        gestorVoos.atualizarHorario(numero, data.atTime(hora));
        System.out.println("Horario atualizado.");
    }

    private void listarVoos() {
        for (Voo v : gestorVoos.listar()) {
            System.out.println(descreverVoo(v));
        }
    }

    private void consultarVoo() throws NaoEncontradoException {
        Voo voo = gestorVoos.pesquisar(lerTexto("Numero do voo: "));
        System.out.println(descreverVoo(voo));
        System.out.println("Passageiros (" + voo.getPassageiros().size() + "/" + voo.getAviao().getCapacidade() + "):");
        for (Passageiro p : voo.getPassageiros()) {
            System.out.println("  - " + p.getNome() + " (" + p.getDocumento() + ")" + (p.isABordo() ? " [a bordo]" : ""));
        }
    }

    private void listarRecursos(List<? extends Recurso> recursos, String tipo) {
        for (Recurso r : recursos) {
            System.out.println(tipo + " " + r.getIdentificacao() + ": "
                    + (r.estaLivre() ? "livre" : "ocupada por " + r.getAviaoAtual().getMatricula()));
        }
    }

    private void criarVoo() throws AeroportoException {
        String numero = lerTexto("Numero do voo: ");
        String origem = lerTexto("Origem: ");
        String destino = lerTexto("Destino: ");
        LocalDate data = LocalDate.parse(lerTexto("Data (yyyy-MM-dd): "));
        LocalTime hora = LocalTime.parse(lerTexto("Hora (HH:mm): "));
        LocalDateTime horario = data.atTime(hora);
        String matricula = lerTexto("Matricula do aviao: ");
        gestorVoos.criarVoo(numero, origem, destino, horario, matricula);
        System.out.println("Voo " + numero + " criado.");
    }

    private void registarPassageiro() throws AeroportoException {
        String voo = lerTexto("Numero do voo: ");
        String nome = lerTexto("Nome: ");
        String documento = lerTexto("Documento: ");
        gestorVoos.registarPassageiro(voo, new Passageiro(nome, documento));
        System.out.println("Passageiro registado.");
    }

    private void atualizarEstado() throws AeroportoException {
        String numero = lerTexto("Numero do voo: ");
        EstadoVoo[] estados = EstadoVoo.values();
        for (int i = 0; i < estados.length; i++) {
            System.out.println("  " + (i + 1) + " - " + estados[i]);
        }
        int escolha = lerInteiro("Novo estado: ");
        if (escolha < 1 || escolha > estados.length) {
            throw new IllegalArgumentException("estado inexistente.");
        }
        gestorVoos.atualizarEstado(numero, estados[escolha - 1]);
        System.out.println("Estado atualizado.");
    }

    private void declararEmergencia() throws NaoEncontradoException {
        String matricula = lerTexto("Matricula do aviao: ");
        Aviao aviao = aeroporto.pesquisarAviao(matricula);
        if (aviao == null) {
            throw new NaoEncontradoException("Nao foi encontrado o aviao " + matricula + ".");
        }
        aviao.declararEmergencia();
        System.out.println("Aviao " + matricula + " em emergencia.");
    }

    private String descreverVoo(Voo v) {
        return v.getNumero() + " | " + v.getOrigem() + " -> " + v.getDestino() + " | " + v.getHorario()
                + " | " + v.getEstado() + " | aviao " + v.getAviao().getMatricula()
                + (v.getPorta() != null ? " | porta " + v.getPorta().getIdentificacao() : "");
    }

    private String lerTexto(String mensagem) {
        System.out.print(mensagem);
        return entrada.nextLine().trim();
    }

    private String semAcentos(String texto) {
        if (texto == null) {
            return null;
        }
        return java.text.Normalizer.normalize(texto, java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .replace('\u00e7', 'c')
                .replace('\u00c7', 'C');
    }

    private int lerInteiro(String mensagem) {
        try {
            return Integer.parseInt(lerTexto(mensagem));
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
