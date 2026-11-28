/*
 * Urna Eletronica Simplificada
 * Trabalho AV3 - Programacao Orientada a Objetos.
 */
package urna.repositorio;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.cloud.FirestoreClient;

/**
 * Abre a conexao com o Cloud Firestore usando a chave de conta de servico
 * do Firebase. O caminho da chave pode ser informado pela variavel de
 * ambiente URNA_FIREBASE_CHAVE; por padrao, procura "serviceAccountKey.json"
 * na pasta onde o programa e executado.
 */
public class ConexaoFirebase implements ConexaoBanco {

    public static final String VARIAVEL_AMBIENTE_CHAVE = "URNA_FIREBASE_CHAVE";
    public static final String ARQUIVO_CHAVE_PADRAO = "serviceAccountKey.json";

    @Override
    public Path obterCaminhoChave() {
        String caminhoInformado = System.getenv(VARIAVEL_AMBIENTE_CHAVE);
        if (caminhoInformado != null && !caminhoInformado.isBlank()) {
            return Paths.get(caminhoInformado);
        }
        return Paths.get(ARQUIVO_CHAVE_PADRAO);
    }

    @Override
    public boolean existeChave() {
        return Files.isRegularFile(obterCaminhoChave());
    }

    /**
     * Abre a conexao com o Firestore.
     *
     * @throws ErroRepositorioException se a chave for invalida ou o Firebase nao inicializar
     */
    @Override
    public Firestore abrirConexao() {
        try (InputStream chave = new FileInputStream(obterCaminhoChave().toFile())) {
            if (FirebaseApp.getApps().isEmpty()) {
                FirebaseOptions opcoes = FirebaseOptions.builder()
                        .setCredentials(GoogleCredentials.fromStream(chave))
                        .build();
                FirebaseApp.initializeApp(opcoes);
            }
            return FirestoreClient.getFirestore();
        } catch (IOException | RuntimeException excecao) {
            throw new ErroRepositorioException("Nao foi possivel conectar ao Firebase: "
                    + excecao.getMessage(), excecao);
        }
    }

    @Override
    public Optional<Firestore> tentarAbrirConexao() {
        if (!existeChave()) {
            return Optional.empty();
        }
        return Optional.of(abrirConexao());
    }
}
