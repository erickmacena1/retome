# Skills externas

Este diretório guarda as skills externas aprovadas para apoio aos agentes do Retome. Elas não substituem workflows, instruções ou gates do toolkit em `.agents/`; em caso de divergência, prevalece o toolkit.

## Origem e versões fixadas

| Origem | Versão | Commit | Licença | Skills incluídas |
|---|---|---|---|---|
| https://github.com/android/skills | `v1.0.28` | `8e780adf75c24cefcd8d0f239c4b9cd0a4227724` | Apache-2.0 (`android/LICENSE.txt`) | `android-permissions-security`, `android-intent-security`, `testing-setup`, `edge-to-edge` |
| https://github.com/gradle/gradle-skills | `1.1.0` | `00b7790139dff32063976f98334b2a2301b50a9d` | Apache-2.0 (`gradle/LICENSE.txt`) | `gradle-best-practices` (`1.0.1`) |

Skills Android instaladas em `skills-externas/android/`, preservando os caminhos relativos do repositório oficial:
- `security/android-permissions-security`
- `security/android-intent-security`
- `testing/testing-setup`
- `system/edge-to-edge`

Skill Gradle instalada em `skills-externas/gradle/gradle-best-practices/`.

## Verificação de conflitos

Em 2026-12-24, os nomes das 5 skills externas foram conferidos contra as 6 skills do toolkit em `.agents/skills/` (`designer`, `evolucao`, `executar-etapa`, `fechamento`, `projeto-novo`, `revisao`). Não há colisão de nomes.

## Descoberta e atualização

- `.pi/settings.json` declara `../skills-externas/android` e `../skills-externas/gradle`; os caminhos são relativos à pasta `.pi/`.
- O projeto precisa apenas da confiança de projeto do Pi uma vez para carregar `.pi/settings.json`.
- Não instalar skills em `~/.agents/`, `~/.pi/` nem em diretórios globais.
- Não usar `android skills add --all`, `npx skills add`, plugins globais, atualização automática, submódulo, symlink nem cópia de `main`.
- Atualizações exigem substituição explícita de uma versão fixada em um commit, revisão de diff, licença e nomes, atualização deste README e dos arquivos em `skills-externas/`.
