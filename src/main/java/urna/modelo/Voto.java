
package urna.modelo;

/**
 * Voto de um eleitor para um unico cargo: em candidato, em branco ou nulo.
 * Objeto imutavel, criado pelos metodos de fabrica estaticos.
 */
public class Voto {

    private final Cargo cargo;
    private final TipoVoto tipo;
    private final String numeroCandidato;

    private Voto(Cargo cargo, TipoVoto tipo, String numeroCandidato) {
        this.cargo = cargo;
        this.tipo = tipo;
        this.numeroCandidato = numeroCandidato;
    }

    public static Voto criarVotoCandidato(Cargo cargo, String numeroCandidato) {
        return new Voto(cargo, TipoVoto.CANDIDATO, numeroCandidato);
    }

    public static Voto criarVotoBranco(Cargo cargo) {
        return new Voto(cargo, TipoVoto.BRANCO, null);
    }

    public static Voto criarVotoNulo(Cargo cargo) {
        return new Voto(cargo, TipoVoto.NULO, null);
    }

    public Cargo getCargo() {
        return cargo;
    }

    public TipoVoto getTipo() {
        return tipo;
    }

    public String getNumeroCandidato() {
        return numeroCandidato;
    }

    /**
     * Chave usada na apuracao: o numero do candidato, "BRANCO" ou "NULO".
     */
    public String obterChaveApuracao() {
        if (tipo == TipoVoto.CANDIDATO) {
            return numeroCandidato;
        }
        return tipo.name();
    }
}
