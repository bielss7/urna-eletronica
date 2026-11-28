/*
 * Urna Eletronica Simplificada
 * Trabalho AV3 - Programacao Orientada a Objetos.
 */
package urna.controle;

/**
 * Fases pelas quais a urna passa durante o funcionamento.
 */
public enum FaseUrna {
    AGUARDANDO_SENHA_INICIAL,
    VOTACAO,
    ENCERRAMENTO,
    FIM_DO_VOTO,
    FINALIZADA
}
