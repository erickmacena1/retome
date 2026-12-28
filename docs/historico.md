# Histórico

Registro cronológico curto: 2 a 4 linhas por etapa concluída e 3 a 6 linhas por ciclo concluído (o que foi entregue, referência à tag `marco-NN` ou ao ciclo e data). Documento de consulta; não leia na abertura da sessão. Sem hashes.

## Entradas

- 2026-12-22 — Ciclo inicial (projeto novo): definição do produto, especificação v1.0, interfaces e marca, arquitetura local, stack/ADRs 001–005, qualidade, plano de 6 etapas e ferramentas de verificação.
- 2026-12-22 a 2026-12-24 — Preparação: setup Android/Gradle, CI, gates, pre-commit, ruleset `main-protegida`, skills externas e prompts de execução das Etapas 01–06.
- 2026-12-24 — Etapa 01: fundação visual (tema e tokens “Papel e tinta”, tipografia Plus Jakarta Sans, ícones vetoriais e ícone adaptativo); as Etapas 02–06 ainda não foram executadas.
- 2026-12-27 — Ciclo 01 (planejamento): especificação v1.3, contrato visual v1.2, ADR 006/arquitetura/tecnologias/qualidade, Etapas 02–08 e roteiros, prompts de execução; branch `ciclo-01` publicada e protegida por `ciclos-protegidos`, `main` linearizada sem merges.
- 2026-12-27 — Ciclo 01, Etapa 02: fundação (navigation-compose 2.9.8 e lockfiles, `<queries>` restritas, DataStore com chaves v1, permissões de Acesso ao uso/notificações), navegação inicial, Boas-vindas e Configurações com intervalo e permissões; testes unitários, Compose e instrumentados; verificação visual em claro/escuro e 360–430 dp.
- 2026-12-27 — Ciclo 01, Etapa 03: modelo e regras puras de passatempo, repositório em chave JSON versionada no DataStore, migração idempotente v1, integrações de catálogo/ícones/disponibilidade/MIME/aceite/permissões persistentes/metadados/abertura e fixture com `ACTION_VIEW` e variantes; testes unitários e instrumentados no emulador API 36.
- 2026-12-28 — Ciclo 01, Etapa 04: telas de Início (lista, vazio, bloqueado, carregando, erro e aviso), Passatempos, formulário adicionar/editar, Escolher app, diálogos e seletor de arquivo via `ACTION_OPEN_DOCUMENT` com permissão persistente; testes de ViewModel, Compose e instrumentados com fixture/DocumentsUI; verificação visual claro/escuro em 360–430 dp.
- 2026-12-28 — Ciclo 01, Etapa 05: repositório CSV `sessoes.csv` append-only e leitura tolerante, pasta configurável via SAF com permissão persistente e diálogo de conflito, seção “Pasta do CSV” em Configurações, tela de Histórico com períodos correntes e exportação via cache/`FileProvider`; testes unitários, Compose e instrumentados com SAF real, verificação visual claro/escuro em 360–430 dp e gates rápido/completo.
