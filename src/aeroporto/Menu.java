package aeroporto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/** Interface de consola: pede opções ao utilizador e delega nos gestores e no simulador. */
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
            opcao = lerInteiro("Opção: ");
            try {
                executar(opcao);
            } catch (AeroportoException e) {
                System.out.println("Erro: " + e.getMessage());
            } catch (IllegalArgumentException | DateTimeParseException e) {
                System.out.println("Dados inválidos: " + e.getMessage());
            }
        } while (opcao != 0);
        System.out.println("Até à próxima!");
    }

    private void mostrarOpcoes() {
        System.out.println("\n===== " + aeroporto.getNome() + " =====");
        System.out.println(" 1 - Listar aviões          7 - Registar passageiro");
        System.out.println(" 2 - Listar voos            8 - Atualizar estado de um voo");
        System.out.println(" 3 - Consultar voo          9 - Declarar emergência");
        System.out.println(" 4 - Listar pistas         10 - Aterrar voo");
        System.out.println(" 5 - Listar portas         11 - Embarcar voo");
        System.out.println(" 6 - Criar voo             12 - Descolar voo");
        System.out.println("                           13 - Simular todos os voos");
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
            case 10 -> System.out.println(simulador.aterrar(lerTexto("Número do voo: ")));
            case 11 -> System.out.println(simulador.embarcar(lerTexto("Número do voo: ")));
            case 12 -> System.out.println(simulador.descolar(lerTexto("Número do voo: ")));
            case 13 -> simulador.simularTodos().forEach(System.out::println);
            case 0 -> { }
            default -> System.out.println("Opção inválida.");
        }
    }

    private void listarAvioes() {
        for (Aviao a : aeroporto.getAvioes()) {
            System.out.println(a.getMatricula() + " | " + a.getModelo() + " | " + a.getCapacidade()
                    + " lugares | " + a.getCompanhia().getNome() + " | prioridade " + a.getPrioridade()
                    + (a.isEmergencia() ? " [EMERGÊNCIA]" : ""));
        }
    }

    private void listarVoos() {
        for (Voo v : gestorVoos.listar()) {
            System.out.println(descreverVoo(v));
        }
    }

    private void consultarVoo() throws NaoEncontradoException {
        Voo voo = gestorVoos.pesquisar(lerTexto("Número do voo: "));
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
        String numero = lerTexto("Número do voo: ");
        String origem = lerTexto("Origem: ");
        String destino = lerTexto("Destino: ");
        LocalDate data = LocalDate.parse(lerTexto("Data (yyyy-MM-dd): "));
        LocalTime hora = LocalTime.parse(lerTexto("Hora (HH:mm): "));
        LocalDateTime horario = data.atTime(hora);
        String matricula = lerTexto("Matrícula do avião: ");
        gestorVoos.criarVoo(numero, origem, destino, horario, matricula);
        System.out.println("Voo " + numero + " criado.");
    }

    private void registarPassageiro() throws AeroportoException {
        String voo = lerTexto("Número do voo: ");
        String nome = lerTexto("Nome: ");
        String documento = lerTexto("Documento: ");
        gestorVoos.registarPassageiro(voo, new Passageiro(nome, documento));
        System.out.println("Passageiro registado.");
    }

    private void atualizarEstado() throws AeroportoException {
        String numero = lerTexto("Número do voo: ");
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
        String matricula = lerTexto("Matrícula do avião: ");
        Aviao aviao = aeroporto.pesquisarAviao(matricula);
        if (aviao == null) {
            throw new NaoEncontradoException("Não foi encontrado o avião " + matricula + ".");
        }
        aviao.declararEmergencia();
        System.out.println("Avião " + matricula + " em emergência.");
    }

    private String descreverVoo(Voo v) {
        return v.getNumero() + " | " + v.getOrigem() + " -> " + v.getDestino() + " | " + v.getHorario()
                + " | " + v.getEstado() + " | avião " + v.getAviao().getMatricula()
                + (v.getPorta() != null ? " | porta " + v.getPorta().getIdentificacao() : "");
    }

    private String lerTexto(String mensagem) {
        System.out.print(mensagem);
        return entrada.nextLine().trim();
    }

    private int lerInteiro(String mensagem) {
        try {
            return Integer.parseInt(lerTexto(mensagem));
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}