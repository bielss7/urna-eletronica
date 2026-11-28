/*
 * Urna Eletronica Simplificada
 * Trabalho AV3 - Programacao Orientada a Objetos.
 */
package urna.controle;

import urna.modelo.Candidato;
import urna.modelo.Partido;

/**
 * Retrato imutavel do que a tela da urna deve exibir em um instante.
 * O controlador cria um novo estado a cada tecla pressionada.
 */
public class EstadoTela {

    private final FaseUrna fase;
    private final String tituloCargo;
    private final String digitosDigitados;
    private final int quantidadeDigitos;
    private final Candidato candidato;
    private final Partido partido;
    private final boolean votoBranco;
    private final boolean numeroInexistente;
    private final String mensagem;

    public EstadoTela(FaseUrna fase, String tituloCargo, String digitosDigitados, int quantidadeDigitos,
            Candidato candidato, Partido partido, boolean votoBranco, boolean numeroInexistente,
            String mensagem) {
        this.fase = fase;
        this.tituloCargo = tituloCargo;
        this.digitosDigitados = digitosDigitados;
        this.quantidadeDigitos = quantidadeDigitos;
        this.candidato = candidato;
        this.partido = partido;
        this.votoBranco = votoBranco;
        this.numeroInexistente = numeroInexistente;
        this.mensagem = mensagem;
    }

    public FaseUrna getFase() {
        return fase;
    }

    public String getTituloCargo() {
        return tituloCargo;
    }

    public String getDigitosDigitados() {
        return digitosDigitados;
    }

    public int getQuantidadeDigitos() {
        return quantidadeDigitos;
    }

    public Candidato getCandidato() {
        return candidato;
    }

    public Partido getPartido() {
        return partido;
    }

    public boolean isVotoBranco() {
        return votoBranco;
    }

    public boolean isNumeroInexistente() {
        return numeroInexistente;
    }

    public String getMensagem() {
        return mensagem;
    }
}
