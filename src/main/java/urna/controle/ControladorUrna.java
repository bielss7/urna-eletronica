
package urna.controle;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import urna.modelo.Candidato;
import urna.modelo.Cargo;
import urna.modelo.Partido;
import urna.modelo.Voto;
import urna.repositorio.ErroRepositorioException;
import urna.servico.ServicoEleicao;

/**
 * Controlador (MVC): recebe as teclas da urna, decide o que fazer e
 * pede a tela que se atualize. Toda regra de eleicao fica no servico.
 */
public class ControladorUrna {

    private static final int QUANTIDADE_DIGITOS_SENHA = 5;

    private final ServicoEleicao servicoEleicao;
    private final VisaoUrna visao;
    private final Cargo[] cargosDaVotacao = Cargo.values();
    private final StringBuilder digitosDigitados = new StringBuilder();
    private final List<Voto> votosPendentes = new ArrayList<>();

    private FaseUrna fase = FaseUrna.AGUARDANDO_SENHA_INICIAL;
    private int indiceCargoAtual;
    private boolean votoBranco;
    private Candidato candidatoEncontrado;
    private Partido partidoEncontrado;
    private String mensagem;

    public ControladorUrna(ServicoEleicao servicoEleicao, VisaoUrna visao) {
        this.servicoEleicao = servicoEleicao;
        this.visao = visao;
    }

    // ---------------------------------------------------------------- teclas

    public void iniciar() {
        atualizarTela();
    }

    public void pressionarDigito(char digito) {
        if (digito < '0' || digito > '9') {
            return;
        }
        switch (fase) {
            case AGUARDANDO_SENHA_INICIAL, ENCERRAMENTO -> digitarSenha(digito);
            case VOTACAO -> digitarNumeroCandidato(digito);
            default -> {
                // Nas demais fases o teclado numerico nao tem efeito.
            }
        }
    }

    public void pressionarBranco() {
        if (fase != FaseUrna.VOTACAO) {
            return;
        }
        if (digitosDigitados.length() > 0) {
            mensagem = "Aperte CORRIGE antes de votar em branco.";
        } else {
            votoBranco = true;
            mensagem = null;
        }
        atualizarTela();
    }

    public void pressionarCorrige() {
        switch (fase) {
            case VOTACAO -> limparVotoAtual();
            case AGUARDANDO_SENHA_INICIAL -> limparDigitos();
            case ENCERRAMENTO -> {
                boolean semDigitos = digitosDigitados.length() == 0;
                limparDigitos();
                if (semDigitos) {
                    fase = FaseUrna.VOTACAO;
                }
            }
            default -> {
                return;
            }
        }
        atualizarTela();
    }

    public void pressionarConfirma() {
        switch (fase) {
            case AGUARDANDO_SENHA_INICIAL -> confirmarSenhaInicial();
            case VOTACAO -> confirmarVoto();
            case ENCERRAMENTO -> confirmarSenhaFinal();
            default -> {
                // Nada a confirmar nas demais fases.
            }
        }
    }

    /**
     * Pede o encerramento da votacao (a senha e solicitada em seguida).
     * So e permitido entre um eleitor e outro.
     */
    public void solicitarEncerramento() {
        if (fase != FaseUrna.VOTACAO) {
            return;
        }
        boolean votoEmAndamento = indiceCargoAtual > 0 || votoBranco || digitosDigitados.length() > 0;
        if (votoEmAndamento) {
            mensagem = "Conclua o voto do eleitor antes de encerrar.";
        } else {
            fase = FaseUrna.ENCERRAMENTO;
            mensagem = null;
        }
        atualizarTela();
    }

    /**
     * Prepara a urna para o proximo eleitor depois da tela "FIM".
     */
    public void prepararProximoEleitor() {
        if (fase != FaseUrna.FIM_DO_VOTO) {
            return;
        }
        reiniciarVotoDoEleitor();
        fase = FaseUrna.VOTACAO;
        atualizarTela();
    }

    public FaseUrna getFase() {
        return fase;
    }

    // --------------------------------------------------------- digitacao

    private void digitarSenha(char digito) {
        if (digitosDigitados.length() < QUANTIDADE_DIGITOS_SENHA) {
            digitosDigitados.append(digito);
        }
        mensagem = null;
        atualizarTela();
    }

    private void digitarNumeroCandidato(char digito) {
        Cargo cargo = cargosDaVotacao[indiceCargoAtual];
        if (votoBranco || digitosDigitados.length() >= cargo.getQuantidadeDigitos()) {
            return;
        }
        digitosDigitados.append(digito);
        mensagem = null;
        if (digitosDigitados.length() == Partido.QUANTIDADE_DIGITOS) {
            partidoEncontrado = servicoEleicao.buscarPartido(cargo, digitosDigitados.toString()).orElse(null);
        }
        if (digitosDigitados.length() == cargo.getQuantidadeDigitos()) {
            Optional<Candidato> candidato = servicoEleicao.buscarCandidato(cargo, digitosDigitados.toString());
            candidatoEncontrado = candidato.orElse(null);
        }
        atualizarTela();
    }

    // ------------------------------------------------------- confirmacao

    private void confirmarSenhaInicial() {
        if (servicoEleicao.iniciarVotacao(digitosDigitados.toString())) {
            fase = FaseUrna.VOTACAO;
            limparDigitos();
            atualizarTela();
            visao.exibirRelatorio("Relatório inicial da eleição", servicoEleicao.gerarRelatorios(), false);
        } else {
            limparDigitos();
            mensagem = "Senha incorreta.";
            atualizarTela();
        }
    }

    private void confirmarSenhaFinal() {
        if (servicoEleicao.finalizarVotacao(digitosDigitados.toString())) {
            fase = FaseUrna.FINALIZADA;
            limparDigitos();
            atualizarTela();
            visao.exibirRelatorio("Relatório final da eleição", servicoEleicao.gerarRelatorios(), true);
        } else {
            limparDigitos();
            mensagem = "Senha incorreta.";
            atualizarTela();
        }
    }

    private void confirmarVoto() {
        Cargo cargo = cargosDaVotacao[indiceCargoAtual];
        Voto votoAtual = criarVotoAtual(cargo);
        if (votoAtual == null) {
            mensagem = "Digite o número completo ou aperte BRANCO.";
            atualizarTela();
            return;
        }

        boolean ultimoCargo = indiceCargoAtual == cargosDaVotacao.length - 1;
        if (!ultimoCargo) {
            votosPendentes.add(votoAtual);
            indiceCargoAtual++;
            limparVotoAtual();
            return;
        }

        List<Voto> votosDoEleitor = new ArrayList<>(votosPendentes);
        votosDoEleitor.add(votoAtual);
        try {
            servicoEleicao.registrarVotos(votosDoEleitor);
        } catch (ErroRepositorioException excecao) {
            mensagem = "Erro ao gravar no banco. Confirme novamente.";
            atualizarTela();
            return;
        }
        reiniciarVotoDoEleitor();
        fase = FaseUrna.FIM_DO_VOTO;
        atualizarTela();
    }

    /**
     * Monta o voto da tela atual: branco, candidato ou nulo (numero inexistente).
     * Retorna null se o eleitor ainda nao completou a digitacao.
     */
    private Voto criarVotoAtual(Cargo cargo) {
        if (votoBranco) {
            return Voto.criarVotoBranco(cargo);
        }
        if (digitosDigitados.length() < cargo.getQuantidadeDigitos()) {
            return null;
        }
        if (candidatoEncontrado == null) {
            return Voto.criarVotoNulo(cargo);
        }
        return Voto.criarVotoCandidato(cargo, candidatoEncontrado.getNumero());
    }

    // ----------------------------------------------------------- estado

    private void limparDigitos() {
        digitosDigitados.setLength(0);
        mensagem = null;
    }

    private void limparVotoAtual() {
        limparDigitos();
        votoBranco = false;
        candidatoEncontrado = null;
        partidoEncontrado = null;
        atualizarTela();
    }

    private void reiniciarVotoDoEleitor() {
        votosPendentes.clear();
        indiceCargoAtual = 0;
        limparDigitos();
        votoBranco = false;
        candidatoEncontrado = null;
        partidoEncontrado = null;
    }

    private void atualizarTela() {
        boolean emVotacao = fase == FaseUrna.VOTACAO;
        Cargo cargo = cargosDaVotacao[Math.min(indiceCargoAtual, cargosDaVotacao.length - 1)];
        int quantidadeDigitos = emVotacao ? cargo.getQuantidadeDigitos() : QUANTIDADE_DIGITOS_SENHA;
        boolean numeroCompleto = emVotacao && digitosDigitados.length() == quantidadeDigitos;
        boolean numeroInexistente = numeroCompleto && candidatoEncontrado == null;

        visao.exibirTela(new EstadoTela(
                fase,
                emVotacao ? cargo.getDescricao() : null,
                digitosDigitados.toString(),
                quantidadeDigitos,
                emVotacao ? candidatoEncontrado : null,
                emVotacao ? partidoEncontrado : null,
                emVotacao && votoBranco,
                numeroInexistente,
                mensagem));
    }
}
