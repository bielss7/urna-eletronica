
package urna.modelo;

/**
 * Uma linha do relatorio da eleicao: um candidato, os votos brancos ou os
 * votos nulos, com a quantidade de votos e o percentual sobre o total do cargo.
 */
public class LinhaRelatorio {

    private final String nome;
    private final String numero;
    private final long votos;
    private final double percentual;

    /**
     * @param nome       nome do candidato ou rotulo ("Votos Brancos", "Votos Nulos")
     * @param numero     numero do candidato, ou null para brancos e nulos
     * @param votos      quantidade de votos
     * @param percentual percentual (0 a 100) sobre o total de votos do cargo
     */
    public LinhaRelatorio(String nome, String numero, long votos, double percentual) {
        this.nome = nome;
        this.numero = numero;
        this.votos = votos;
        this.percentual = percentual;
    }

    public String getNome() {
        return nome;
    }

    public String getNumero() {
        return numero;
    }

    public long getVotos() {
        return votos;
    }

    public double getPercentual() {
        return percentual;
    }

    public boolean isCandidato() {
        return numero != null;
    }

    /**
     * Parte do texto que vem depois do nome, no formato do enunciado:
     * " (65358): 54% (563 votos)" ou ": 2% (12 votos)".
     */
    public String formatarDetalhe() {
        String identificacao = isCandidato() ? " (" + numero + ")" : "";
        String palavraVoto = votos == 1 ? "voto" : "votos";
        return identificacao + ": " + Math.round(percentual) + "% (" + votos + " " + palavraVoto + ")";
    }

    public String formatarTexto() {
        return nome + formatarDetalhe();
    }
}
