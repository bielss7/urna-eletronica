
package urna.visao;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.util.List;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.Timer;

import urna.controle.ControladorUrna;
import urna.controle.EstadoTela;
import urna.controle.FaseUrna;
import urna.controle.VisaoUrna;
import urna.modelo.RelatorioCargo;

/**
 * Janela principal (View do MVC): a urna com tela, teclado e botao de
 * encerramento. Tambem aceita o teclado do computador (0-9, Enter, Backspace, B).
 */
public class JanelaUrna extends JFrame implements VisaoUrna {

    private static final long serialVersionUID = 1L;

    private static final int ATRASO_TELA_FIM_MILISSEGUNDOS = 2500;
    private static final Color COR_CORPO = new Color(207, 211, 214);

    private final PainelTela painelTela = new PainelTela();
    private final JButton botaoEncerrar = new JButton("Encerrar votação");
    private final String descricaoBancoDados;
    private transient ControladorUrna controlador;

    public JanelaUrna(String descricaoBancoDados) {
        super("Urna Eletrônica Simplificada");
        this.descricaoBancoDados = descricaoBancoDados;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(COR_CORPO);
        setLayout(new BorderLayout(16, 16));
        getRootPane().setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
    }

    /**
     * Liga a janela ao controlador e monta o teclado. Deve ser chamado
     * antes de exibir a janela.
     */
    public void vincularControlador(ControladorUrna novoControlador) {
        this.controlador = novoControlador;
        add(criarCabecalho(), BorderLayout.NORTH);
        add(criarMoldura(painelTela), BorderLayout.CENTER);
        add(criarPainelLateral(), BorderLayout.EAST);
        configurarAtalhosDoTeclado();
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(null);
    }

    @Override
    public void exibirTela(EstadoTela estado) {
        painelTela.atualizar(estado);
        botaoEncerrar.setEnabled(estado.getFase() == FaseUrna.VOTACAO);
        if (estado.getFase() == FaseUrna.FIM_DO_VOTO) {
            Timer temporizador = new Timer(ATRASO_TELA_FIM_MILISSEGUNDOS,
                    evento -> controlador.prepararProximoEleitor());
            temporizador.setRepeats(false);
            temporizador.start();
        }
    }

    @Override
    public void exibirRelatorio(String titulo, List<RelatorioCargo> relatorios, boolean mostrarResultado) {
        new JanelaRelatorio(this, titulo, relatorios, mostrarResultado).setVisible(true);
    }

    // ------------------------------------------------------------ montagem

    private JPanel criarCabecalho() {
        JLabel titulo = new JLabel("URNA ELETRÔNICA", SwingConstants.LEFT);
        titulo.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
        JLabel banco = new JLabel("Banco de dados: " + descricaoBancoDados, SwingConstants.RIGHT);
        banco.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));

        JPanel cabecalho = new JPanel(new BorderLayout());
        cabecalho.setOpaque(false);
        cabecalho.add(titulo, BorderLayout.WEST);
        cabecalho.add(banco, BorderLayout.EAST);
        return cabecalho;
    }

    private JPanel criarMoldura(JComponent conteudo) {
        JPanel moldura = new JPanel(new BorderLayout());
        moldura.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 60), 6));
        moldura.add(conteudo, BorderLayout.CENTER);
        return moldura;
    }

    private JPanel criarPainelLateral() {
        botaoEncerrar.setFocusable(false);
        botaoEncerrar.addActionListener(evento -> controlador.solicitarEncerramento());

        JPanel painelLateral = new JPanel(new BorderLayout(0, 14));
        painelLateral.setOpaque(false);
        painelLateral.add(new PainelTeclado(controlador), BorderLayout.CENTER);
        painelLateral.add(botaoEncerrar, BorderLayout.SOUTH);
        painelLateral.setPreferredSize(new java.awt.Dimension(330, 430));
        return painelLateral;
    }

    private void configurarAtalhosDoTeclado() {
        JComponent raiz = getRootPane();
        for (char digito = '0'; digito <= '9'; digito++) {
            final char digitoAtual = digito;
            registrarAtalho(raiz, KeyStroke.getKeyStroke(digito), "digito" + digito,
                    () -> controlador.pressionarDigito(digitoAtual));
        }
        registrarAtalho(raiz, KeyStroke.getKeyStroke("ENTER"), "confirma", controlador::pressionarConfirma);
        registrarAtalho(raiz, KeyStroke.getKeyStroke("BACK_SPACE"), "corrige", controlador::pressionarCorrige);
        registrarAtalho(raiz, KeyStroke.getKeyStroke('b'), "branco", controlador::pressionarBranco);
    }

    private void registrarAtalho(JComponent componente, KeyStroke tecla, String nome, Runnable acao) {
        componente.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(tecla, nome);
        componente.getActionMap().put(nome, new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(java.awt.event.ActionEvent evento) {
                acao.run();
            }
        });
    }
}
