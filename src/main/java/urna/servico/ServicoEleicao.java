/*
 * Urna Eletronica Simplificada
 * Trabalho AV3 - Programacao Orientada a Objetos.
 */
package urna.servico;

import java.util.List;
import java.util.Optional;

import urna.modelo.Candidato;
import urna.modelo.Cargo;
import urna.modelo.Partido;
import urna.modelo.RelatorioCargo;
import urna.modelo.Voto;

/**
 * Interface uniforme da camada de negocio. A camada de apresentacao
 * (controlador e telas) acessa a eleicao somente por este contrato.
 */
public interface ServicoEleicao {

    /**
     * Inicia a votacao se a senha estiver correta. Zera os votos anteriores.
     *
     * @return true se a senha estava correta e a votacao foi iniciada
     */
    boolean iniciarVotacao(String senha);

    /**
     * Finaliza a votacao se ela estiver em andamento e a senha estiver correta.
     *
     * @return true se a votacao foi finalizada
     */
    boolean finalizarVotacao(String senha);

    boolean verificarVotacaoEmAndamento();

    Optional<Candidato> buscarCandidato(Cargo cargo, String numero);

    /**
     * Procura o partido pelos dois primeiros digitos do numero.
     *
     * @return o partido, ou vazio se nenhum candidato do cargo usa esse prefixo
     */
    Optional<Partido> buscarPartido(Cargo cargo, String numeroPartido);

    void registrarVotos(List<Voto> votos);

    RelatorioCargo gerarRelatorio(Cargo cargo);

    List<RelatorioCargo> gerarRelatorios();
}
