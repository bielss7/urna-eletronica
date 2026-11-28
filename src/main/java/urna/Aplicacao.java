/*
 * Urna Eletronica Simplificada
 * Trabalho AV3 - Programacao Orientada a Objetos.
 */
package urna;

import java.util.Optional;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import com.google.cloud.firestore.Firestore;

import urna.controle.ControladorUrna;
import urna.repositorio.ConexaoBanco;
import urna.repositorio.ConexaoFirebase;
import urna.repositorio.ConexaoFirebaseProxy;
import urna.repositorio.ErroRepositorioException;
import urna.repositorio.RepositorioEleicao;
import urna.repositorio.RepositorioFirestore;
import urna.repositorio.RepositorioMemoria;
import urna.servico.CadastroCandidato;
import urna.servico.ServicoEleicao;
import urna.servico.ServicoEleicaoPadrao;
import urna.visao.JanelaUrna;

/**
 * Ponto de entrada: monta as camadas (repositorio, servico, controlador e
 * janela) e abre a urna. A conexao com o Firebase passa por um proxy de
 * protecao (ConexaoFirebaseProxy). Usa o Firestore quando a chave do Firebase existe;
 * caso contrario, avisa e usa o armazenamento em memoria.
 */
public class Aplicacao {

    public static void main(String[] argumentos) {
        SwingUtilities.invokeLater(Aplicacao::abrirUrna);
    }

    private static void abrirUrna() {
        definirAparenciaPadrao();

        String descricaoBanco;
        RepositorioEleicao repositorio;
        ConexaoBanco conexao = new ConexaoFirebaseProxy(new ConexaoFirebase());
        try {
            Optional<Firestore> firestore = conexao.tentarAbrirConexao();
            if (firestore.isPresent()) {
                repositorio = new RepositorioFirestore(firestore.get());
                descricaoBanco = "Firebase Firestore";
            } else {
                repositorio = new RepositorioMemoria();
                descricaoBanco = "memória local (chave do Firebase não encontrada)";
                JOptionPane.showMessageDialog(null,
                        "Arquivo " + ConexaoFirebase.ARQUIVO_CHAVE_PADRAO + " não encontrado.\n"
                                + "A urna vai funcionar apenas em memória; os votos não serão salvos no Firebase.",
                        "Firebase não configurado", JOptionPane.WARNING_MESSAGE);
            }
        } catch (ErroRepositorioException excecao) {
            repositorio = new RepositorioMemoria();
            descricaoBanco = "memória local (falha ao conectar no Firebase)";
            JOptionPane.showMessageDialog(null, excecao.getMessage(),
                    "Falha ao conectar no Firebase", JOptionPane.ERROR_MESSAGE);
        }

        ServicoEleicao servicoEleicao = new ServicoEleicaoPadrao(repositorio, new CadastroCandidato());
        JanelaUrna janela = new JanelaUrna(descricaoBanco);
        ControladorUrna controlador = new ControladorUrna(servicoEleicao, janela);
        janela.vincularControlador(controlador);
        janela.setVisible(true);
        controlador.iniciar();
    }

    private static void definirAparenciaPadrao() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException excecao) {
            // Mantem a aparencia padrao do sistema se nao for possivel trocar.
        }
    }
}
