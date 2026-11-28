
package urna.repositorio;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

import com.google.cloud.firestore.CollectionReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.WriteBatch;

import urna.modelo.Candidato;
import urna.modelo.Cargo;
import urna.modelo.Voto;

/**
 * Implementacao do repositorio no Cloud Firestore (Firebase, NoSQL).
 *
 * Colecoes:
 * "candidatos" - um documento por candidato (cargo, numero, nome, partido);
 * "votos" - um documento por voto (cargo, chave de apuracao, instante).
 */
public class RepositorioFirestore implements RepositorioEleicao {

    private static final String COLECAO_CANDIDATOS = "candidatos";
    private static final String COLECAO_VOTOS = "votos";
    private static final int TAMANHO_LOTE_EXCLUSAO = 400;

    private final Firestore firestore;

    public RepositorioFirestore(Firestore firestore) {
        this.firestore = firestore;
    }

    @Override
    public boolean existeCandidato() {
        List<QueryDocumentSnapshot> documentos = executar(
                () -> firestore.collection(COLECAO_CANDIDATOS).limit(1).get().get().getDocuments());
        return !documentos.isEmpty();
    }

    @Override
    public void salvarCandidatos(List<Candidato> candidatos) {
        executar(() -> {
            WriteBatch lote = firestore.batch();
            for (Candidato candidato : candidatos) {
                Map<String, Object> dados = new HashMap<>();
                dados.put("cargo", candidato.getCargo().name());
                dados.put("numero", candidato.getNumero());
                dados.put("nome", candidato.getNome());
                dados.put("siglaPartido", candidato.getSiglaPartido());
                dados.put("nomePartido", candidato.getNomePartido());
                String identificador = candidato.getCargo().name() + "_" + candidato.getNumero();
                lote.set(firestore.collection(COLECAO_CANDIDATOS).document(identificador), dados);
            }
            lote.commit().get();
            return null;
        });
    }

    @Override
    public List<Candidato> listarCandidatos(Cargo cargo) {
        List<QueryDocumentSnapshot> documentos = executar(() -> firestore
                .collection(COLECAO_CANDIDATOS)
                .whereEqualTo("cargo", cargo.name())
                .get().get().getDocuments());
        List<Candidato> candidatos = new ArrayList<>();
        for (DocumentSnapshot documento : documentos) {
            candidatos.add(converterParaCandidato(documento));
        }
        candidatos.sort((primeiro, segundo) -> primeiro.getNumero().compareTo(segundo.getNumero()));
        return candidatos;
    }

    @Override
    public Optional<Candidato> buscarCandidato(Cargo cargo, String numero) {
        DocumentSnapshot documento = executar(() -> firestore
                .collection(COLECAO_CANDIDATOS)
                .document(cargo.name() + "_" + numero)
                .get().get());
        if (!documento.exists()) {
            return Optional.empty();
        }
        return Optional.of(converterParaCandidato(documento));
    }

    @Override
    public void registrarVotos(List<Voto> votos) {
        executar(() -> {
            WriteBatch lote = firestore.batch();
            for (Voto voto : votos) {
                Map<String, Object> dados = new HashMap<>();
                dados.put("cargo", voto.getCargo().name());
                dados.put("chave", voto.obterChaveApuracao());
                dados.put("instante", System.currentTimeMillis());
                lote.create(firestore.collection(COLECAO_VOTOS).document(), dados);
            }
            lote.commit().get();
            return null;
        });
    }

    @Override
    public Map<String, Long> contarVotosPorChave(Cargo cargo) {
        List<QueryDocumentSnapshot> documentos = executar(() -> firestore
                .collection(COLECAO_VOTOS)
                .whereEqualTo("cargo", cargo.name())
                .get().get().getDocuments());
        Map<String, Long> contagem = new HashMap<>();
        for (DocumentSnapshot documento : documentos) {
            contagem.merge(documento.getString("chave"), 1L, Long::sum);
        }
        return contagem;
    }

    @Override
    public void apagarVotos() {
        executar(() -> {
            CollectionReference colecao = firestore.collection(COLECAO_VOTOS);
            List<QueryDocumentSnapshot> documentos = colecao.limit(TAMANHO_LOTE_EXCLUSAO).get().get().getDocuments();
            while (!documentos.isEmpty()) {
                WriteBatch lote = firestore.batch();
                for (QueryDocumentSnapshot documento : documentos) {
                    lote.delete(documento.getReference());
                }
                lote.commit().get();
                documentos = colecao.limit(TAMANHO_LOTE_EXCLUSAO).get().get().getDocuments();
            }
            return null;
        });
    }

    private Candidato converterParaCandidato(DocumentSnapshot documento) {
        return new Candidato(
                Cargo.valueOf(documento.getString("cargo")),
                documento.getString("numero"),
                documento.getString("nome"),
                documento.getString("siglaPartido"),
                documento.getString("nomePartido"));
    }

    /**
     * Executa uma operacao do Firestore convertendo as excecoes verificadas
     * em ErroRepositorioException.
     */
    private <T> T executar(OperacaoFirestore<T> operacao) {
        try {
            return operacao.executar();
        } catch (InterruptedException excecao) {
            Thread.currentThread().interrupt();
            throw new ErroRepositorioException("Operacao interrompida.", excecao);
        } catch (ExecutionException excecao) {
            throw new ErroRepositorioException("Falha ao acessar o Firestore: "
                    + excecao.getMessage(), excecao);
        }
    }

    /**
     * Operacao que acessa o Firestore e pode lancar excecoes verificadas.
     */
    @FunctionalInterface
    private interface OperacaoFirestore<T> {
        T executar() throws InterruptedException, ExecutionException;
    }
}
