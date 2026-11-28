
package urna.servico;

import java.util.ArrayList;
import java.util.List;

import urna.modelo.Candidato;
import urna.modelo.Cargo;

/**
 * Candidatos cadastrados na eleicao, baseados no simulador de votacao do TSE.
 * Vereadores tem numero de 5 digitos (partido + candidato); prefeitos tem
 * numero de 2 digitos (o numero do partido).
 */
public class CadastroCandidato {

    private static final String PARTIDO_ESPORTES = "Partido dos Esportes";
    private static final String PARTIDO_RITMOS = "Partido dos Ritmos Musicais";
    private static final String PARTIDO_PROFISSOES = "Partido das Profissões";
    private static final String PARTIDO_FESTAS = "Partido das Festas Populares";
    private static final String PARTIDO_FOLCLORE = "Partido do Folclore";

    public List<Candidato> criarCandidatos() {
        List<Candidato> candidatos = new ArrayList<>();
        adicionarVereadores(candidatos);
        adicionarPrefeitos(candidatos);
        return candidatos;
    }

    private void adicionarVereadores(List<Candidato> candidatos) {
        candidatos.add(vereador("91001", "Golfe", "PEsp", PARTIDO_ESPORTES));
        candidatos.add(vereador("91002", "Beisebol", "PEsp", PARTIDO_ESPORTES));
        candidatos.add(vereador("91003", "Ginástica Artística", "PEsp", PARTIDO_ESPORTES));
        candidatos.add(vereador("92001", "Rock", "PMus", PARTIDO_RITMOS));
        candidatos.add(vereador("92002", "Sertanejo", "PMus", PARTIDO_RITMOS));
        candidatos.add(vereador("92003", "Música Popular Brasileira", "PMus", PARTIDO_RITMOS));
        candidatos.add(vereador("93001", "Astronauta", "PProf", PARTIDO_PROFISSOES));
        candidatos.add(vereador("93002", "Pintor", "PProf", PARTIDO_PROFISSOES));
        candidatos.add(vereador("93003", "Enfermeira", "PProf", PARTIDO_PROFISSOES));
        candidatos.add(vereador("94001", "Páscoa", "PFest", PARTIDO_FESTAS));
        candidatos.add(vereador("94002", "Oktoberfest", "PFest", PARTIDO_FESTAS));
        candidatos.add(vereador("94003", "Reveillon", "PFest", PARTIDO_FESTAS));
        candidatos.add(vereador("95001", "Curupira", "PFolc", PARTIDO_FOLCLORE));
        candidatos.add(vereador("95002", "Cabra Cabriola", "PFolc", PARTIDO_FOLCLORE));
        candidatos.add(vereador("95003", "Cuca", "PFolc", PARTIDO_FOLCLORE));
    }

    private void adicionarPrefeitos(List<Candidato> candidatos) {
        candidatos.add(prefeito("91", "Futebol", "PEsp", PARTIDO_ESPORTES));
        candidatos.add(prefeito("92", "Samba", "PMus", PARTIDO_RITMOS));
        candidatos.add(prefeito("93", "Bombeiro", "PProf", PARTIDO_PROFISSOES));
        candidatos.add(prefeito("94", "Carnaval", "PFest", PARTIDO_FESTAS));
        candidatos.add(prefeito("95", "Saci", "PFolc", PARTIDO_FOLCLORE));
    }

    private Candidato vereador(String numero, String nome, String sigla, String partido) {
        return new Candidato(Cargo.VEREADOR, numero, nome, sigla, partido);
    }

    private Candidato prefeito(String numero, String nome, String sigla, String partido) {
        return new Candidato(Cargo.PREFEITO, numero, nome, sigla, partido);
    }
}
