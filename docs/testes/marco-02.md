# Roteiro de teste humano — Marco 02

> Roteiro do Marco 02 (Etapa 06 — histórico, exportação e acabamento), com regressão dos fluxos críticos das etapas anteriores, incluindo recuperação de sessão. Executar no aparelho Samsung real com Android 16 e ReadEra instalado, usando dados sintéticos ou de teste. Registrar os resultados na tabela ao final.

## Passos

1. Instalar o build de debug da etapa no aparelho e abrir o Retome; conferir que o app abre na Início (ou nas Boas-vindas, se os dados foram limpos) e que as permissões e o nome permanecem coerentes após retomar o app.
2. Preparar o Histórico vazio: escolher em Configurações uma pasta de teste vazia (ou remover o `sessoes.csv` de teste antes de abrir o app) e abrir “Histórico”. Conferir o estado vazio com ilustração do Caco, título “Nenhuma sessão registrada ainda”, texto de apoio, botão “Ir para o Início” e “Exportar” desabilitado.
3. Criar sessões de teste: em Configurações, definir intervalo `5 min`; na Início, definir o nome da atividade como `Leitura, "teste"` (com vírgula e aspas, dentro do limite de 40 caracteres); iniciar uma sessão, permanecer pelo menos 1 minuto no ReadEra e sair para a tela inicial. Repetir iniciando mais uma sessão com outro nome (por exemplo `Meu livro`) e sair para outro app. Conferir no CSV da pasta escolhida que as linhas têm escape correto para vírgula e aspas.
4. Abrir “Histórico” e conferir o estado com dados: resumo do período, total e quantidade de sessões, seção “Por atividade” com nome exibido e app como secundário quando houver nome personalizado, e lista de sessões agrupada por dia com horário de início em fuso local, nome exibido e duração. Conferir que totais e quantidade batem com as linhas do CSV.
5. Alternar o filtro segmentado “Dia”, “Semana” e “Mês” e conferir que o período corrente e os dados mudam sem recarregar o arquivo; confirmar que não há navegação para períodos passados nem gráficos. Conferir que sessões com menos de 1 minuto não aparecem.
6. Com dados carregados, tocar em “Exportar”; conferir que a folha de compartilhamento do Android abre, compartilhar (por exemplo, para o Files/Drive) e confirmar que o arquivo compartilhado tem o mesmo conteúdo do `sessoes.csv` atual. Cancelar uma segunda abertura da folha e confirmar que o CSV não mudou. Conferir que “Exportar” fica desabilitado em vazio, carregando e erro.
7. Testar erro de leitura: em Configurações, escolher uma pasta de teste, sair do app e remover/renomear a pasta ou o `sessoes.csv` pelo gerenciador de arquivos (ou revogar o acesso à pasta, se disponível); voltar ao Histórico e conferir o painel de erro com “Tentar novamente” e “Abrir Configurações”, “Exportar” desabilitado e ausência do filtro segmentado. Tocar em “Abrir Configurações” e escolher uma pasta válida; voltar ao Histórico e conferir que os dados carregam.
8. Testar recuperação após interrupção: iniciar uma sessão, permanecer pelo menos 2 minutos no ReadEra e desligar/reiniciar o aparelho sem encerrar a sessão pelo fluxo normal. Depois de ligar, abrir o Retome; conferir que a sessão ativa órfã foi recuperada com o último checkpoint como fim, que o CSV recebeu uma linha com duração em múltiplos de 60 segundos e que não há sessão duplicada. Repetir com uma sessão curta (iniciar e reiniciar antes de completar 1 minuto) e conferir que ela não é registrada.
9. Opcionalmente, simular falha de gravação removendo a pasta escolhida durante uma sessão ativa: conferir a notificação “Não foi possível registrar a sessão”, o cartão inline em Configurações com a quantidade de pendências, “Tentar novamente” e “Escolher outra pasta”, e que uma nova sessão continua podendo ser iniciada. Restaurar a pasta/efetuar nova tentativa e confirmar que a pendência é gravada e removida da contagem.
10. Regressão do fluxo principal: com o intervalo de `5 min`, iniciar sessão, conferir notificação inicial, persistente com “0 min” e atualização, aviso “Bloco de 5 min concluído” ao completar o bloco, saída do ReadEra com notificação final e linha no CSV; conferir descarte de sessão com menos de 1 minuto e bloqueio de tela encerrando a sessão.
11. Revisar Configurações e Histórico em tema claro e escuro, nas larguras de 360–430 dp (ou ajustando zoom/fonte do sistema) e com fonte ampliada: conferir rolagem vertical, ausência de cortes, alvos de toque, contraste, rótulos de acessibilidade e foco visível. Conferir o aviso de notificações na Início com a permissão negada e o estado bloqueado sem Acesso ao uso.

## Resultado esperado

- Histórico funciona nos estados carregando, vazio, erro e dados; Dia/Semana/Mês correspondem aos períodos correntes no fuso local e os totais conferem com o CSV.
- “Por atividade” e a lista preservam os nomes gravados em cada sessão, inclusive nomes antigos após alterações posteriores; durações e totais são formatados em minutos inteiros arredondados para baixo.
- “Exportar” só habilita com dados e compartilha o mesmo conteúdo do `sessoes.csv` atual via folha do Android, sem alterar o arquivo.
- Erro de leitura mostra as ações previstas e permite recuperar escolhendo outra pasta; pendências de gravação não bloqueiam sessões nem abrem popups.
- Recuperação após desligamento/reinício registra a sessão até o último checkpoint em múltiplos de 60 segundos ou descarta corretamente; não duplica linhas.
- Telas e estados respeitam `docs/02-interfaces.md` e as imagens de referência em claro/escuro, com acessibilidade e responsividade de 360 a 430 dp.

## Checklists

### Segurança

- [ ] O app não pede permissão de internet, serviço de acessibilidade nem armazenamento amplo; usa apenas Acesso ao uso, notificações e pasta via seletor do Android.
- [ ] Nenhum conteúdo de leitura, título de livro, página ou tela do ReadEra é exibido, registrado ou enviado.
- [ ] O CSV contém apenas `aplicativo,atividade,inicio,fim,duracao_segundos` e dados sintéticos/de teste; nenhum `sessoes.csv` real foi adicionado ao repositório.
- [ ] Pendências não gravadas não aparecem no Histórico nem são incluídas na exportação; o compartilhamento só ocorre por ação explícita do usuário.
- [ ] O app funciona sem internet e sem telemetria; nenhum segredo aparece em logs, interface ou arquivos temporários.

### Visual

- [ ] Histórico vazio e com dados correspondem às referências `05` e `06` e ao contrato textual, em claro e escuro.
- [ ] Estados carregando, erro de leitura, troca de período, Configurações com erro de escrita e conflito de pasta seguem o contrato textual.
- [ ] Boas-vindas, Início, Início bloqueada, diálogo de nome e Configurações continuam conformes às referências `01` a `04` e `07` em claro e escuro.
- [ ] Caco aparece apenas nos lugares previstos (Boas-vindas, vazio do Histórico e cabeçalho da Início), na tinta correta de cada tema.
- [ ] Textos em pt-BR, alvos de toque mínimos de 48 dp, contraste legível, rolagem em fonte ampliada e ausência de cortes ou reticências em ações/status.

## Tabela de resultado por execução

| Execução | Commit/build testado | Resultado | Achados |
|---|---|---|---|
| 1 | [preencher] | [ ] aprovado [ ] reprovado | [achados] |
