/*
 * Urna Eletronica Simplificada
 * Trabalho AV3 - Programacao Orientada a Objetos.
 */
package urna.servico;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import urna.modelo.Candidato;
import urna.modelo.Cargo;
import urna.modelo.LinhaRelatorio;
import urna.modelo.Partido;
import urna.modelo.RelatorioCargo;
import urna.modelo.TipoVoto;
import urna.modelo.Voto;
import urna.repositorio.RepositorioEleicao;

/**
 * Regras de negocio da eleicao: senha de abertura e encerramento,
 * validacao de candidatos, registro de votos e apuracao.
 */
public class ServicoEleicaoPadrao implements ServicoEleicao {

    public static final String SENHA_MESARIO = "99999";

    private final RepositorioEleicao repositorio;
    private final CadastroCandidato catalogo;
    private boolean votacaoEmAndamento;

    public ServicoEleicaoPadrao(RepositorioEleicao repositorio, CadastroCandidato catalogo) {
        this.repositorio = repositorio;
        this.catalogo = catalogo;
    }

    @Override
    public boolean iniciarVotacao(String senha) {
        if (!SENHA_MESARIO.equals(senha)) {
            return false;
        }
        if (!repositorio.existeCandidato()) {
            repositorio.salvarCandidatos(catalogo.criarCandidatos());
        }
        repositorio.apagarVotos();
        votacaoEmAndamento = true;
        return true;
    }

    @Override
    public boolean finalizarVotacao(String senha) {
        if (!votacaoEmAndamento || !SENHA_MESARIO.equals(senha)) {
            return false;
        }
        votacaoEmAndamento = false;
        return true;
    }

    @Override
    public boolean verificarVotacaoEmAndamento() {
        return votacaoEmAndamento;
    }

    @Override
    public Optional<Candidato> buscarCandidato(Cargo cargo, String numero) {
        return repositorio.buscarCandidato(cargo, numero);
    }

    @Override
    public Optional<Partido> buscarPartido(Cargo cargo, String numeroPartido) {
        for (Candidato candidato : repositorio.listarCandidatos(cargo)) {
            if (candidato.getNumero().startsWith(numeroPartido)) {
                return Optional.of(new Partido(numeroPartido, candidato.getSiglaPartido(),
                        candidato.getNomePartido()));
            }
        }
        return Optional.empty();
    }

    @Override
    public void registrarVotos(List<Voto> votos) {
        if (!votacaoEmAndamento) {
            throw new IllegalStateException("A votacao nao esta em andamento.");
        }
        repositorio.registrarVotos(votos);
    }

    @Override
    public RelatorioCargo gerarRelatorio(Cargo cargo) {
        Map<String, Long> contagem = repositorio.contarVotosPorChave(cargo);
        List<Candidato> candidatos = repositorio.listarCandidatos(cargo);

        long totalVotos = 0;
        for (long quantidade : contagem.values()) {
            totalVotos += quantidade;
        }

        List<LinhaRelatorio> linhas = new ArrayList<>();
        for (Candidato candidato : candidatos) {
            long votos = contagem.getOrDefault(candidato.getNumero(), 0L);
            linhas.add(new LinhaRelatorio(candidato.getNome(), candidato.getNumero(),
                    votos, calcularPercentual(votos, totalVotos)));
        }
        ordenarDoMaisAoMenosVotado(linhas);
        long votosBrancos = contagem.getOrDefault(TipoVoto.BRANCO.name(), 0L);
        long votosNulos = contagem.getOrDefault(TipoVoto.NULO.name(), 0L);
        linhas.add(new LinhaRelatorio("Votos Brancos", null, votosBrancos,
                calcularPercentual(votosBrancos, totalVotos)));
        linhas.add(new LinhaRelatorio("Votos Nulos", null, votosNulos,
                calcularPercentual(votosNulos, totalVotos)));

        return new RelatorioCargo(cargo, linhas, totalVotos);
    }

    @Override
    public List<RelatorioCargo> gerarRelatorios() {
        List<RelatorioCargo> relatorios = new ArrayList<>();
        for (Cargo cargo : Cargo.values()) {
            relatorios.add(gerarRelatorio(cargo));
        }
        return relatorios;
    }

    /**
     * Ordena os candidatos do mais votado para o menos votado. Em caso de
     * empate, mantem a ordem crescente de numero. Brancos e nulos sao
     * acrescentados depois, no fim da lista.
     */
    private void ordenarDoMaisAoMenosVotado(List<LinhaRelatorio> linhas) {
        linhas.sort(Comparator.comparingLong(LinhaRelatorio::getVotos).reversed()
                .thenComparing(LinhaRelatorio::getNumero));
    }

    private double calcularPercentual(long votos, long totalVotos) {
        if (totalVotos == 0) {
            return 0;
        }
        return votos * 100.0 / totalVotos;
    }
}
