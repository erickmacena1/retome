# 002 — Persistência local em CSV, DataStore e arquivos internos

- **Data:** 2026-12-22
- **Status:** Vigente

## Contexto

A especificação exige um único CSV `sessoes.csv` em pasta configurável via SAF (ou armazenamento interno), exportável e legível por outras aplicações. Também há preferências pequenas, um checkpoint da sessão por minuto e sessões pendentes que precisam sobreviver a falhas e desligamentos sem bloquear o uso nem perder registros por causa de um arquivo corrompido.

## Decisão

- O CSV é a fonte de verdade das sessões e usa o formato internacional definido em `docs/01-especificacao.md` (UTF-8, vírgula, RFC 4180, ISO 8601 UTC com milissegundos, `inicio` como identificador natural).
- Configurações ficam em DataStore Preferences.
- O estado de sessões (checkpoint ativo e pendências) fica em arquivos JSON internos no diretório `filesDir/session-store/`, **um arquivo e um objeto JSON por sessão**, com nome derivado de `inicio` sanitizado (por exemplo, `2026-12-22T15-04-05.123Z.json`) e o campo `inicio` também dentro do objeto como identificador autoritativo. Cada objeto contém `schemaVersao`, `inicio`, `aplicativo`, `atividade`, `estado` (`ativa` ou `pendente`), `fim` ou `ultimoCheckpointEm` e `duracao_segundos`. Não há um arquivo único contendo uma lista de todos os checkpoints/pendências.
- Cada arquivo de sessão é escrito de forma atômica (arquivo temporário no mesmo diretório + substituição/rename), de modo que uma falha de escrita em um registro não corrompa os demais. Pode existir no máximo um arquivo `estado=ativa` (sessão única), mas podem existir vários arquivos `estado=pendente`; novos arquivos podem ser criados independentemente dos que já existem.
- Ao final de uma sessão com 60 segundos ou mais, o arquivo da sessão é atualizado para `estado=pendente` com `inicio`, `fim` e `duracao_segundos` completos; ao final com menos de 60 segundos, o arquivo é removido sem registro. Após a gravação confirmada no CSV, o arquivo correspondente é removido.
- O CSV é **append-only e nunca é reordenado**: o app só acrescenta linhas ao final. Antes de gravar a sessão atual, o gravador processa os arquivos pendentes válidos em ordem crescente de `inicio`; se algum pendente válido anterior não puder ser gravado, a sessão atual também é convertida em `pendente` e não é anexada. Assim, nunca há uma sessão mais nova gravada antes de uma pendência válida mais antiga, e não é necessário reordenar linhas já escritas.
- Um arquivo JSON inválido/corrompido é isolado (movido para `filesDir/session-store/quarentena/` ou marcado como corrompido) e não impede o processamento dos demais arquivos válidos nem o início de novas sessões; o problema fica visível apenas na quantidade de pendências/erro inline das Configurações, sem popup e sem bloquear o uso.
- Uma futura mesclagem de arquivos usa `inicio` como identificador natural para reconhecer duplicatas.

## Alternativas avaliadas

- **Room/SQLite + exportação CSV:** duplicaria a fonte de verdade e exigiria sincronização/migração entre banco e CSV, além de mais dependências. Rejeitado.
- **Usar somente o CSV para tudo:** não é adequado para preferências, checkpoint de minuto a minuto e pendências; aumentaria risco de corromper o arquivo final. Rejeitado.
- **Um único JSON com uma lista de checkpoints/pendências:** um erro de escrita ou corrupção nesse objeto poderia comprometer todos os registros; arquivos independentes isolam falhas e permitem novos checkpoints mesmo com pendências existentes. Rejeitado.
- **SharedPreferences para todas as configurações:** funciona, mas é menos reativo e menos adequado a atualizações concorrentes que DataStore. Rejeitado para configurações.
- **Banco em nuvem ou arquivo remoto:** o app é offline e sem conta; fora de escopo. Rejeitado.

## Consequências

- Não há banco relacional nem migrações de schema; o parser/escritor de CSV, a escrita atômica por arquivo e a ordenação por `inicio` ficam sob responsabilidade do app e devem ser bem testados.
- O CSV pode ser lido diretamente por Python, Sheets, Excel e outras ferramentas.
- Sessões pendentes não entram no Histórico nem na exportação até serem gravadas com sucesso.
- Apenas AndroidX DataStore e kotlinx.serialization são adicionados como dependências de dados.
- A ordenação é garantida sem reescrever o CSV: sessões mais novas esperam na fila se houver pendências válidas mais antigas; arquivos corrompidos são ignorados/quarentenados para não travar os demais.
