# Roteiro de teste humano — Marco 02

> Roteiro do Marco 02 (Etapa 08 — acabamento e validação final do Ciclo 01), com regressão dos fluxos críticos das etapas anteriores, recuperação/pendências, Histórico/exportação, acessibilidade e validação do arquivo vinculado no ReadEra. Executar no aparelho Samsung real com Android 16 e ReadEra instalado, usando apenas dados sintéticos (nomes e arquivos de teste); nunca usar livros ou dados reais. Registrar os resultados na tabela ao final. Este roteiro foi atualizado no Ciclo 01; nenhuma verificação da versão anterior foi removida, e os passos abaixo incorporam os novos fluxos.

## Passos

1. Instalar o build de debug da etapa no aparelho e abrir o Retome; conferir que o app abre na Início (ou nas Boas-vindas, se os dados foram limpos) e que permissões, intervalo, pasta do CSV e passatempos configurados permanecem coerentes após retomar o app. Conferir também o ícone no launcher e os temas claro/escuro seguindo o sistema.
2. Regressão de primeiro acesso e permissões: limpar os dados em um segundo momento ou usar um aparelho/perfil limpo para conferir Boas-vindas na primeira abertura, estados pendente/negada/concedida, bloqueio do botão sem Acesso ao uso, notificações negadas sem bloquear, atualização ao retomar e reabertura por “Entender as permissões” com seta e “Concluir”.
3. Regressão de Configurações: ajustar o intervalo para `5 min` com −/+, entrada direta e valor inválido (`4`/`121`) com erro inline sem salvar; sair do campo e confirmar aplicação. Testar “Escolher pasta” com uma pasta de teste vazia, conflito com `sessoes.csv` existente (“Cancelar” mantém a pasta atual; “Substituir” copia sem mesclar), cancelamento do seletor e restauração da pasta anterior em caso de falha. Conferir o nome da pasta ou “Armazenamento interno do app”.
4. Regressão de passatempos e arquivo vinculado: adicionar passatempos do ReadEra com e sem nome, e dois passatempos do mesmo app com nomes duplicados e arquivos sintéticos diferentes (EPUB, MOBI e PDF, por exemplo). Conferir nome preenchido pelo arquivo sem extensão, nome digitado manualmente no formulário atual preservado ao trocar arquivo, reabertura/troca atualizando o nome, “Desvincular” limpando o nome e voltando ao nome do app, validações de tipo conhecido não aceito (não salvar vínculo) e tipo desconhecido (salvar com aviso), além de provedor sem permissão persistente quando aplicável.
5. Testar indisponibilidade e permissões de arquivo: desinstalar ou desativar o ReadEra e conferir o chip “App indisponível”, o diálogo “Passatempo indisponível” com “Editar”/“Cancelar” e a ausência de sessão; reativar/reinstalar. Mover ou apagar um arquivo sintético vinculado (ou revogar o acesso, se disponível) e conferir o chip “Arquivo indisponível”, o diálogo de motivo, a impossibilidade de iniciar sessão e o fluxo de editar/revincular/desvincular sem manter vínculo inválido. Adicionar vários passatempos com arquivos sintéticos diferentes, abrir alguns e remover/desvincular; confirmar que os restantes continuam abrindo e que a permissão da pasta do CSV não é afetada (se possível, conferir `adb shell dumpsys uri_grants` antes/depois).
6. Testar a abertura no ReadEra com arquivos sintéticos EPUB, MOBI e PDF: conferir se o app abre o arquivo na leitura ou se importa/duplica; registrar o comportamento observado e se o nome do passatempo aparece na sessão/CSV conforme o contrato. Confirmar que o Retome não copia nem lê o conteúdo do arquivo.
7. Preparar o Histórico vazio (pasta de teste vazia ou remover o `sessoes.csv` de teste antes de abrir o app) e abrir “Histórico”: conferir estado vazio com Caco, título “Nenhuma sessão registrada ainda”, texto de apoio, botão “Ir para o Início” e “Exportar” desabilitado.
8. Criar sessões de teste: em Configurações, definir intervalo `5 min`; iniciar uma sessão com um passatempo de nome sintético com vírgula e aspas (por exemplo `Leitura, "teste"`, dentro do limite de 40 caracteres), permanecer pelo menos 1 minuto no ReadEra e sair para a tela inicial; repetir com outro passatempo de nome sintético (por exemplo `Meu livro`) e sair para outro app. Conferir no CSV da pasta escolhida o escape correto para vírgula e aspas e o schema inalterado.
9. Abrir “Histórico” e conferir o estado com dados: resumo do período, total e quantidade de sessões, seção “Por passatempo” com nome exibido e app como secundário quando houver nome personalizado, e lista de sessões agrupada por dia com horário de início em fuso local, nome exibido e duração. Conferir que totais e quantidade batem com as linhas do CSV e que sessões com menos de 1 minuto não aparecem; alternar Dia/Semana/Mês e confirmar que o período corrente e os dados mudam sem reler o arquivo; confirmar que não há navegação para períodos passados nem gráficos.
10. Com dados carregados, tocar em “Exportar”: conferir que a folha de compartilhamento do Android abre, compartilhar (por exemplo para Files/Drive) e confirmar que o conteúdo compartilhado é o mesmo do `sessoes.csv` atual. Cancelar uma segunda abertura e confirmar que o CSV não mudou; conferir “Exportar” desabilitado em vazio, carregando e erro.
11. Testar erro de leitura do CSV: em Configurações, escolher uma pasta de teste, sair do app e remover/renomear a pasta ou o `sessoes.csv` pelo gerenciador de arquivos (ou revogar o acesso, se disponível); voltar ao Histórico e conferir o painel de erro com “Tentar novamente” e “Abrir Configurações”, “Exportar” desabilitado e ausência do filtro segmentado. Tocar em “Abrir Configurações”, escolher uma pasta válida e voltar ao Histórico para conferir os dados carregados.
12. Testar recuperação após interrupção: iniciar uma sessão, permanecer pelo menos 2 minutos no ReadEra e desligar/reiniciar o aparelho sem encerrar a sessão pelo fluxo normal. Depois de ligar, abrir o Retome; conferir que a sessão ativa órfã foi recuperada com o último checkpoint como fim, que o CSV recebeu uma linha com duração em múltiplos de 60 segundos e que não há sessão duplicada. Repetir com uma sessão curta (iniciar e reiniciar antes de completar 1 minuto) e conferir que ela não é registrada.
13. Testar pendências de gravação: durante uma sessão ativa, remover ou renomear a pasta escolhida para provocar falha de escrita ao encerrar; conferir a notificação “Não foi possível registrar a sessão”, o cartão inline em Configurações com a quantidade de pendências, “Tentar novamente” e “Escolher outra pasta”, a ausência de popup e que uma nova sessão continua podendo ser iniciada. Conferir que a pendência não aparece no Histórico nem na exportação enquanto não gravada; restaurar a pasta ou escolher outra e usar “Tentar novamente”/nova tentativa automática, confirmando que a pendência é gravada, sai da contagem e aparece no Histórico.
14. Regressão do fluxo principal de sessão: com intervalo `5 min`, iniciar uma sessão sem arquivo e outra com arquivo; conferir notificação inicial, persistente “0 min” e atualização por minuto, aviso “Bloco de 5 min concluído”, saída do ReadEra com notificação final em até 5 segundos e linha no CSV; conferir descarte de sessão com menos de 1 minuto e encerramento por bloqueio de tela, troca para outro app e tela inicial. Conferir que sem Acesso ao uso nenhum cartão inicia sessão e que notificações negadas não impedem a sessão nem o registro, mantendo o aviso com “Ativar”.
15. Revisar todas as telas e estados em tema claro e escuro, nas larguras de 360–430 dp (ou ajustando zoom/fonte do sistema) e com fonte ampliada: Boas-vindas, Início (lista, vazio, bloqueado, carregando, erro e aviso de notificações), Passatempos (lista, vazio, carregando, erro), adicionar/editar, escolher app, Histórico (vazio, carregando, erro, dados), Configurações (padrão, pendências, erro de escrita, conflito), diálogos e estados sem imagem. Conferir rolagem vertical, ausência de cortes/reticências em ações/status, alvos de toque mínimos, contraste, foco visível, rótulos de acessibilidade, ordem de foco, redução de movimento e posicionamento do Caco.
16. Verificar privacidade e segurança no aparelho/build: permissões declaradas (sem internet, sem serviço de acessibilidade e sem armazenamento amplo), `<queries>` restrito, nenhum conteúdo de leitura exibido/copiado, logs do app sem URI/nome de arquivo/nome personalizado real, CSV sem URI/nome de arquivo/`PastimeId`, dados sintéticos nas capturas e nenhum `sessoes.csv` real versionado no repositório.

## Resultado esperado

- Todas as jornadas do Ciclo 01 funcionam: passatempos configurados com app, nome opcional e arquivo vinculado opcional; abertura em dois toques; sessão monitorada com notificações; CSV/Histórico/exportação coerentes; Configurações e permissões; recuperação e pendências sem bloquear novas sessões.
- Passatempos do mesmo app e nomes duplicados funcionam; o arquivo vinculado permanece no usuário e nunca é copiado/lido; indisponibilidades de app, arquivo ou tipo são claras e não iniciam sessão nem geram registro fantasma.
- O Histórico mostra apenas os períodos correntes, agrupa por `(aplicativo, atividade)` e preserva os nomes gravados no CSV; dois passatempos do mesmo app com o mesmo nome permanecem agrupados; a exportação compartilha o mesmo CSV sem alterá-lo.
- Recuperação após desligamento/reinício registra a sessão até o último checkpoint em múltiplos de 60 segundos ou descarta corretamente; pendências são gravadas em ordem e removidas após sucesso, sem aparecer no Histórico antes da gravação.
- Todas as telas e estados respeitam `docs/02-interfaces.md` e as imagens de referência em claro/escuro, com acessibilidade e responsividade de 360 a 430 dp.
- O ReadEra real foi validado com EPUB/MOBI/PDF e o comportamento de abertura/importação/duplicação foi registrado; nenhuma verificação de segurança, privacidade ou regressão foi enfraquecida.

## Checklists

### Segurança

- [ ] O app não pede permissão de internet, serviço de acessibilidade nem armazenamento amplo; usa apenas Acesso ao uso, notificações e SAF (pasta do CSV e arquivo vinculado).
- [ ] `<queries>` restrito a apps lançáveis e aceite de `ACTION_VIEW`/`content`; sem `QUERY_ALL_PACKAGES`.
- [ ] Nenhum conteúdo de leitura, título de livro real, página ou tela do ReadEra é exibido, registrado ou enviado; nenhum arquivo é copiado ou lido pelo Retome.
- [ ] O CSV contém apenas `aplicativo,atividade,inicio,fim,duracao_segundos` e dados sintéticos/de teste; nenhum URI, nome de arquivo, `PastimeId` ou `sessoes.csv` real foi adicionado ao repositório.
- [ ] Pendências não gravadas não aparecem no Histórico nem são incluídas na exportação; o compartilhamento só ocorre por ação explícita do usuário.
- [ ] Permissões persistentes de arquivo são somente de leitura, não liberam a pasta do CSV e são reconciliadas sem URIs órfãs; logs, relatórios e capturas não expõem URI, nome de arquivo, nome personalizado real ou segredos.
- [ ] O app funciona sem internet e sem telemetria; nenhum segredo aparece em logs, interface ou arquivos temporários.

### Visual

- [ ] Boas-vindas (`01`), Histórico vazio (`05`), Histórico com dados (`06`), Configurações (`07`), Início lista (`08`), Início vazio (`09`), Início bloqueado (`10`), Passatempos (`11`) e Adicionar passatempo preenchido (`12`) correspondem ao contrato e às imagens em claro e escuro.
- [ ] Estados sem imagem (carregando, erro, avisos, permissões, picker, diálogos, pendências, conflito, arquivo/app indisponível) seguem o contrato textual.
- [ ] Caco aparece apenas nos lugares previstos (Boas-vindas, vazio do Histórico, vazio/cabeçalho da Início), na tinta correta de cada tema.
- [ ] Textos em pt-BR, alvos de toque mínimos de 48 dp, contraste legível, rolagem em fonte ampliada, sem cortes ou reticências em ações/status, foco visível e semântica de acessibilidade.
- [ ] Notificações do sistema exibem textos corretos e sem botões de ação na persistente.

### Regressão

- [ ] Permissões e boas-vindas (primeira abertura, reabertura, bloqueio por Acesso ao uso, notificações negadas, atualização ao retomar).
- [ ] Passatempos: lista/vazio/bloqueado/erro, adicionar/editar/remover, mesmo app com vários itens, nome vazio/limite/preenchimento pelo arquivo/desvínculo, arquivo vinculado e disponibilidade.
- [ ] Configurações: intervalo, pasta do CSV/conflito/erro de cópia, erro de escrita com pendências, permissões e link de boas-vindas.
- [ ] Sessão: início em dois toques antes de abrir o app, abertura com/sem arquivo, notificações inicial/persistente/bloco/final, notificações negadas, descarte < 60 s, encerramento por saída/troca de app/tela inicial/bloqueio de tela, sessão única.
- [ ] CSV/Histórico/exportação: schema/escape/UTC, leitura tolerante, períodos correntes no fuso local, “Por passatempo”, totais/durações, estados vazio/carregando/erro, exportação via folha do sistema.
- [ ] Recuperação/pendências: checkpoint por minuto, recuperação após desligamento, quarentena de arquivo inválido, ordem de pendências, retentativas e não bloqueio de novas sessões.
- [ ] `docs/testes/regressao.md` será consultado e mantido quando existir (após o primeiro fechamento).
- [ ] Nenhum teste ou gate foi removido ou enfraquecido para fazer a etapa passar.

## Tabela de resultado por execução

| Execução | Commit/build testado | Resultado | Achados |
|---|---|---|---|
| 1 | [preencher] | [ ] aprovado [ ] reprovado | [achados] |
