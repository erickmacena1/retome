# Roteiro de teste humano — Marco 01

> Roteiro do Marco 01 (Etapa 04 — sessão ativa, notificações e registro em CSV). Executar no aparelho Samsung real com Android 16 e ReadEra instalado, usando dados sintéticos ou de teste. Registrar os resultados na tabela ao final.

## Passos

1. Instalar o build de debug da etapa no aparelho e limpar os dados do Retome para testar a primeira abertura; abrir o app e conferir a tela de Boas-vindas.
2. Tocar em “Conceder acesso”, conceder o Acesso ao uso nas configurações do Android e retornar ao app; repetir com “Ativar notificações” e conceder notificações. Conferir os chips “Concedida” e o botão “Começar” habilitado.
3. Ainda nas Boas-vindas, revogar o Acesso ao uso e retornar ao app para confirmar que “Continuar”/“Começar” fica desabilitado; conceder novamente e avançar para a Início.
4. Na Início, tocar no lápis, digitar `Meu livro` e salvar; conferir que o título do cartão mudou e que o nome do app (ReadEra) aparece como linha secundária. Abrir o diálogo novamente, conferir que “Cancelar” não altera e testar campo vazio voltando ao nome do app; salvar `Meu livro` novamente.
5. Abrir Configurações, ajustar o intervalo dos blocos para `5 min` usando um dos botões −/+ ou a entrada direta; testar um valor inválido (por exemplo `4` ou `121`) e confirmar o erro inline sem salvamento; voltar ao valor válido e sair do campo.
6. Em Configurações, tocar em “Escolher pasta” e escolher uma pasta de teste, por exemplo `Downloads/Retome`; se já existir um `sessoes.csv` nela, testar “Cancelar” (mantém a pasta atual) e depois “Substituir” (copia o arquivo atual sobre o existente). Confirmar que a pasta escolhida aparece na tela.
7. Voltar à Início e tocar no cartão do passatempo. Cronometrar: o ReadEra deve abrir normalmente e o Retome deve ter iniciado a sessão antes de abri-lo. Conferir a notificação “Sessão iniciada” com som padrão e vibração leve e a notificação persistente “Sessão ativa · 0 min”, sem botões de ação.
8. Permanecer no ReadEra por pelo menos 6 minutos (ou usar o intervalo de teste de 5 min). Conferir que a notificação persistente atualiza para “1 min” e seguintes e que o aviso “Bloco de 5 min concluído” aparece com som padrão no múltiplo configurado.
9. Sair do ReadEra para a tela inicial do Android; em até 5 segundos a notificação persistente deve desaparecer e surgir “Sessão registrada: X min” com som padrão. Abrir o gerenciador de arquivos na pasta escolhida e conferir uma linha nova no `sessoes.csv` com cabeçalho correto, `ReadEra`, `Meu livro`, timestamps UTC com milissegundos e `duracao_segundos` igual ao tempo decorrido, maior ou igual a 60.
10. Iniciar uma nova sessão a partir da Início, abrir o ReadEra e sair imediatamente (menos de 60 segundos). Conferir que nenhuma linha foi acrescentada ao CSV, que a notificação persistente sumiu e que não houve notificação final.
11. Iniciar outra sessão, permanecer pelo menos 1 minuto e bloquear a tela pelo botão de energia; conferir que a sessão encerra, a notificação final aparece, o CSV recebe a nova linha e o `duracao_segundos` corresponde ao tempo até o bloqueio. Repetir saindo do ReadEra para outro app (troca de app) e para a tela inicial.
12. Negar a permissão de notificações nas configurações do Android e retornar ao Retome: conferir o aviso inline não dispensável na Início com ação “Ativar”; iniciar uma sessão e confirmar que ela ainda inicia e registra no CSV, mesmo sem os avisos visíveis. Reativar as notificações ao final.

## Resultado esperado

- Abertura em até dois toques a partir da tela inicial do Android: abrir o Retome e tocar no cartão; o cartão bloqueado nunca inicia sessão.
- Abertura normal do ReadEra em até 2 segundos após o toque, sem nova instância forçada.
- Notificações com textos, sons, vibração leve na inicial, minutos arredondados para baixo, atualização ao menos por minuto, avisos nos múltiplos de N e ausência de botões na persistente.
- Encerramento em até 5 segundos ao sair do app-alvo, trocar de app, ir para a tela inicial ou bloquear a tela, com cálculo de duração real.
- Sessões com 60 segundos ou mais geram exatamente uma linha válida no CSV; sessões com menos de 60 segundos não geram linha, nem notificação final, e não deixam a notificação persistente.
- Nenhuma sessão é bloqueada por notificações negadas; o aviso na Início permanece visível e leva à ativação.
- Apenas uma sessão ativa por vez.

## Checklists

### Segurança

- [ ] O app não pede permissão de internet, serviço de acessibilidade nem armazenamento amplo; usa apenas Acesso ao uso, notificações e pasta via seletor do Android.
- [ ] Nenhum conteúdo de leitura, título de livro, página ou tela do ReadEra é exibido, registrado ou enviado.
- [ ] O CSV contém apenas `aplicativo,atividade,inicio,fim,duracao_segundos` e dados sintéticos/de teste; nenhum arquivo `sessoes.csv` real foi adicionado ao repositório.
- [ ] O compartilhamento de tela/arquivos não expõe dados além do CSV; nenhum segredo ou credencial aparece em logs ou na interface.
- [ ] O app funciona sem internet e sem telemetria.

### Visual

- [ ] Boas-vindas, Início, Início bloqueada, diálogo de nome e Configurações correspondem a `docs/02-interfaces.md` e às imagens de referência `01` a `04` e `07` em claro e escuro.
- [ ] Aviso de notificações, chips de status, erros inline e estados de permissão seguem o contrato textual.
- [ ] Ícone do app no launcher corresponde à direção aprovada.
- [ ] Textos em pt-BR, sem cortes ou reticências em rótulos, alvos de toque mínimos de 48 dp e contraste legível.
- [ ] Notificações do sistema exibem os textos corretos e sem botões de ação na persistente.

## Tabela de resultado por execução

| Execução | Commit/build testado | Resultado | Achados |
|---|---|---|---|
| 1 | [preencher] | [ ] aprovado [ ] reprovado | [achados] |
