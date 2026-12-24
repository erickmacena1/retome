# Prompt de revisão

> Execute em contexto limpo, em sessão independente, depois de um marco aprovado ou quando eu solicitar.

## Objetivo

Revisar as mudanças da etapa indicada no início da sessão (NN) ou do marco correspondente contra os critérios de aceite, os requisitos (IDs) e os quality gates, sem executar nem corrigir a etapa.

## Escopo da revisão

- Ler `AGENTS.md`, `PROGRESS.md`, as instruções compartilhadas referenciadas no `AGENTS.md`, a seção da etapa em `docs/06-plano-de-etapas.md`, o prompt `docs/prompts/etapa-NN.md`, os documentos e seções relevantes e as mudanças no Git (commits, branch e PR).
- Verificar aderência aos critérios de aceite e requisitos (RF/RNF) da etapa; segurança, privacidade e permissões mínimas; qualidade do código; cobertura de testes; gates, checks obrigatórios do PR e verificação visual (quando houver interface).
- Em etapa de marco, conferir o roteiro `docs/testes/marco-NN.md`, o resultado da validação humana e as evidências de regressão; comparar capturas com `docs/design/telas/` e com o contrato textual de `docs/02-interfaces.md`.
- Informar o que foi efetivamente verificado e o que não foi, incluindo comandos/checks executados e limitações do ambiente.

## Regras

- Liste os achados por prioridade (bloqueante, alto, médio, baixo), com evidência e referência de arquivo/linha quando possível.
- NÃO corrija nada sem minha aprovação.
- Não invente requisitos nem altere o escopo ou o plano de etapas.
- Responda em português do Brasil, de forma curta e direta.
