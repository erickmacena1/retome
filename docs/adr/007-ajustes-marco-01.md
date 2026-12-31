# 007 — Limite do nome do passatempo e preferência de aparência

- **Data:** 2026-12-31
- **Status:** Vigente

## Contexto

A validação humana do Marco 01 (issue #11) alterou o limite do nome personalizado registrado no ADR 006 e introduziu a escolha manual de aparência nas Configurações. As demais correções e mudanças de comportamento do Marco 01 são de interface, teste ou contrato e ficam nos documentos vivos correspondentes.

## Decisão

- Substituir o limite de 40 caracteres do ADR 006 por 60 caracteres Unicode após remover espaços das pontas em `PastimeRules`, mantendo as demais regras de nome do ADR 006. Não há migração de dados nem mudança no CSV ou no modelo de passatempo.
- Guardar a preferência de aparência em uma chave nova do DataStore Preferences (`aparencia`), com os valores `sistema` (padrão), `claro` e `escuro`, aplicada imediatamente em todo o app e persistida entre aberturas. O padrão `sistema` continua seguindo o tema do Android; a interface da escolha fica no contrato de `docs/02-interfaces.md`.
- As demais decisões do ADR 006 permanecem válidas e são confirmadas: CSV `aplicativo,atividade,inicio,fim,duracao_segundos` sem `PastimeId`/URI/nome de arquivo; passatempos em chave JSON versionada no DataStore Preferences na ordem de criação; arquivo vinculado por SAF de leitura com permissão persistente, sem copiar nem ler conteúdo; reconciliação de permissões persistentes sem afetar a pasta do CSV; disponibilidade derivada em runtime; migração idempotente da v1 preservando preferências; erro de leitura de JSON sem sobrescrita silenciosa; `<queries>` restrito a `MAIN`/`LAUNCHER` e `VIEW` de `content`; dependências fixadas do ciclo 01.
- Não há dependência nem permissão nova.

## Alternativas avaliadas

- **Manter 40 caracteres ou reduzir para 20:** rejeitado; o limite de 40 dificultava nomes descritivos e o usuário definiu 60 caracteres.
- **Tema apenas seguindo o sistema:** rejeitado para esta versão; o usuário quer alternar Claro/Escuro. **Switch “Modo escuro” sem “Sistema”:** rejeitado porque perderia o acompanhamento do tema do Android; `sistema` permanece como padrão.
- **Novo armazenamento ou dependência para a aparência:** rejeitado; uma chave no DataStore Preferences já existente atende sem dependência nova.

## Consequências

- Nomes já salvos com até 40 caracteres continuam válidos; o contador e os testes passam a usar “N/60”.
- O valor padrão `sistema` preserva o comportamento atual para quem não escolher uma aparência.
- Sem migração de dados, sem alteração de CSV/schema e sem novas dependências ou permissões.
