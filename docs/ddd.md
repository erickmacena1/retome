# Linguagem ubíqua — Retome

Versão: 0.5 — 2026-12-27

Glossário dos termos do domínio e seus nomes no código. Regras, estados, persistência e critérios ficam em `docs/01-especificacao.md`, `docs/02-interfaces.md` e `docs/03-arquitetura.md`; o `plan.md` é temporário e será removido após a incorporação dos itens.

| Termo | Nome no código | Significado |
|---|---|---|
| Passatempo | `Pastime` | Item configurado pelo usuário que aparece na lista e é executado ao tocar. |
| Identificador do passatempo | `PastimeId` | Identificador local e estável do passatempo, independente do app de destino. |
| Regras do passatempo | `PastimeRules` | Validações e transformações puras de nome, exibição, preenchimento pelo arquivo e desvínculo. |
| Repositório de passatempos | `PastimeRepository` | Fonte local da lista versionada de passatempos e ponto de acesso à migração. |
| Migração de passatempos | `PastimeMigration` | Conversão idempotente das preferências antigas para um passatempo do app antigo quando há sinal de uso/configuração. |
| App de destino | `TargetApp` (derivado) | Aplicativo Android escolhido para ser aberto pelo passatempo; persistido pelo `targetPackage`. |
| Pacote do app de destino | `targetPackage` | `packageName` Android do app escolhido. |
| Rótulo do app | `appLabel` | Nome do app obtido do Android em tempo de execução. |
| Nome personalizado | `customName` | Nome opcional do passatempo; no CSV aparece na coluna `atividade`, nome histórico do schema. |
| Nome exibido | `displayName` | `customName` quando preenchido; caso contrário, `appLabel`. |
| Arquivo vinculado | `LinkedFile` | Arquivo de leitura opcional associado ao passatempo, referenciado por URI de conteúdo. |
| URI do arquivo | `LinkedFile.uri` | URI `content://` com permissão persistente de leitura. |
| Nome do arquivo | `LinkedFile.fileName` | Nome exibido pelo provedor ou último segmento da URI como fallback. |
| Tipo do arquivo | `LinkedFile.mimeType` | MIME usado para abrir o arquivo no app de destino; pode ser desconhecido. |
| Ícone do passatempo | `PastimeIcon` (derivado) | Ícone do app de destino obtido do Android; na V1 não há ícone próprio. |
| Disponibilidade | `PastimeAvailability` | Estado derivado em tempo de execução (app, arquivo e tipo), não persistido. |
| Executar passatempo | `StartSessionForPastime` | Validar disponibilidade, iniciar a sessão e abrir o app, com ou sem o arquivo vinculado. |
| Abertura do app de destino | `TargetAppLauncher` | Executa a intent normal ou `ACTION_VIEW` com arquivo no pacote de destino e reporta falha de abertura. |
| Sessão | `Session` | Período monitorado pelo Retome; no máximo uma sessão ativa por vez. |
