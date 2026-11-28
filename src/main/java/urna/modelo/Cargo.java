
package urna.modelo;

/**
 * Cargo disputado na eleicao. Cada cargo define quantos digitos o eleitor
 * precisa digitar para escolher um candidato.
 */
public enum Cargo {
    VEREADOR("Vereador", 5),
    PREFEITO("Prefeito", 2);

    private final String descricao;
    private final int quantidadeDigitos;

    Cargo(String descricao, int quantidadeDigitos) {
        this.descricao = descricao;
        this.quantidadeDigitos = quantidadeDigitos;
    }

    public String getDescricao() {
        return descricao;
    }

    public int getQuantidadeDigitos() {
        return quantidadeDigitos;
    }
}
