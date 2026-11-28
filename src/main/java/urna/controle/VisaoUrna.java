
package urna.controle;

import java.util.List;

import urna.modelo.RelatorioCargo;

/**
 * Contrato que a interface grafica cumpre para ser comandada pelo controlador.
 * Assim o controlador nao depende de Swing e pode ser testado sozinho.
 */
public interface VisaoUrna {

    void exibirTela(EstadoTela estado);

    /**
     * Mostra o relatorio da eleicao em uma nova janela.
     *
     * @param titulo             titulo da janela
     * @param relatorios         um relatorio por cargo
     * @param mostrarResultado   true para destacar o mais votado (relatorio final)
     */
    void exibirRelatorio(String titulo, List<RelatorioCargo> relatorios, boolean mostrarResultado);
}
