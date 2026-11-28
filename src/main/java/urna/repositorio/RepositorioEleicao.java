
package urna.repositorio;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import urna.modelo.Candidato;
import urna.modelo.Cargo;
import urna.modelo.Voto;

/**
 * Contrato de acesso aos dados da eleicao (candidatos e votos).
 * Existem duas implementacoes: Firestore (banco NoSQL) e memoria.
 */
public interface RepositorioEleicao {

    boolean existeCandidato();

    void salvarCandidatos(List<Candidato> candidatos);

    List<Candidato> listarCandidatos(Cargo cargo);

    Optional<Candidato> buscarCandidato(Cargo cargo, String numero);

    /**
     * Grava todos os votos de um eleitor de forma atomica.
     */
    void registrarVotos(List<Voto> votos);

    /**
     * Conta os votos de um cargo agrupados pela chave de apuracao
     * (numero do candidato, "BRANCO" ou "NULO").
     */
    Map<String, Long> contarVotosPorChave(Cargo cargo);

    void apagarVotos();
}
