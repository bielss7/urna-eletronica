
package urna.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Relatorio da apuracao de um cargo: uma linha por candidato, mais brancos e nulos.
 */
public class RelatorioCargo {

    private final Cargo cargo;
    private final List<LinhaRelatorio> linhas;
    private final long totalVotos;

    public RelatorioCargo(Cargo cargo, List<LinhaRelatorio> linhas, long totalVotos) {
        this.cargo = cargo;
        this.linhas = Collections.unmodifiableList(new ArrayList<>(linhas));
        this.totalVotos = totalVotos;
    }

    public Cargo getCargo() {
        return cargo;
    }

    public List<LinhaRelatorio> getLinhas() {
        return linhas;
    }

    public long getTotalVotos() {
        return totalVotos;
    }

    /**
     * Descreve o resultado do cargo: sem votos, empate ou o candidato mais votado.
     */
    public String descreverResultado() {
        LinhaRelatorio maisVotado = null;
        boolean empate = false;
        for (LinhaRelatorio linha : linhas) {
            if (!linha.isCandidato()) {
                continue;
            }
            if (maisVotado == null || linha.getVotos() > maisVotado.getVotos()) {
                maisVotado = linha;
                empate = false;
            } else if (linha.getVotos() == maisVotado.getVotos()) {
                empate = true;
            }
        }
        if (maisVotado == null || maisVotado.getVotos() == 0) {
            return "Nenhum candidato recebeu votos.";
        }
        if (empate) {
            return "Empate entre os candidatos mais votados.";
        }
        return "Mais votado: " + maisVotado.getNome() + " (" + maisVotado.getNumero() + ")";
    }
}
