# Etapa 08 — Acabamento visual, acessibilidade, regressão e validação final (Marco 02)

Esta é a Etapa 08 do Ciclo 01, última etapa do ciclo. Execute somente esta etapa, em sessão nova. Leia, nesta ordem: `AGENTS.md`, `PROGRESS.md`, as instruções compartilhadas referenciadas no `AGENTS.md`, a seção "Etapa 08 — Acabamento visual, acessibilidade, regressão e validação final (Marco 02)" de `docs/06-plano-de-etapas.md`, `docs/02-interfaces.md` (todo o contrato visual e os índices de imagens/ícones), `docs/05-qualidade-e-testes.md`, `docs/adr/006-passatempos-configurados.md`, os roteiros `docs/testes/marco-01.md` e `docs/testes/marco-02.md` e as seções relevantes de `docs/03-arquitetura.md`. Consulte só se precisar: `docs/01-especificacao.md`, `docs/04-tecnologias.md`, `docs/ddd.md` e `docs/testes/regressao.md` quando existir.

Imagens de referência em `docs/design/telas/` (claro e escuro): `01-boas-vindas-permissoes-*`, `05-historico-vazio-*`, `06-historico-dados-*`, `07-configuracoes-padrao-*`, `08-inicio-lista-*`, `09-inicio-vazio-*`, `10-inicio-bloqueado-*`, `11-passatempos-lista-*` e `12-adicionar-passatempo-preenchido-*`.

## Capacidades necessárias e pré-checagem

- Emulador Android API 36 com KVM, DocumentsUI e fixture(s) instalados, scripts `adb` em `scripts/android/` (`screencap.sh`, `uiautomator-dump.sh`, `input.sh`, `logcat.sh`, `pm-grant.sh`, `appops-set.sh`) e `dumpsys uri_grants`, JDK 17/SDK 36 e modelo com capacidade de ver imagens.
- O roteiro humano do Marco 02 será validado por Erick em aparelho Samsung real com Android 16, ReadEra e arquivos sintéticos EPUB/MOBI/PDF; o agente não substitui essa validação.
- Execute a pré-checagem de capacidades de `.agents/instrucoes/execucao-e-verificacao.md` antes de qualquer alteração.

## Objetivo

Fechar o Ciclo 01 com revisão de interface, acessibilidade e responsividade de todas as telas/estados, cobertura de regressão dos fluxos novos e existentes, evidência das suítes e roteiro do Marco 02 atualizado para o build final.

## Requisitos cobertos

- RF-01 a RF-20 (regressão final), RF-09/RF-10 (revisão final), RNF-01 a RNF-08 (validação final, com ênfase em RNF-02 e RNF-07).

## Escopo

- Revisar textos pt-BR, temas claro/escuro, larguras de 360–430 dp, fonte ampliada, alvos de toque mínimos de 48 dp, contraste, foco visível, semântica de acessibilidade, redução de movimento e ilustrações do Caco em todas as telas/estados de `docs/02-interfaces.md`; manter o placeholder atual do Caco salvo arte final autorizada.
- Conferir visualmente as 18 imagens de referência (`01`, `05`, `06`, `07`, `08`, `09`, `10`, `11`, `12` em claro/escuro) contra os estados implementados e o contrato textual; registrar divergências/limitações sem enfraquecer o contrato.
- Completar os testes de regressão do ciclo: migração com/sem sinais e idempotência, lista vazia/bloqueada/carregando/erro, múltiplos passatempos do mesmo app e nomes duplicados, troca/desvínculo/remoção e liberação de permissões persistentes (URI compartilhada, órfã, pasta do CSV preservada), MIME genérico/desconhecido, app desinstalado/desativado, arquivo movido/apagado/permissão revogada, limite de permissões, abertura com fixture e falhas de abertura, CSV/Histórico/exportação, checkpoint/recuperação/pendências e sessão/notificações.
- Atualizar `docs/testes/marco-02.md` refletindo o build da etapa e a regressão dos fluxos críticos; registrar o resultado manual do ReadEra com EPUB/MOBI/PDF (abrir na leitura ou importar/duplicar) na tabela do roteiro; manter as verificações existentes sem remover ou enfraquecer.
- Rodar suíte completa unitária e instrumentada, regressão dos fluxos críticos de `docs/testes/marco-01.md` e `marco-02.md` (e `docs/testes/regressao.md` quando existir), gates rápido e completo; confirmar ausência de segredos, dados reais, URI/nome de arquivo real ou `sessoes.csv` versionado.

## Fora de escopo

- Novas funcionalidades, novos passatempos, mudanças de schema/CSV, alteração do plano de etapas, adição de bibliotecas ou permissões não previstas, redesenho da marca ou troca de ícones.
- Remover, desativar ou enfraquecer testes/gates; declarar o marco pronto sem a validação humana do roteiro.
- Ler, copiar ou registrar conteúdo de arquivos/livros, URIs, nomes de arquivo reais ou dados reais de sessões.

## Compatibilidade (evolução)

- Preserve todos os comportamentos das Etapas 02–07 e da fundação visual da Etapa 01; a suíte existente e `MainActivitySmokeTest` continuam válidos; a migração v1 e o CSV sem `PastimeId` permanecem compatíveis.
- O texto de `docs/02-interfaces.md` é o contrato; as imagens são referência visual. Se divergirem, pergunte antes de decidir e não mude o contrato para acomodar a implementação.

## Critérios de aceite e definição de pronto

- Todas as telas e estados de `docs/02-interfaces.md` e das imagens `01`, `05`, `06`, `07`, `08`, `09`, `10`, `11`, `12` em claro/escuro, 360–430 dp, com fonte ampliada, sem cortes/reticências em ações/status, alvos ≥ 48 dp, contraste legível, foco e semântica corretos e movimento reduzido respeitado.
- Suíte completa (unitária e instrumentada) passa, incluindo os testes de regressão listados no escopo; nenhum teste ou gate removido/desativado/enfraquecido.
- `docs/testes/marco-02.md` atualizado refletindo o build da etapa, a regressão dos fluxos críticos e o resultado manual do ReadEra real com EPUB/MOBI/PDF; validação humana do marco aguardada antes da integração.
- Gates rápido e completo verdes; verificação visual de todas as telas/estados aplicáveis feita por agente com modelo com visão de imagens; sem segredos, dados reais, URI/nome de arquivo real ou `sessoes.csv` versionado.

## Método

Apresente um plano curto e aguarde meu OK. Escreva testes, implemente em commits pequenos, rode os quality gates e a verificação visual quando houver interface. Siga `.agents/instrucoes/execucao-e-verificacao.md`.

## Regras

- Não invente requisitos, não altere o escopo nem o plano de etapas; pergunte em caso de dúvida.
- Use dados 100% sintéticos em testes, capturas, logs, relatórios e commits; nunca registre URI, nome de arquivo, `customName`, nomes reais de apps/passatempos ou linhas reais do `sessoes.csv`.
- Não altere `.agents/` nem os gates; skills externas são apoio opcional e não substituem o toolkit.
- Gates, proibições, política de Git e relatório seguem as instruções compartilhadas referenciadas pelo `AGENTS.md`.

## Git e entrega

- **Branch:** `etapa-08` conforme o fluxo.
- Siga `.agents/instrucoes/git-e-entrega.md` e o `AGENTS.md` para branch, PR (para `ciclo-01` quando o fluxo de PR estiver ativo), checks obrigatórios, integração, tags e issues; se eu indicar uma issue, leia-a e referencie-a em commits/PR/relatório (`Closes #N` ou `Refs #N`).
- **É marco (Marco 02, última etapa do ciclo):** confira e atualize `docs/testes/marco-02.md` (sem remover verificações, registrando o commit a testar), informe no relatório o que mudou e pare para minha validação; o PR pode ficar verde, mas a integração aguarda meu “aprovado”. Informe que o desenvolvimento terminou e que o próximo passo é invocar a skill `fechamento` em sessão nova após a validação.

## Entrega

- Atualize `PROGRESS.md` e `docs/historico.md`.
- Entregue o relatório curto definido em `.agents/instrucoes/agentes-e-relatorios.md` (o que foi feito, status dos gates, verificação visual feita ou não feita e o motivo, decisões que pedem minha aprovação, hash do commit, pendências; sem listar arquivos).
