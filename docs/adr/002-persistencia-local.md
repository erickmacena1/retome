# 002 — Persistência local em CSV, DataStore e arquivos internos

- **Data:** 2026-12-22
- **Status:** Vigente

## Contexto

A especificação exige um único CSV `sessoes.csv` em pasta configurável via SAF (ou armazenamento interno), exportável e legível por outras aplicações. Também há preferências pequenas, um checkpoint da sessão por minuto e uma fila de sessões pendentes que precisam sobreviver a falhas e desligamentos.

## Decisão

- O CSV é a fonte de verdade das sessões e usa o formato internacional definido em `docs/01-especificacao.md` (UTF-8, vírgula, RFC 4180, ISO 8601 UTC com milissegundos, `inicio` como identificador natural).
- Configurações ficam em DataStore Preferences.
- Checkpoint da sessão ativa e fila de pendências ficam em arquivos JSON internos escritos de forma atômica com kotlinx.serialization, no armazenamento interno do app.
- A escrita no CSV é serializada e as pendências são gravadas em ordem de `inicio`, antes da sessão atual.

## Alternativas avaliadas

- **Room/SQLite + exportação CSV:** duplicaria a fonte de verdade e exigiria sincronização/migração entre banco e CSV, além de mais dependências. Rejeitado.
- **Usar somente o CSV para tudo:** não é adequado para preferências, checkpoint de minuto a minuto e fila de pendências; aumentaria risco de corromper o arquivo final. Rejeitado.
- **SharedPreferences para todas as configurações:** funciona, mas é menos reativo e menos adequado a atualizações concorrentes que DataStore. Rejeitado para configurações.
- **Banco em nuvem ou arquivo remoto:** o app é offline e sem conta; fora de escopo. Rejeitado.

## Consequências

- Não há banco relacional nem migrações de schema; o parser/escritor de CSV e a atomicidade dos arquivos internos ficam sob responsabilidade do app e devem ser bem testados.
- O CSV pode ser lido diretamente por Python, Sheets, Excel e outras ferramentas.
- Sessões pendentes não entram no Histórico nem na exportação até serem gravadas com sucesso.
- Apenas AndroidX DataStore e kotlinx.serialization são adicionados como dependências de dados.
