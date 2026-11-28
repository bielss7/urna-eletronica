
package urna.visao;

import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;

import urna.controle.ControladorUrna;

/**
 * Teclado da urna: digitos de 0 a 9 e as teclas BRANCO, CORRIGE e CONFIRMA.
 */
public class PainelTeclado extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final Color COR_TECLA_NUMERICA = new Color(38, 38, 38);
    private static final Color COR_BRANCO = new Color(245, 245, 245);
    private static final Color COR_CORRIGE = new Color(239, 108, 0);
    private static final Color COR_CONFIRMA = new Color(46, 160, 67);

    private final transient ControladorUrna controlador;

    public PainelTeclado(ControladorUrna controlador) {
        this.controlador = controlador;
        setLayout(new GridLayout(5, 3, 8, 8));
        setOpaque(false);
        montarTeclasNumericas();
        montarTeclasDeComando();
    }

    private void montarTeclasNumericas() {
        for (char digito = '1'; digito <= '9'; digito++) {
            add(criarTeclaNumerica(digito));
        }
        add(new JPanel() {
            private static final long serialVersionUID = 1L;
            {
                setOpaque(false);
            }
        });
        add(criarTeclaNumerica('0'));
        add(new JPanel() {
            private static final long serialVersionUID = 1L;
            {
                setOpaque(false);
            }
        });
    }

    private void montarTeclasDeComando() {
        add(criarTecla("BRANCO", COR_BRANCO, Color.BLACK, 12, controlador::pressionarBranco));
        add(criarTecla("CORRIGE", COR_CORRIGE, Color.BLACK, 12, controlador::pressionarCorrige));
        add(criarTecla("CONFIRMA", COR_CONFIRMA, Color.BLACK, 11, controlador::pressionarConfirma));
    }

    private JButton criarTeclaNumerica(char digito) {
        return criarTecla(String.valueOf(digito), COR_TECLA_NUMERICA, Color.WHITE, 22,
                () -> controlador.pressionarDigito(digito));
    }

    private JButton criarTecla(String rotulo, Color corFundo, Color corTexto, int tamanhoFonte, Runnable acao) {
        JButton tecla = new JButton(rotulo);
        tecla.setFont(new Font(Font.SANS_SERIF, Font.BOLD, tamanhoFonte));
        tecla.setBackground(corFundo);
        tecla.setForeground(corTexto);
        tecla.setOpaque(true);
        tecla.setContentAreaFilled(true);
        tecla.setFocusPainted(false);
        tecla.setFocusable(false);
        tecla.setBorder(BorderFactory.createLineBorder(corFundo.darker(), 2));
        tecla.addActionListener(evento -> acao.run());
        return tecla;
    }
}
