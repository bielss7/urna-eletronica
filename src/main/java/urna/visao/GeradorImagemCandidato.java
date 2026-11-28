
package urna.visao;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;

import urna.modelo.Candidato;

/**
 * Fornece a foto de cada candidato. Procura o arquivo "/fotos/NUMERO.png"
 * nos recursos do programa; se nao existir, desenha uma imagem padrao com
 * as iniciais do candidato.
 */
public class GeradorImagemCandidato {

    private static final int LARGURA_PADRAO = 120;
    private static final int ALTURA_PADRAO = 150;

    private final Map<String, BufferedImage> fotosCarregadas = new HashMap<>();

    public BufferedImage obterFoto(Candidato candidato) {
        String chave = candidato.getCargo().name() + candidato.getNumero();
        return fotosCarregadas.computeIfAbsent(chave, ignorado -> carregarOuGerarFoto(candidato));
    }

    private BufferedImage carregarOuGerarFoto(Candidato candidato) {
        String caminho = "/fotos/" + candidato.getNumero() + ".png";
        try (InputStream entrada = GeradorImagemCandidato.class.getResourceAsStream(caminho)) {
            if (entrada != null) {
                return ImageIO.read(entrada);
            }
        } catch (IOException excecao) {
            // Se a foto estiver corrompida, usa a imagem padrao abaixo.
        }
        return gerarImagemPadrao(candidato);
    }

    private BufferedImage gerarImagemPadrao(Candidato candidato) {
        BufferedImage imagem = new BufferedImage(LARGURA_PADRAO, ALTURA_PADRAO, BufferedImage.TYPE_INT_RGB);
        Graphics2D grafico = imagem.createGraphics();
        grafico.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        grafico.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        Color corFundo = escolherCorDoPartido(candidato.getSiglaPartido());
        grafico.setColor(corFundo);
        grafico.fillRect(0, 0, LARGURA_PADRAO, ALTURA_PADRAO);

        grafico.setColor(new Color(255, 255, 255, 215));
        grafico.fillOval(35, 25, 50, 50);
        grafico.fillRoundRect(15, 85, 90, 80, 50, 50);

        grafico.setColor(corFundo.darker());
        grafico.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 26));
        String iniciais = candidato.getNome().substring(0, 1).toUpperCase();
        FontMetrics medidas = grafico.getFontMetrics();
        grafico.drawString(iniciais, (LARGURA_PADRAO - medidas.stringWidth(iniciais)) / 2, 112);
        grafico.dispose();
        return imagem;
    }

    private Color escolherCorDoPartido(String siglaPartido) {
        return switch (siglaPartido) {
            case "PEsp" -> new Color(46, 125, 50);
            case "PMus" -> new Color(123, 31, 162);
            case "PProf" -> new Color(21, 101, 192);
            case "PFest" -> new Color(239, 108, 0);
            case "PFolc" -> new Color(0, 121, 107);
            default -> new Color(84, 110, 122);
        };
    }
}
