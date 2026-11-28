
package urna.visao;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;

import urna.modelo.LinhaRelatorio;
import urna.modelo.RelatorioCargo;

/**
 * Janela com o relatorio da eleicao, separado por cargo, no formato:
 * "Candidato (numero): 54% (563 votos)".
 */
public class JanelaRelatorio extends JDialog {

    private static final long serialVersionUID = 1L;

    public JanelaRelatorio(Frame janelaPai, String titulo, List<RelatorioCargo> relatorios,
            boolean mostrarResultado) {
        super(janelaPai, titulo, true);
        setLayout(new BorderLayout(10, 10));

        JPanel painelCargos = new JPanel(new GridLayout(1, relatorios.size(), 14, 0));
        painelCargos.setBorder(BorderFactory.createEmptyBorder(14, 14, 0, 14));
        for (RelatorioCargo relatorio : relatorios) {
            painelCargos.add(criarPainelCargo(relatorio, mostrarResultado));
        }
        add(new JScrollPane(painelCargos), BorderLayout.CENTER);
        add(criarRodape(), BorderLayout.SOUTH);

        setSize(1150, 700);
        setLocationRelativeTo(janelaPai);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    private JPanel criarPainelCargo(RelatorioCargo relatorio, boolean mostrarResultado) {
        JPanel painel = new JPanel();
        painel.setLayout(new BoxLayout(painel, BoxLayout.Y_AXIS));
        painel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(120, 120, 120)),
                relatorio.getCargo().getDescricao().toUpperCase()));

        for (LinhaRelatorio linha : relatorio.getLinhas()) {
            painel.add(criarLinha(linha));
        }

        JLabel total = new JLabel("Total de votos: " + relatorio.getTotalVotos());
        total.setFont(total.getFont().deriveFont(Font.BOLD, 13f));
        total.setBorder(BorderFactory.createEmptyBorder(10, 6, 2, 6));
        painel.add(total);

        if (mostrarResultado) {
            JLabel resultado = new JLabel(relatorio.descreverResultado());
            resultado.setFont(resultado.getFont().deriveFont(Font.BOLD, 13f));
            resultado.setForeground(new Color(27, 94, 32));
            resultado.setBorder(BorderFactory.createEmptyBorder(2, 6, 6, 6));
            painel.add(resultado);
        }
        return painel;
    }

    private JPanel criarLinha(LinhaRelatorio linha) {
        JPanel painelLinha = new JPanel(new BorderLayout(10, 0));
        painelLinha.setBorder(BorderFactory.createEmptyBorder(3, 6, 3, 6));
        painelLinha.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));

        JLabel texto = new JLabel(linha.formatarTexto());
        texto.setFont(texto.getFont().deriveFont(Font.PLAIN, 13f));
        texto.setPreferredSize(new Dimension(330, 20));
        painelLinha.add(texto, BorderLayout.WEST);

        JProgressBar barra = new JProgressBar(0, 100);
        barra.setValue((int) Math.round(linha.getPercentual()));
        barra.setForeground(linha.isCandidato() ? new Color(25, 118, 210) : new Color(120, 120, 120));
        painelLinha.add(barra, BorderLayout.CENTER);
        return painelLinha;
    }

    private JPanel criarRodape() {
        JButton botaoFechar = new JButton("Fechar");
        botaoFechar.addActionListener(evento -> dispose());
        JPanel rodape = new JPanel();
        rodape.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        rodape.add(botaoFechar);
        return rodape;
    }
}
