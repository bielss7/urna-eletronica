/*
 * Urna Eletronica Simplificada
 * Trabalho AV3 - Programacao Orientada a Objetos.
 */
package urna.controle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import urna.modelo.Cargo;
import urna.modelo.RelatorioCargo;
import urna.repositorio.RepositorioMemoria;
import urna.servico.CadastroCandidato;
import urna.servico.ServicoEleicao;
import urna.servico.ServicoEleicaoPadrao;

class ControladorUrnaTeste {

    private ControladorUrna controlador;
    private ServicoEleicao servico;
    private VisaoFalsa visao;

    @BeforeEach
    void prepararUrna() {
        servico = new ServicoEleicaoPadrao(new RepositorioMemoria(), new CadastroCandidato());
        visao = new VisaoFalsa();
        controlador = new ControladorUrna(servico, visao);
        controlador.iniciar();
    }

    @Test
    void deveIniciarVotacaoSomenteComSenhaCorreta() {
        digitar("12345");
        controlador.pressionarConfirma();
        assertEquals(FaseUrna.AGUARDANDO_SENHA_INICIAL, controlador.getFase());
        assertEquals("Senha incorreta.", visao.ultimoEstado.getMensagem());

        iniciarVotacao();
        assertEquals(FaseUrna.VOTACAO, controlador.getFase());
    }

    @Test
    void deveExibirRelatorioInicialZeradoAoIniciar() {
        iniciarVotacao();
        assertEquals(1, visao.relatoriosExibidos.size());
        for (RelatorioCargo relatorio : visao.relatoriosExibidos.get(0)) {
            assertEquals(0, relatorio.getTotalVotos());
            relatorio.getLinhas().forEach(linha -> assertEquals(0, linha.getVotos()));
        }
        assertEquals(17 + 7, visao.relatoriosExibidos.get(0).stream()
                .mapToInt(relatorio -> relatorio.getLinhas().size()).sum());
    }

    @Test
    void deveMostrarCandidatoAoDigitarNumeroCompleto() {
        iniciarVotacao();
        digitar("9100");
        assertNull(visao.ultimoEstado.getCandidato());
        digitar("1");
        assertNotNull(visao.ultimoEstado.getCandidato());
        assertEquals("Golfe", visao.ultimoEstado.getCandidato().getNome());
    }

    @Test
    void deveAvisarNumeroInexistenteEContarVotoNulo() {
        iniciarVotacao();
        digitar("00000");
        assertTrue(visao.ultimoEstado.isNumeroInexistente());
        controlador.pressionarConfirma();
        digitar("00");
        controlador.pressionarConfirma();
        controlador.prepararProximoEleitor();
        encerrarVotacao();
        RelatorioCargo vereador = visao.ultimoRelatorio(Cargo.VEREADOR);
        assertEquals(1, vereador.getLinhas().get(vereador.getLinhas().size() - 1).getVotos());
    }

    @Test
    void deveApagarDigitosAoCorrigir() {
        iniciarVotacao();
        digitar("910");
        controlador.pressionarCorrige();
        assertEquals("", visao.ultimoEstado.getDigitosDigitados());
        digitar("95003");
        assertEquals("Cuca", visao.ultimoEstado.getCandidato().getNome());
    }

    @Test
    void deveRegistrarVotoEmBrancoEIgnorarDigitosDepois() {
        iniciarVotacao();
        controlador.pressionarBranco();
        assertTrue(visao.ultimoEstado.isVotoBranco());
        digitar("1");
        assertEquals("", visao.ultimoEstado.getDigitosDigitados());
    }

    @Test
    void deveNaoConfirmarVotoComNumeroIncompleto() {
        iniciarVotacao();
        digitar("91");
        controlador.pressionarConfirma();
        assertEquals("Vereador", visao.ultimoEstado.getTituloCargo());
        assertNotNull(visao.ultimoEstado.getMensagem());
    }

    @Test
    void deveContarVotosDeDoisEleitoresEGerarPercentuais() {
        iniciarVotacao();
        votar("91001", "91");   // eleitor 1
        votarBrancoNosDois();   // eleitor 2
        votar("91001", "92");   // eleitor 3
        votar("95003", "91");   // eleitor 4
        encerrarVotacao();

        RelatorioCargo vereador = visao.ultimoRelatorio(Cargo.VEREADOR);
        assertEquals(4, vereador.getTotalVotos());
        assertEquals("Golfe (91001): 50% (2 votos)", vereador.getLinhas().get(0).formatarTexto());
        assertEquals("Cuca (95003): 25% (1 voto)", vereador.getLinhas().get(1).formatarTexto());        assertEquals("Votos Brancos: 25% (1 voto)", vereador.getLinhas().get(15).formatarTexto());
        assertEquals("Votos Nulos: 0% (0 votos)", vereador.getLinhas().get(16).formatarTexto());

        RelatorioCargo prefeito = visao.ultimoRelatorio(Cargo.PREFEITO);
        assertEquals("Futebol (91): 50% (2 votos)", prefeito.getLinhas().get(0).formatarTexto());
        assertEquals("Mais votado: Golfe (91001)", vereador.descreverResultado());
    }

    @Test
    void deveVoltarParaVotacaoSeEncerramentoForCancelado() {
        iniciarVotacao();
        controlador.solicitarEncerramento();
        assertEquals(FaseUrna.ENCERRAMENTO, controlador.getFase());
        controlador.pressionarCorrige();
        assertEquals(FaseUrna.VOTACAO, controlador.getFase());
    }

    @Test
    void deveRecusarEncerramentoComSenhaErradaEAceitarComCorreta() {
        iniciarVotacao();
        controlador.solicitarEncerramento();
        digitar("11111");
        controlador.pressionarConfirma();
        assertEquals(FaseUrna.ENCERRAMENTO, controlador.getFase());
        digitar("99999");
        controlador.pressionarConfirma();
        assertEquals(FaseUrna.FINALIZADA, controlador.getFase());
        assertFalse(servico.verificarVotacaoEmAndamento());
    }

    @Test
    void deveBloquearEncerramentoComVotoPelaMetade() {
        iniciarVotacao();
        digitar("91001");
        controlador.pressionarConfirma();   // vereador confirmado, falta prefeito
        controlador.solicitarEncerramento();
        assertEquals(FaseUrna.VOTACAO, controlador.getFase());
    }

    @Test
    void deveInformarOPartidoAoDigitarOsDoisPrimeirosDigitos() {
        iniciarVotacao();
        digitar("9");
        assertNull(visao.ultimoEstado.getPartido());
        digitar("1");
        assertNotNull(visao.ultimoEstado.getPartido());
        assertEquals("PEsp", visao.ultimoEstado.getPartido().getSigla());
        assertEquals("PEsp - Partido dos Esportes", visao.ultimoEstado.getPartido().formatarTexto());
        assertNull(visao.ultimoEstado.getCandidato());
        digitar("001");
        assertNotNull(visao.ultimoEstado.getCandidato());
    }

    @Test
    void deveNaoEncontrarPartidoInexistenteEApagarAoCorrigir() {
        iniciarVotacao();
        digitar("77");
        assertNull(visao.ultimoEstado.getPartido());
        digitar("91");
        controlador.pressionarCorrige();
        digitar("92");
        assertEquals("PMus", visao.ultimoEstado.getPartido().getSigla());
        controlador.pressionarCorrige();
        assertNull(visao.ultimoEstado.getPartido());
    }

    @Test
    void deveOrdenarRelatorioDoMaisVotadoAoMenosVotado() {
        iniciarVotacao();
        votar("95003", "91");
        votar("92001", "92");
        votar("95003", "92");
        votar("95003", "92");
        votar("91001", "92");
        votar("92001", "92");
        encerrarVotacao();

        RelatorioCargo vereador = visao.ultimoRelatorio(Cargo.VEREADOR);
        assertEquals("95003", vereador.getLinhas().get(0).getNumero());
        assertEquals("92001", vereador.getLinhas().get(1).getNumero());
        assertEquals("91001", vereador.getLinhas().get(2).getNumero());
        assertEquals("91002", vereador.getLinhas().get(3).getNumero());
        assertEquals("Votos Brancos", vereador.getLinhas().get(15).getNome());
        assertEquals("Votos Nulos", vereador.getLinhas().get(16).getNome());

        RelatorioCargo prefeito = visao.ultimoRelatorio(Cargo.PREFEITO);
        assertEquals("92", prefeito.getLinhas().get(0).getNumero());
        assertEquals("91", prefeito.getLinhas().get(1).getNumero());
    }

    // ---------------------------------------------------------- auxiliares

    private void iniciarVotacao() {
        digitar("99999");
        controlador.pressionarConfirma();
    }

    private void encerrarVotacao() {
        controlador.solicitarEncerramento();
        digitar("99999");
        controlador.pressionarConfirma();
    }

    private void votar(String numeroVereador, String numeroPrefeito) {
        digitar(numeroVereador);
        controlador.pressionarConfirma();
        digitar(numeroPrefeito);
        controlador.pressionarConfirma();
        assertEquals(FaseUrna.FIM_DO_VOTO, controlador.getFase());
        controlador.prepararProximoEleitor();
    }

    private void votarBrancoNosDois() {
        controlador.pressionarBranco();
        controlador.pressionarConfirma();
        controlador.pressionarBranco();
        controlador.pressionarConfirma();
        controlador.prepararProximoEleitor();
    }

    private void digitar(String digitos) {
        for (char digito : digitos.toCharArray()) {
            controlador.pressionarDigito(digito);
        }
    }

    /** Visao de teste que apenas guarda o que o controlador pediu para exibir. */
    private static class VisaoFalsa implements VisaoUrna {
        private EstadoTela ultimoEstado;
        private final List<List<RelatorioCargo>> relatoriosExibidos = new ArrayList<>();

        @Override
        public void exibirTela(EstadoTela estado) {
            ultimoEstado = estado;
        }

        @Override
        public void exibirRelatorio(String titulo, List<RelatorioCargo> relatorios, boolean mostrarResultado) {
            relatoriosExibidos.add(relatorios);
        }

        private RelatorioCargo ultimoRelatorio(Cargo cargo) {
            List<RelatorioCargo> ultimos = relatoriosExibidos.get(relatoriosExibidos.size() - 1);
            return ultimos.stream().filter(relatorio -> relatorio.getCargo() == cargo).findFirst().orElseThrow();
        }
    }
}
