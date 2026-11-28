# Urna Eletrônica Simplificada (AV3 – Programação Orientada a Objetos)

Simulador de urna eletrônica em **Java + Swing** com votação para **Vereador** (5 dígitos) e
**Prefeito** (2 dígitos), dados no **Firebase (Cloud Firestore)** e arquitetura **MVC**.

## Como funciona
1. Digite a senha **99999** e aperte **CONFIRMA** → a votação começa e abre o *relatório inicial* (tudo zerado).
2. Cada eleitor vota em Vereador e depois em Prefeito: digite o número (aparecem número, nome, partido e foto),
   **BRANCO**, **CORRIGE** (apaga) e **CONFIRMA**. Número inexistente → "NÚMERO ERRADO / VOTO NULO".
3. Para encerrar, clique em **Encerrar votação**, digite **99999** e confirme → abre a janela do *relatório final*
   por cargo, no formato `Candidato (número): 54% (563 votos)`.

Também funciona com o teclado do computador: 0–9, Enter (confirma), Backspace (corrige), B (branco).

## Configurar o Firebase
1. No [console do Firebase](https://console.firebase.google.com) crie um projeto e ative o **Firestore Database**.
2. *Configurações do projeto → Contas de serviço → Gerar nova chave privada*.
3. Salve o arquivo como `serviceAccountKey.json` na pasta onde o programa roda
   (ou defina a variável de ambiente `URNA_FIREBASE_CHAVE` com o caminho).
4. **Nunca envie a chave ao GitHub** (já está no `.gitignore`).

Sem a chave, a urna avisa e funciona em memória (os votos não ficam salvos no Firebase).

Coleções: `candidatos` (cadastrados automaticamente na primeira vez) e `votos` (um documento por voto).
Ao iniciar uma votação, os votos anteriores são apagados.

## Executar
Requer JDK 17+ e Maven.
```
mvn test
mvn package
java -jar target/urna-eletronica.jar
```

## Estrutura (MVC)
| Pacote | Papel |
|---|---|
| `urna.modelo` | Model: `Cargo`, `Candidato`, `Voto`, `TipoVoto`, `LinhaRelatorio`, `RelatorioCargo` |
| `urna.visao` | View (Swing): `JanelaUrna`, `PainelTela`, `PainelTeclado`, `JanelaRelatorio`, `GeradorImagemCandidato` |
| `urna.controle` | Controller: `ControladorUrna`, `VisaoUrna`, `EstadoTela`, `FaseUrna` |
| `urna.servico` | Negócio: interface `ServicoEleicao` + `ServicoEleicaoPadrao`, `CatalogoCandidatos` |
| `urna.repositorio` | Dados: interface `RepositorioEleicao` + `RepositorioFirestore` / `RepositorioMemoria`, `ConexaoFirebase` |

Conceitos de POO usados: encapsulamento, abstração (interfaces), polimorfismo (dois repositórios, `VisaoUrna`),
composição, enums e objetos imutáveis.
