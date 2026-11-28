

package urna.modelo;

/**
 * Candidato a um cargo da eleicao. Objeto imutavel.
 */
public class Candidato {

    private final Cargo cargo;
    private final String numero;
    private final String nome;
    private final String siglaPartido;
    private final String nomePartido;

    public Candidato(Cargo cargo, String numero, String nome, String siglaPartido, String nomePartido) {
        if (numero == null || numero.length() != cargo.getQuantidadeDigitos()) {
            throw new IllegalArgumentException("O numero do candidato a " + cargo.getDescricao()
                    + " deve ter " + cargo.getQuantidadeDigitos() + " digitos.");
        }
        this.cargo = cargo;
        this.numero = numero;
        this.nome = nome;
        this.siglaPartido = siglaPartido;
        this.nomePartido = nomePartido;
    }

    public Cargo getCargo() {
        return cargo;
    }

    public String getNumero() {
        return numero;
    }

    public String getNome() {
        return nome;
    }

    public String getSiglaPartido() {
        return siglaPartido;
    }

    public String getNomePartido() {
        return nomePartido;
    }

    @Override
    public String toString() {
        return nome + " (" + numero + ")";
    }
}
