
package urna.repositorio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.google.cloud.firestore.Firestore;

class ConexaoFirebaseProxyTeste {

    private static final String CHAVE_VALIDA = "{\"type\": \"service_account\", \"project_id\": \"urna\","
            + " \"private_key\": \"segredo\", \"client_email\": \"urna@urna.iam\"}";

    @Test
    void deveRecusarChaveInvalidaSemRevelarOCaminho() throws IOException {
        Path chave = criarArquivoDeChave("{\"qualquer\": \"coisa\"}");
        ConexaoFalsa conexaoReal = new ConexaoFalsa(chave);
        ConexaoFirebaseProxy proxy = new ConexaoFirebaseProxy(conexaoReal);

        ErroRepositorioException erro = null;
        try {
            proxy.abrirConexao();
        } catch (ErroRepositorioException excecao) {
            erro = excecao;
        }
        Files.deleteIfExists(chave);

        assertTrue(erro != null);
        assertEquals(0, conexaoReal.vezesAberta);
        assertFalse(erro.getMessage().contains(chave.toString()));
    }

    @Test
    void deveAbrirAConexaoUmaUnicaVezEReutiliza() throws IOException {
        Path chave = criarArquivoDeChave(CHAVE_VALIDA);
        ConexaoFalsa conexaoReal = new ConexaoFalsa(chave);
        ConexaoFirebaseProxy proxy = new ConexaoFirebaseProxy(conexaoReal);

        Firestore primeira = proxy.abrirConexao();
        Firestore segunda = proxy.abrirConexao();
        Files.deleteIfExists(chave);

        assertSame(primeira, segunda);
        assertEquals(1, conexaoReal.vezesAberta);
    }

    @Test
    void deveDevolverVazioQuandoNaoHaChave() {
        Path inexistente = Path.of("chave-que-nao-existe.json");
        ConexaoFirebaseProxy proxy = new ConexaoFirebaseProxy(new ConexaoFalsa(inexistente));
        assertFalse(proxy.existeChave());
        assertFalse(proxy.tentarAbrirConexao().isPresent());
    }

    private Path criarArquivoDeChave(String conteudo) throws IOException {
        Path arquivo = Files.createTempFile("chave-teste", ".json");
        Files.writeString(arquivo, conteudo, StandardCharsets.UTF_8);
        return arquivo;
    }

    /** Conexao de teste: nao acessa o Firebase, apenas conta quantas vezes foi aberta. */
    private static class ConexaoFalsa implements ConexaoBanco {
        private final Path caminho;
        private int vezesAberta;

        ConexaoFalsa(Path caminho) {
            this.caminho = caminho;
        }

        @Override
        public Path obterCaminhoChave() {
            return caminho;
        }

        @Override
        public boolean existeChave() {
            return Files.isRegularFile(caminho);
        }

        @Override
        public Firestore abrirConexao() {
            vezesAberta++;
            return (Firestore) Proxy.newProxyInstance(Firestore.class.getClassLoader(),
                    new Class<?>[] { Firestore.class }, (objeto, metodo, argumentos) -> null);
        }

        @Override
        public Optional<Firestore> tentarAbrirConexao() {
            return existeChave() ? Optional.of(abrirConexao()) : Optional.empty();
        }
    }
}
