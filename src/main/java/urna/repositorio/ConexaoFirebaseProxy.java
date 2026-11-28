/*
 * Urna Eletronica Simplificada
 * Trabalho AV3 - Programacao Orientada a Objetos.
 */
package urna.repositorio;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

import com.google.cloud.firestore.Firestore;

/**
 * Proxy de protecao da conexao com o Firebase (padrao de projeto Proxy).
 * Fica entre a aplicacao e a ConexaoFirebase real e acrescenta seguranca:
 * <ul>
 * <li>valida o arquivo da chave antes de usa-lo (existe, tamanho razoavel e
 * campos obrigatorios de uma chave de conta de servico);</li>
 * <li>abre a conexao somente quando for necessaria e a reutiliza, mantendo
 * uma unica conexao aberta;</li>
 * <li>nunca revela o caminho nem o conteudo da chave nas mensagens de erro;</li>
 * <li>registra os acessos em log sem gravar nenhum dado secreto.</li>
 * </ul>
 */
public class ConexaoFirebaseProxy implements ConexaoBanco {

    private static final Logger REGISTRO = Logger.getLogger(ConexaoFirebaseProxy.class.getName());
    private static final long TAMANHO_MAXIMO_CHAVE_BYTES = 20_000;
    private static final List<String> TRECHOS_OBRIGATORIOS = List.of(
            "\"type\"", "\"service_account\"", "\"project_id\"", "\"private_key\"", "\"client_email\"");
    private static final String MENSAGEM_CHAVE_INVALIDA = "A chave do Firebase é inválida ou está corrompida.";
    private static final String MENSAGEM_FALHA_CONEXAO = "Não foi possível conectar ao Firebase. "
            + "Verifique a chave e a conexão com a internet.";

    private final ConexaoBanco conexaoReal;
    private Firestore conexaoAberta;

    public ConexaoFirebaseProxy(ConexaoBanco conexaoReal) {
        this.conexaoReal = conexaoReal;
    }

    @Override
    public Path obterCaminhoChave() {
        return conexaoReal.obterCaminhoChave();
    }

    @Override
    public boolean existeChave() {
        return conexaoReal.existeChave();
    }

    @Override
    public synchronized Firestore abrirConexao() {
        if (conexaoAberta != null) {
            return conexaoAberta;
        }
        validarChave();
        try {
            conexaoAberta = conexaoReal.abrirConexao();
        } catch (ErroRepositorioException excecao) {
            REGISTRO.warning("Falha ao abrir a conexao com o Firebase.");
            throw new ErroRepositorioException(MENSAGEM_FALHA_CONEXAO, excecao);
        }
        REGISTRO.info("Conexao com o Firebase aberta.");
        return conexaoAberta;
    }

    @Override
    public Optional<Firestore> tentarAbrirConexao() {
        if (!existeChave()) {
            REGISTRO.warning("Chave do Firebase nao encontrada.");
            return Optional.empty();
        }
        return Optional.of(abrirConexao());
    }

    /**
     * Confere se o arquivo parece uma chave de conta de servico do Firebase,
     * sem divulgar o caminho nem o conteudo em caso de erro.
     */
    private void validarChave() {
        Path caminho = conexaoReal.obterCaminhoChave();
        try {
            if (!Files.isRegularFile(caminho) || Files.size(caminho) > TAMANHO_MAXIMO_CHAVE_BYTES) {
                throw new ErroRepositorioException(MENSAGEM_CHAVE_INVALIDA, null);
            }
            String conteudo = Files.readString(caminho, StandardCharsets.UTF_8);
            for (String trecho : TRECHOS_OBRIGATORIOS) {
                if (!conteudo.contains(trecho)) {
                    throw new ErroRepositorioException(MENSAGEM_CHAVE_INVALIDA, null);
                }
            }
        } catch (IOException excecao) {
            throw new ErroRepositorioException(MENSAGEM_CHAVE_INVALIDA, excecao);
        }
    }
}
