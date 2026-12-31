# Roteiro de teste humano — Marco 01

> Roteiro do Marco 01 (Etapa 06 — sessão ativa, notificações e execução do passatempo com/sem arquivo). Executar no aparelho Samsung real com Android 16 e ReadEra instalado, usando apenas dados sintéticos (nomes e arquivos de teste); nunca usar livros ou dados reais. Registrar os resultados na tabela ao final. Este roteiro foi atualizado no Ciclo 01 para a lista de passatempos, gerenciamento, arquivo vinculado e regressão e recebeu os ajustes do Marco 01 (issue #11); as verificações da versão anterior foram mantidas ou incorporadas.

## Passos

1. Instalar o build de debug da etapa no aparelho, limpar os dados do Retome e abrir o app. Conferir a tela de Boas-vindas com o Caco, os dois cartões de permissão e o botão principal desabilitado.
2. Tocar em “Conceder acesso”, conceder o Acesso ao uso nas configurações do Android e retornar ao app; repetir com “Ativar notificações” e conceder as notificações. Conferir os chips “Concedida” e o botão “Começar”/“Continuar” habilitado. Revogar o Acesso ao uso e retornar para confirmar que o botão fica desabilitado; testar notificações negadas sem bloquear o avanço; conceder novamente e avançar para a Início.
3. Na Início vazia, conferir a ilustração do Caco, o título “Nenhum passatempo ainda”, o texto de orientação, o botão “Adicionar passatempo” e o cartão com “Histórico” e “Configurações” alinhado ao rodapé, sem a ação “Editar”.
4. Abrir Configurações e ajustar o intervalo dos blocos para `5 min` usando −/+ ou a entrada direta. Testar valores inválidos (por exemplo, `4` e `121`) e confirmar o erro inline sem salvamento; voltar ao valor válido e sair do campo. Conferir que a abertura de Configurações não apresenta flicker ou transição instável. Na seção “APARÊNCIA”, alternar “Tema” entre “Claro”, “Escuro” e “Sistema” e confirmar que o app inteiro muda imediatamente, que a escolha persiste ao reabrir Configurações e que “Sistema” volta a seguir o tema do Android. Testar “Entender as permissões” em Configurações e voltar por “Concluir”.
5. Ainda em Configurações, tocar em “Escolher pasta” e escolher uma pasta de teste (por exemplo, `Downloads/Retome`). Se já existir um `sessoes.csv` nela, testar “Cancelar” (mantém a pasta atual) e depois “Substituir” (copia o arquivo atual sobre o existente). Confirmar que a pasta escolhida aparece na tela.
6. Na Início vazia, tocar em “Adicionar passatempo”. No formulário, escolher o ReadEra em “Escolher app”, deixar o campo “Nome” vazio e salvar. Conferir que a Início exibe o passatempo com o ícone e o nome do app. Adicionar um segundo passatempo do mesmo ReadEra, escolher o arquivo sintético `Meu livro.epub` e confirmar que o campo “Nome” é preenchido com `Meu livro`; salvar e conferir “Meu livro” com o nome do app como linha secundária. Conferir que a lista de cartões fica centralizada verticalmente e que o cartão agrupado com “Histórico” e “Configurações” permanece alinhado ao rodapé.
7. Editar o segundo passatempo: alterar o nome para `Meu nome manual`, trocar o arquivo por `Meu arquivo.epub` e confirmar que o nome digitado manualmente no formulário atual não é sobrescrito. Salvar, reabrir a edição e trocar o arquivo por `Meu livro.mobi`: como o formulário foi reaberto, o nome deve acompanhar o novo arquivo (`Meu livro`). Testar “Desvincular” e confirmar que o arquivo é removido e o nome volta ao nome do app; testar “Cancelar” com alterações não salvas e o diálogo “Descartar alterações?”. No campo “Nome”, testar um nome sintético com 60 caracteres e conferir o contador “N/60”; tentar ultrapassar o limite e confirmar que não é salvo. Adicionar um terceiro passatempo do ReadEra com o arquivo sintético `Meu livro.pdf` para validar outro tipo.
8. Abrir “Passatempos” pela ação “Editar” da Início. Conferir os cartões com as ações separadas “Editar” e “Remover” e o botão “Adicionar passatempo”. Tocar em “Remover” em um passatempo, conferir a confirmação explícita com o texto de que arquivo, CSV e histórico não são apagados; cancelar e confirmar que nada mudou; repetir confirmando a remoção e conferir a lista atualizada. Confirmar que nenhuma sessão foi iniciada por essas ações. Na Início, fazer toque longo em um cartão de passatempo e conferir que abre “Editar passatempo” daquele item, sem iniciar sessão; cancelar sem alterar.
9. Testar os estados de bloqueio e aviso: negar notificações e conferir o aviso inline não dispensável na Início com ação “Ativar”, sem bloquear os cartões; revogar o Acesso ao uso e conferir o painel bloqueante, os cartões sem setas, “Editar” ainda habilitado e a ausência do aviso de notificações; tentar tocar em um cartão e confirmar que nenhuma sessão inicia; tentar o toque longo em um cartão bloqueado e confirmar que abre a edição daquele item sem iniciar sessão. Reconceder o Acesso ao uso e voltar à lista normal.
10. Iniciar uma sessão sem arquivo tocando em um passatempo disponível. Cronometrar: o ReadEra deve abrir normalmente (retomando o estado anterior, sem seletor e sem nova instância forçada) em até 2 segundos; conferir a notificação inicial “Sessão iniciada” com som padrão e vibração leve (com vibração do aparelho ativa e fora de Não perturbe) e a notificação persistente “Sessão ativa · 0 min”, sem botões. Permanecer no ReadEra por pelo menos 6 minutos e conferir a atualização da notificação persistente a cada minuto e o aviso “Bloco de 5 min concluído” no múltiplo configurado.
11. Sair do ReadEra para a tela inicial do Android e conferir que, em até 5 segundos, a notificação persistente desaparece e surge “Sessão registrada: X min” com som padrão. Abrir o `sessoes.csv` na pasta escolhida e conferir a linha nova com `aplicativo` = `ReadEra`, `atividade` conforme o nome exibido do passatempo (vazio quando não havia nome personalizado), timestamps UTC com milissegundos, `duracao_segundos` inteiro ≥ 60 e ausência de `PastimeId`, URI ou nome de arquivo.
12. Iniciar uma sessão tocando em um passatempo com arquivo vinculado sintético. Conferir que o ReadEra recebe o arquivo e abre (ou registrar se o ReadEra importar/duplicar o arquivo em vez de abrir na leitura). Repetir com arquivos sintéticos dos tipos EPUB, MOBI e PDF na medida do possível, registrando o comportamento observado; em pelo menos uma sessão com arquivo, permanecer 1 minuto ou mais e sair para a tela inicial para conferir o registro da linha no CSV com o nome personalizado correto.
13. Testar encerramentos e descarte: iniciar uma sessão e sair do ReadEra em menos de 60 segundos; conferir que nenhuma linha foi acrescentada ao CSV, que a notificação persistente sumiu e que não houve notificação final. Iniciar outra sessão, permanecer pelo menos 1 minuto e bloquear a tela pelo botão de energia; conferir que a sessão encerra, a notificação final aparece e o CSV recebe a linha com a duração até o bloqueio. Repetir trocando para outro app e voltando para a tela inicial.
14. Abrir o Histórico e conferir que a tela abre com “Dia” selecionado e que as sessões registradas aparecem no período corrente com os nomes gravados no CSV; alternar Dia/Semana/Mês e conferir que não há erro de leitura e que “Exportar” habilita com dados. Voltar à Início.
15. Com as notificações negadas nas configurações do Android, retornar ao Retome e conferir o aviso inline na Início; iniciar uma sessão e confirmar que ela ainda inicia e registra no CSV, mesmo sem os avisos visíveis; reativar as notificações ao final.
16. Desativar o ReadEra nas configurações do Android e retornar ao Retome: conferir que o passatempo aparece com o chip “App indisponível”, que o toque abre “Passatempo indisponível” com “Editar”/“Cancelar” sem iniciar sessão e que o formulário mostra o apoio de app indisponível. Reativar o ReadEra e conferir que o passatempo volta a ficar disponível.

## Resultado esperado

- O app funciona sem internet, sem permissões amplas e sem serviço de acessibilidade; a lista de passatempos permite adicionar, editar e remover, incluindo o mesmo app com vários passatempos e nomes duplicados; o toque longo em qualquer cartão da Início abre a edição daquele passatempo sem iniciar sessão.
- Configurações abre sem flicker e permite escolher a aparência entre Sistema, Claro e Escuro, com aplicação imediata e persistência; o Histórico abre em Dia; a lista de passatempos fica centralizada verticalmente com o cartão agrupado no rodapé.
- O campo “Nome” respeita o limite de 60 caracteres após trim, fica vazio quando não há personalização, é preenchido pelo nome do arquivo sem a extensão, não sobrescreve digitação manual no formulário atual, acompanha a troca de arquivo após reabrir e é limpo ao desvincular.
- Sem Acesso ao uso nenhum cartão inicia sessão e o bloqueio é visível; notificações negadas não impedem a sessão e mostram o aviso com ação.
- Tocar em um passatempo disponível inicia a sessão antes de abrir o app e abre o ReadEra em até 2 segundos, com ou sem o arquivo vinculado, sem seletor de apps; app ou arquivo indisponível não inicia sessão nem cria registro fantasma.
- Notificações inicial, persistente, de bloco e final seguem textos, sons, vibração leve na inicial, minutos arredondados para baixo, atualização ao menos por minuto, avisos nos múltiplos de N e ausência de botões na persistente.
- Encerramento ao sair do app-alvo, trocar de app, ir para a tela inicial ou bloquear a tela ocorre em até 5 segundos, com duração real; sessões < 60 s são descartadas sem CSV nem notificação final; sessões ≥ 60 s geram exatamente uma linha válida no CSV com os nomes gravados no início.
- Apenas uma sessão fica ativa por vez e pendências/serviços de etapas anteriores não bloqueiam o start.

## Checklists

### Segurança

- [ ] O app não pede permissão de internet, serviço de acessibilidade nem armazenamento amplo; usa apenas Acesso ao uso, notificações e SAF (pasta do CSV e arquivo vinculado).
- [ ] O `<queries>` não é usado para acessar conteúdo de apps; nomes e ícones vêm do sistema em runtime.
- [ ] Nenhum conteúdo de leitura, página, título de livro real ou tela do ReadEra é exibido, registrado ou enviado; nenhum arquivo é copiado ou lido pelo Retome.
- [ ] O CSV contém apenas `aplicativo,atividade,inicio,fim,duracao_segundos` e dados sintéticos/de teste; nenhum URI, nome de arquivo, `PastimeId` ou `sessoes.csv` real foi adicionado ao repositório.
- [ ] Logs, relatórios e capturas não expõem URI, nome de arquivo, nome personalizado real ou segredos.
- [ ] O app funciona sem internet e sem telemetria; permissões de arquivo são apenas de leitura e a permissão da pasta do CSV não é afetada.

### Visual

- [ ] Boas-vindas (`01`), Configurações (`07`), Início lista (`08`), Início vazio (`09`), Início bloqueado (`10`), Passatempos (`11`) e Adicionar passatempo preenchido (`12`) correspondem ao contrato `docs/02-interfaces.md` e às imagens em claro e escuro; nas imagens `07`, `08`, `10` e `12`, geradas antes dos ajustes do Marco 01, vale o contrato textual (seção “APARÊNCIA”, centralização vertical/cartão no rodapé, contador “N/60” e toque longo).
- [ ] Estados sem imagem (permissões negadas/concedidas, carregando, erro, aviso de notificações, formulário vazio/edição, picker, diálogos e confirmações) seguem o contrato textual.
- [ ] Caco aparece apenas nos lugares previstos; ícone do passatempo é o do app de destino, com fallback quando indisponível.
- [ ] Textos em pt-BR, alvos de toque mínimos de 48 dp, contraste legível, rolagem em fonte ampliada e ausência de cortes ou reticências em ações/status.
- [ ] Notificações do sistema exibem os textos corretos e sem botões de ação na persistente.

### Regressão

- [ ] Fluxos críticos de permissões/boas-vindas, Configurações (intervalo e pasta), CSV/Histórico/exportação básicos e tema/ícone continuam funcionando; `docs/testes/regressao.md` será consultado quando existir.
- [ ] Nenhum teste ou gate foi removido ou enfraquecido para fazer a etapa passar.

## Tabela de resultado por execução

| Execução | Commit/build testado | Resultado | Achados |
|---|---|---|---|
| 1 | Etapa 06 — commit `132a394` (build debug `1.0`, branch `etapa-06`) | [ ] aprovado [ ] reprovado | [achados] |
