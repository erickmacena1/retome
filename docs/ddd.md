# Linguagem ubíqua — Retome

Versão: 0.2 (rascunho do ciclo 01) — 2026-12-27

Este arquivo é só um glossário do domínio para evitar ambiguidades no pedido de lista de atividades com arquivo vinculado. Regras detalhadas, estados, persistência e critérios de teste ficam no `plan.md`, na especificação e na arquitetura do projeto.

> **Atividade não é `Activity` do Android.** Neste projeto, **atividade** é o item configurado pelo usuário. No código, usar `ConfiguredActivity` e nunca `Activity` isolado. A coluna `atividade` do `sessoes.csv` guarda apenas o nome personalizado da sessão (`customName`), não a entidade inteira.

## Termos

| Termo em português | Significado | Nome no código |
|---|---|---|
| Atividade | Item configurado pelo usuário que aparece na lista e é executado ao tocar. Pode haver várias atividades para o mesmo app. | `ConfiguredActivity` |
| Identificador da atividade | Identificador local estável de uma atividade; não depende do pacote do app. | `ActivityId` |
| App de destino | Aplicativo Android escolhido para ser aberto pela atividade. | `TargetApp` (valor derivado), persistido como `targetPackage` |
| Pacote do app de destino | `packageName` Android do app escolhido. | `targetPackage` |
| Rótulo do app | Nome do app obtido do Android em tempo de execução; usado como fallback quando não há nome personalizado e quando o app fica indisponível. | `appLabel` |
| Nome personalizado | Nome opcional da atividade, editável pelo usuário; não é o nome do app nem o nome da `Activity` Android. | `customName` |
| Nome exibido | Nome mostrado na interface: `customName` se existir; senão, `appLabel`. | `displayName` |
| Arquivo vinculado | Arquivo de leitura opcional associado à atividade por URI de conteúdo; o Retome não copia nem lê o conteúdo. | `LinkedFile` |
| URI do arquivo | URI `content://` com permissão persistente de leitura concedida pelo seletor do Android. | `LinkedFile.uri` |
| Nome do arquivo | Nome exibido pelo provedor (`OpenableColumns.DISPLAY_NAME`) ou último segmento da URI como fallback. | `LinkedFile.fileName` |
| Tipo do arquivo | MIME resolvido para abrir o arquivo no app de destino; pode ser desconhecido. | `LinkedFile.mimeType` |
| Ícone da atividade | Na V1, sempre o ícone do app de destino obtido do Android; não há ícone próprio nem imagem personalizada. | `ActivityIcon` (derivado) |
| Disponibilidade | Estado calculado em tempo de execução (app instalado/habilitado, arquivo acessível, tipo aceito), não persistido. | `ActivityAvailability` |
| Executar atividade | Tocar no item: validar disponibilidade, iniciar a sessão e abrir o app, com ou sem o arquivo vinculado. | caso de uso `StartSessionForActivity` |
| Sessão | Período monitorado pelo Retome, com no máximo uma sessão ativa por vez; o CSV continua com o schema atual. | `Session` |

## Ambiguidades que valem lembrar

- **Atividade × Activity Android × coluna `atividade` do CSV:** são três coisas diferentes; ver aviso acima.
- **Mesmo app, várias atividades:** a identidade é o `ActivityId`, não o pacote; duplicar app, nome ou arquivo é permitido.
- **Nome automático pelo arquivo:** selecionar ou trocar o arquivo atualiza o nome para o nome do arquivo sem a extensão final, limitado a 40 caracteres após `trim`. Se o usuário digitou um nome manualmente no formulário antes de escolher o arquivo, essa digitação não é sobrescrita; a origem do nome não é persistida. Ao reabrir uma atividade e trocar o arquivo, o nome acompanha o novo arquivo.
- **Desvincular arquivo:** remove o vínculo e a permissão do arquivo, limpa o `customName` e o nome exibido volta a ser o do app.
- **V1 e ícones:** o ícone é sempre o do app de destino; ícones predefinidos e imagem personalizada ficam para o futuro.
- **CSV inalterado:** sessões continuam gravando apenas `aplicativo` (rótulo do app) e `atividade` (nome personalizado); não entram `ActivityId`, URI nem nome do arquivo. Por isso, duas atividades do mesmo app com o mesmo nome aparecem agrupadas no Histórico.
- **Dados antigos:** a versão anterior pode ter um único passatempo salvo; havendo qualquer sinal de uso/configuração antiga (boas-vindas concluídas, CSV ou pasta escolhida, ou nome salvo), a migração cria uma `ConfiguredActivity` do app antigo sem arquivo. Instalação nova começa com a lista vazia. O ReadEra era apenas o app de teste/padrão de build da v1, não o aplicativo padrão do produto.
