/*
 * Urna Eletronica Simplificada
 * Trabalho AV3 - Programacao Orientada a Objetos.
 */
package urna.modelo;

/**
 * Partido politico. Os dois primeiros digitos do numero de um candidato
 * identificam o partido. Objeto imutavel.
 */
public class Partido {

    public static final int QUANTIDADE_DIGITOS = 2;

    private final String numero;
    private final String sigla;
    private final String nome;

    public Partido(String numero, String sigla, String nome) {
        this.numero = numero;
        this.sigla = sigla;
        this.nome = nome;
    }

    public String getNumero() {
        return numero;
    }

    public String getSigla() {
        return sigla;
    }

    public String getNome() {
        return nome;
    }

    /**
     * Texto exibido na tela da urna, por exemplo "PEsp - Partido dos Esportes".
     */
    public String formatarTexto() {
        return sigla + " - " + nome;
    }
}
