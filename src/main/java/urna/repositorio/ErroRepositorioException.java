
package urna.repositorio;

/**
 * Indica uma falha ao acessar o banco de dados.
 */
public class ErroRepositorioException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ErroRepositorioException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
