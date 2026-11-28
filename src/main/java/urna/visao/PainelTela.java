/*
 * Urna Eletronica Simplificada
 * Trabalho AV3 - Programacao Orientada a Objetos.
 */
package urna.visao;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

import javax.swing.JPanel;

import urna.controle.EstadoTela;
import urna.modelo.Candidato;
import urna.modelo.Partido;

/**
 * Tela (display) da urna. Desenha o estado recebido do controlador:
 * numero digitado, dados e foto do candidato, branco, nulo e avisos.
 */
public class PainelTela extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final Color COR_FUNDO = new Color(236, 240, 241);
    private static final Color COR_TEXTO = new Color(33, 37, 41);
    private static final Color COR_ERRO = new Color(183, 28, 28);
    private static final int MARGEM = 28;

    private final transient GeradorImagemCandidato geradorImagem = new GeradorImagemCandidato();
    private transient EstadoTela estado;

    public PainelTela() {
        setPreferredSize(new Dimension(620, 430));
        setBackground(COR_FUNDO);
    }

    public void atualizar(EstadoTela novoEstado) {
        this.estado = novoEstado;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics grafico) {
        super.paintComponent(grafico);
        if (estado == null) {
            return;
        }
        Graphics2D grafico2D = (Graphics2D) grafico.create();
        grafico2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        grafico2D.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        grafico2D.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

        switch (estado.getFase()) {
            case AGUARDANDO_SENHA_INICIAL -> desenharTelaDeSenha(grafico2D, "URNA ELETRÔNICA",
                    "Digite a senha do mesário e aperte CONFIRMA para iniciar a votação.");
            case ENCERRAMENTO -> desenharTelaDeSenha(grafico2D, "ENCERRAR VOTAÇÃO",
                    "Digite a senha do mesário e aperte CONFIRMA. CORRIGE volta à votação.");
            case VOTACAO -> desenharTelaDeVotacao(grafico2D);
            case FIM_DO_VOTO -> desenharTelaDeFim(grafico2D);
            case FINALIZADA -> desenharTelaCentralizada(grafico2D, "VOTAÇÃO ENCERRADA",
                    "O relatório da eleição foi exibido em outra janela.");
        }
        grafico2D.dispose();
    }

    // ------------------------------------------------------------ telas

    private void desenharTelaDeSenha(Graphics2D grafico, String titulo, String instrucao) {
        desenharTexto(grafico, titulo, MARGEM, 70, 30, Font.BOLD, COR_TEXTO);
        desenharTexto(grafico, instrucao, MARGEM, 110, 15, Font.PLAIN, COR_TEXTO);
        desenharCaixasDeDigitos(grafico, MARGEM, 150, true);
        desenharMensagem(grafico);
    }

    private void desenharTelaDeVotacao(Graphics2D grafico) {
        desenharTexto(grafico, "SEU VOTO PARA", MARGEM, 40, 15, Font.PLAIN, COR_TEXTO);
        desenharTexto(grafico, estado.getTituloCargo().toUpperCase(), MARGEM, 90, 40, Font.BOLD, COR_TEXTO);

        if (estado.isVotoBranco()) {
            desenharTexto(grafico, "VOTO EM BRANCO", MARGEM, 190, 38, Font.BOLD, COR_TEXTO);
        } else {
            desenharCaixasDeDigitos(grafico, MARGEM, 130, false);
        }

        if (estado.getCandidato() != null) {
            desenharDadosDoCandidato(grafico, estado.getCandidato());
        } else {
            desenharPartido(grafico);
            if (estado.isNumeroInexistente()) {
                desenharTexto(grafico, "NÚMERO ERRADO", MARGEM, 262, 26, Font.BOLD, COR_ERRO);
                desenharTexto(grafico, "VOTO NULO", MARGEM, 296, 26, Font.BOLD, COR_ERRO);
                desenharTexto(grafico, "Se confirmar, seu voto será considerado nulo.", MARGEM, 322, 14,
                        Font.PLAIN, COR_TEXTO);
            }
        }

        desenharMensagem(grafico);
        desenharRodape(grafico);
    }

    private void desenharTelaDeFim(Graphics2D grafico) {
        desenharTelaCentralizada(grafico, "FIM", "Seu voto foi registrado.");
    }

    private void desenharTelaCentralizada(Graphics2D grafico, String titulo, String subtitulo) {
        desenharTextoCentralizado(grafico, titulo, getHeight() / 2 - 10, 80, Font.BOLD);
        desenharTextoCentralizado(grafico, subtitulo, getHeight() / 2 + 40, 18, Font.PLAIN);
    }

    // --------------------------------------------------------- componentes

    private void desenharCaixasDeDigitos(Graphics2D grafico, int posicaoX, int posicaoY, boolean mascarar) {
        int largura = 46;
        int altura = 56;
        int espaco = 8;
        String digitos = estado.getDigitosDigitados();
        grafico.setStroke(new BasicStroke(2f));
        for (int i = 0; i < estado.getQuantidadeDigitos(); i++) {
            int x = posicaoX + i * (largura + espaco);
            grafico.setColor(Color.WHITE);
            grafico.fillRect(x, posicaoY, largura, altura);
            grafico.setColor(COR_TEXTO);
            grafico.drawRect(x, posicaoY, largura, altura);
            if (i < digitos.length()) {
                String simbolo = mascarar ? "•" : String.valueOf(digitos.charAt(i));
                desenharTextoCentralizadoNaCaixa(grafico, simbolo, x, posicaoY, largura, altura);
            }
        }
    }

    private void desenharDadosDoCandidato(Graphics2D grafico, Candidato candidato) {
        int posicaoY = 235;
        desenharTexto(grafico, "Nome:  " + candidato.getNome(), MARGEM, posicaoY, 20, Font.BOLD, COR_TEXTO);
        desenharTexto(grafico, "Partido:  " + candidato.getSiglaPartido() + " - " + candidato.getNomePartido(),
                MARGEM, posicaoY + 32, 17, Font.PLAIN, COR_TEXTO);

        BufferedImage foto = geradorImagem.obterFoto(candidato);
        int larguraFoto = 130;
        int alturaFoto = 160;
        int posicaoX = getWidth() - larguraFoto - MARGEM;
        grafico.drawImage(foto, posicaoX, 40, larguraFoto, alturaFoto, null);
        grafico.setColor(COR_TEXTO);
        grafico.setStroke(new BasicStroke(2f));
        grafico.drawRect(posicaoX, 40, larguraFoto, alturaFoto);
        desenharTexto(grafico, candidato.getCargo().getDescricao(), posicaoX, 40 + alturaFoto + 20, 13,
                Font.PLAIN, COR_TEXTO);
    }

    /**
     * Depois dos dois primeiros digitos, informa o partido do numero digitado.
     */
    private void desenharPartido(Graphics2D grafico) {
        boolean cargoComNumeroDeCandidato = estado.getQuantidadeDigitos() > Partido.QUANTIDADE_DIGITOS;
        if (!cargoComNumeroDeCandidato || estado.isVotoBranco()
                || estado.getDigitosDigitados().length() < Partido.QUANTIDADE_DIGITOS) {
            return;
        }
        if (estado.getPartido() != null) {
            desenharTexto(grafico, "Partido:  " + estado.getPartido().formatarTexto(), MARGEM, 220, 18,
                    Font.BOLD, COR_TEXTO);
        } else {
            desenharTexto(grafico, "Partido não encontrado", MARGEM, 220, 18, Font.BOLD, COR_ERRO);
        }
    }

    private void desenharMensagem(Graphics2D grafico) {
        if (estado.getMensagem() != null) {
            desenharTexto(grafico, estado.getMensagem(), MARGEM, getHeight() - 85, 16, Font.BOLD, COR_ERRO);
        }
    }

    private void desenharRodape(Graphics2D grafico) {
        grafico.setColor(COR_TEXTO);
        grafico.setStroke(new BasicStroke(1f));
        grafico.drawLine(MARGEM, getHeight() - 62, getWidth() - MARGEM, getHeight() - 62);
        desenharTexto(grafico, "Aperte a tecla:", MARGEM, getHeight() - 40, 13, Font.PLAIN, COR_TEXTO);
        desenharTexto(grafico, "VERDE para CONFIRMAR este voto", MARGEM + 20, getHeight() - 22, 13, Font.BOLD,
                COR_TEXTO);
        desenharTexto(grafico, "LARANJA para REINICIAR este voto", MARGEM + 300, getHeight() - 22, 13, Font.BOLD,
                COR_TEXTO);
    }

    // ---------------------------------------------------------- texto

    private void desenharTexto(Graphics2D grafico, String texto, int posicaoX, int posicaoY, int tamanho,
            int estilo, Color cor) {
        grafico.setFont(new Font(Font.SANS_SERIF, estilo, tamanho));
        grafico.setColor(cor);
        grafico.drawString(texto, posicaoX, posicaoY);
    }

    private void desenharTextoCentralizado(Graphics2D grafico, String texto, int posicaoY, int tamanho,
            int estilo) {
        int tamanhoAjustado = tamanho;
        FontMetrics medidas;
        do {
            grafico.setFont(new Font(Font.SANS_SERIF, estilo, tamanhoAjustado));
            medidas = grafico.getFontMetrics();
            tamanhoAjustado--;
        } while (medidas.stringWidth(texto) > getWidth() - 2 * MARGEM && tamanhoAjustado > 10);
        grafico.setColor(COR_TEXTO);
        grafico.drawString(texto, (getWidth() - medidas.stringWidth(texto)) / 2, posicaoY);
    }

    private void desenharTextoCentralizadoNaCaixa(Graphics2D grafico, String texto, int caixaX, int caixaY,
            int caixaLargura, int caixaAltura) {
        grafico.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 34));
        grafico.setColor(COR_TEXTO);
        FontMetrics medidas = grafico.getFontMetrics();
        int posicaoX = caixaX + (caixaLargura - medidas.stringWidth(texto)) / 2;
        int posicaoY = caixaY + (caixaAltura + medidas.getAscent() - medidas.getDescent()) / 2;
        grafico.drawString(texto, posicaoX, posicaoY);
    }
}
