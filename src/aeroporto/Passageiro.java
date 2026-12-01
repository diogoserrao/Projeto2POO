package aeroporto;

/** Representa um passageiro, identificado pelo número do seu documento. */
public class Passageiro {

    private final String nome;
    private final String documento;
    private boolean aBordo;

    public Passageiro(String nome, String documento) {
        if (nome == null || nome.isBlank() || documento == null || documento.isBlank()) {
            throw new IllegalArgumentException("O nome e o documento são obrigatórios.");
        }
        this.nome = nome;
        this.documento = documento;
    }

    public String getNome() {
        return nome;
    }

    public String getDocumento() {
        return documento;
    }

    public boolean isABordo() {
        return aBordo;
    }

    public void embarcar() {
        this.aBordo = true;
    }

    public void desembarcar() {
        this.aBordo = false;
    }
}