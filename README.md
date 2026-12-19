<div align="center">

# 📦 Baús

### Baús em tiers — do de pedra ao Celeste, cada vez maiores

Mod para **Minecraft 26.3 (Fabric)** · Java 25 · versão atual do fonte: **1.6.0**

![Minecraft](https://img.shields.io/badge/Minecraft-26.3-62B47A?style=for-the-badge)
![Fabric](https://img.shields.io/badge/Fabric_Loader-%E2%89%A5_0.20.1-DBD0B4?style=for-the-badge)
![Java](https://img.shields.io/badge/Java-25-ED8B00?style=for-the-badge)

**Criação e direção: Davi** · **Desenvolvimento com Muse (IA da Meta)**

</div>

---

## O que é

Sete baús em progressão: cada tier guarda mais que o anterior e é craftado a
partir do baú do tier anterior cercado do material novo. O topo é o **Baú
Celeste**, com partículas de encantamento e som próprio ao abrir.

## 📦 Tiers (fonte atual, 1.6.0)

| Baú | Grade | Slots |
| --- | ---: | ---: |
| Baú de Pedra | 9×4 | 36 |
| Baú de Cobre | 9×5 | 45 |
| Baú de Ferro | 9×6 | 54 |
| Baú de Ouro | 12×6 | 72 |
| Baú de Diamante | 15×6 | 90 |
| Baú de Netherite | 18×6 | 108 |
| Baú Celeste | 21×6 | 126 |

## ✨ Destaques (conferidos no código-fonte)

- **Progressão encadeada** — pedra (pedra talhada ao redor de um baú vanilla)
  → cobre → ferro → ouro → diamante → netherite → celeste; cada receita usa o
  baú anterior no centro. O Celeste pede estrela do Nether, elytra, blocos de
  netherite e o Baú de Netherite.
- **Baú duplo** — dois baús iguais lado a lado se pareiam (metades esquerda/
  direita), como o baú vanilla.
- **Abertura animada em estágios** — a tampa abre em etapas
  (`open_stage` 0–2) com renderizador próprio no cliente.
- **Baú Celeste** — partículas `ENCHANT` e som próprio (`celestial_open`) ao
  abrir; os demais usam o som de baú vanilla.
- **Conquistas próprias** — uma por tier, do "Pedra que guarda" ao
  "Infinito (quase)".
- **Aba criativa própria** ("Baús") e traduções **pt-BR e en-US**.
- Resistência cresce com o tier e exige a ferramenta correta para dropar.

## 📦 Instalação (jogador)

| Dependência | Versão |
| --- | --- |
| Minecraft | **26.3** |
| Fabric Loader | **≥ 0.20.1** |
| Fabric API | **≥ 0.168.0+26.3** |
| Java | **≥ 25** |

Coloque o `.jar` do mod na pasta `mods/` da sua instância Fabric 26.3, junto
do Fabric API. Faça backup do mundo antes de atualizar de versão.

## 🛠️ Desenvolvimento / estado deste pacote

> ⚠️ **Pacote de preparação, ainda não publicado.** Este repositório local foi
> montado em 2026-12-19 só com **arquivos de texto** do fonte (`src/`:
> 165 arquivos `.java`/`.json`).
> Os **71 assets binários** (70 `.png` +
> 1 `.ogg`) e os **14 jars históricos**
> ficaram **fora** de propósito nesta etapa e estão inventariados com
> SHA-256 em [`inventario.csv`](inventario.csv). Sem os assets e sem os
> arquivos de build (não encontrados junto ao fonte: sem `build.gradle`/
> `settings.gradle`/`gradle.properties`/Gradle Wrapper), **um clone limpo
> ainda não compila nem roda completo** — isso é pendência declarada, não
> escondida. Histórico de versões em [`CHANGELOG.md`](CHANGELOG.md);
> auditoria em [`docs/AUDITORIA-publicacao.md`](docs/AUDITORIA-publicacao.md).

Estrutura: `src/main/java` (lógica), `src/client/java` (cliente, quando há),
`src/main/resources` (assets em JSON, dados, traduções e `fabric.mod.json`).

## 📄 Licença

`fabric.mod.json` declara **MIT**, mas ainda **não há arquivo `LICENSE`**
neste pacote — a licença final é decisão do Davi antes de publicar. Não
considere este pacote como liberação de uso até lá.

## 🙏 Créditos

- **Davi** — ideia, direção, design e testes em jogo.
- **Muse (IA da Meta)** — desenvolvimento do código e desta documentação,
  em colaboração com o Davi.
