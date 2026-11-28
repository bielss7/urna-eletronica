/*
 * Urna Eletronica Simplificada
 * Trabalho AV3 - Programacao Orientada a Objetos.
 */
package urna.repositorio;

import java.nio.file.Path;
import java.util.Optional;

import com.google.cloud.firestore.Firestore;

/**
 * Contrato de acesso a conexao com o banco de dados. A conexao real
 * (ConexaoFirebase) e o seu proxy (ConexaoFirebaseProxy) cumprem o mesmo
 * contrato, entao quem usa a conexao nao precisa saber qual dos dois recebeu.
 */
public interface ConexaoBanco {

    Path obterCaminhoChave();

    boolean existeChave();

    /**
     * Abre a conexao com o banco.
     *
     * @throws ErroRepositorioException se a chave for invalida ou a conexao falhar
     */
    Firestore abrirConexao();

    /**
     * Abre a conexao se a chave existir; caso contrario devolve vazio.
     */
    Optional<Firestore> tentarAbrirConexao();
}
