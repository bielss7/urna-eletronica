
package urna.repositorio;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import urna.modelo.Candidato;
import urna.modelo.Cargo;
import urna.modelo.Voto;

/**
 * Implementacao em memoria do repositorio. Usada nos testes e como
 * alternativa quando a chave do Firebase nao esta configurada.
 */
public class RepositorioMemoria implements RepositorioEleicao {

    private final List<Candidato> candidatos = new ArrayList<>();
    private final List<Voto> votos = new ArrayList<>();

    @Override
    public synchronized boolean existeCandidato() {
        return !candidatos.isEmpty();
    }

    @Override
    public synchronized void salvarCandidatos(List<Candidato> novosCandidatos) {
        candidatos.clear();
        candidatos.addAll(novosCandidatos);
    }

    @Override
    public synchronized List<Candidato> listarCandidatos(Cargo cargo) {
        List<Candidato> resultado = new ArrayList<>();
        for (Candidato candidato : candidatos) {
            if (candidato.getCargo() == cargo) {
                resultado.add(candidato);
            }
        }
        return resultado;
    }

    @Override
    public synchronized Optional<Candidato> buscarCandidato(Cargo cargo, String numero) {
        for (Candidato candidato : candidatos) {
            if (candidato.getCargo() == cargo && candidato.getNumero().equals(numero)) {
                return Optional.of(candidato);
            }
        }
        return Optional.empty();
    }

    @Override
    public synchronized void registrarVotos(List<Voto> novosVotos) {
        votos.addAll(novosVotos);
    }

    @Override
    public synchronized Map<String, Long> contarVotosPorChave(Cargo cargo) {
        Map<String, Long> contagem = new HashMap<>();
        for (Voto voto : votos) {
            if (voto.getCargo() == cargo) {
                contagem.merge(voto.obterChaveApuracao(), 1L, Long::sum);
            }
        }
        return contagem;
    }

    @Override
    public synchronized void apagarVotos() {
        votos.clear();
    }
}
