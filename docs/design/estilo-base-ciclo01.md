# Estilo base — Retome (ciclo 01)

> Modo evolução, ciclo 01. Base: `docs/design/estilo-base.md`. Só o que muda neste ciclo está abaixo; identidade, paleta, tipografia, grade, raios, componentes e acessibilidade não citados permanecem iguais ao estilo base anterior.

## O que mudou

- A Início passa a listar passatempos em cartões; saem o cartão de destaque único, o título hero 32/36, o chip de blocos e o lápis de editar nome na Início (e o diálogo de nome).
- Cabeçalho da Início ganha ação textual “Editar” à direita; editar/remover ficam na tela “Passatempos”.
- Novos componentes: cartão de passatempo, cartão de gestão de passatempo, painel de alerta bloqueante, campo de seleção de app, seção de formulário, cartão de arquivo vinculado e ações inferiores do formulário.
- Semântica de cor ampliada: indisponibilidade de app/arquivo/tipo e erro usam `danger`/`dangerTint`; pendência e atenção usam `warning`/`warningTint`.
- O Caco passa a aparecer também no estado vazio da Início; continua ausente de Passatempos, formulário, seleção de app, diálogos, erros, carregamento e Configurações.
- Rótulos de acessibilidade atualizados; a regra do lápis é removida.

## Componentes alterados e novos

- **Cabeçalho da Início:** símbolo pequeno do Caco + wordmark “Retome” à esquerda; ação textual “Editar” à direita (alvo de 48 dp, rótulo “Editar passatempos”), visível quando há passatempos e a leitura das configurações terminou.
- **Cartão de passatempo (Início):** `surface`, raio 16 dp, borda 1 dp `border`, padding 16 dp, altura mínima 72 dp; ícone do app de 40 dp (fallback genérico em `surfaceMuted`/`outline`); nome exibido 16/22 sp peso 600 em até duas linhas; nome do app em 13/18 sp `textMuted` quando há nome personalizado; chip de problema de 28 dp (`dangerTint`/`onDangerTint`, ícone de 16 dp + texto 13/18 sp peso 600); `arrow_forward` 24 dp em `text` se disponível, `chevron_right` em `textMuted` se com problema. O cartão inteiro inicia a sessão; não contém lápis, lixeira, menu nem botão de confirmação. Bloqueado por Acesso ao uso: visível, sem setas e sem iniciar sessão.
- **Cartão de gestão (Passatempos):** mesma identificação do cartão de passatempo; rodapé com ações de texto “Editar” em `accent` e “Remover” em `danger`, 16/20 sp peso 600, alvo de 48 dp, 8 dp entre elas, alinhadas à direita. O cartão não é acionável por inteiro.
- **Painel de alerta bloqueante:** `surface`, raio 16 dp, borda 1,5 dp `warning` (pendente) ou `danger` (negado), padding 16–20 dp; chip de status de 28 dp com ícone + texto, corpo 14/20 sp, botão primário de 52 dp e link de texto de 48 dp. Diferente do aviso inline, bloqueia o início de sessão.
- **Campo de seleção de app:** cartão `surface`, raio 12 dp, borda 1 dp `border`, altura mínima 64 dp, padding horizontal de 16 dp; ícone do app de 40 dp, nome do app em 16/22 sp peso 600 e `chevron_right` em `textMuted`; alvo de toque inteiro.
- **Seção de formulário:** rótulo 13/18 sp peso 600 em `textMuted` com etiqueta em caixa alta 12/16 sp peso 700 à direita (“OBRIGATÓRIO” ou “OPCIONAL”).
- **Cartão de arquivo vinculado:** `surface`, raio 12 dp, borda 1 dp `border`, padding 16 dp; sem arquivo: ícone de clipe, “Nenhum arquivo vinculado” e ação “Escolher arquivo”; selecionado: ícone de arquivo, nome em 16/22 sp peso 600 (até duas linhas) e ações “Trocar” e “Desvincular” em `accent` (48 dp, 8 dp entre elas).
- **Ações inferiores do formulário:** barra fixa acima da área segura com “Cancelar” (secundário) e “Salvar” (primário), lado a lado, 52 dp, 12 dp entre eles; “Salvar” desabilitado sem app ou com erro bloqueante de arquivo.
- **Dialog:** ação destrutiva preenchida em `danger`/`onDanger` (ex.: “Remover”, “Descartar”).
- **Removidos:** cartão de destaque da Início, diálogo de edição de nome (tela 04) e lápis correspondente.

## Tipografia, conteúdo e acessibilidade

- Título de estado vazio (Início e Histórico): 20/26 sp, peso 700.
- Nome exibido do passatempo: até duas linhas; nomes de app e de arquivo: até duas linhas, com reticências apenas se excederem, mantendo o nome completo em acessibilidade; nunca truncar rótulos de ação ou status.
- Rótulos: cabeçalho “Editar passatempos”; cartão disponível “Iniciar sessão de [nome exibido]”; cartão com problema “[nome exibido], indisponível: [motivo]”, motivo “App indisponível”, “Arquivo indisponível” ou “Tipo não aceito”, com ação “Toque para saber mais”; cartão bloqueado “[nome exibido], indisponível: Acesso ao uso pendente” (ou “negado”), sem ação de início; gestão “Editar [nome exibido]” e “Remover [nome exibido]”; “Escolher app” anuncia o estado “Selecionado”; ações de arquivo incluem o nome do arquivo; erros e avisos inline são anunciados.

## Bloco de mudanças do design system (copiar literalmente no início do prompt único — somente tema claro)

```text
Retome design system changes — cycle 01 — light theme only, same project and existing screens. Apply only these changes on top of the existing design system; everything else stays unchanged.
Model: Home lists configured pastimes instead of one hero card. Each has a runtime app icon, runtime app name (default title; use "Nome do app" placeholder, never real brands), optional custom name (title when set; app name 13sp muted secondary line, max 2 lines) and optional linked file. Tapping a pastime card starts its session in at most two taps, no confirmation; cards never contain edit/remove/menu controls. Edit/remove only in "Passatempos", opened by Home header text action "Editar". Add pastime only in "Passatempos" and Home empty state. Never truncate action/status labels.
Color semantics: #D5AD58 with tint #F6EACD/#5B430D = pending/attention; #B24B3C with tint #F7DDD8/#7A2C22 = error/unavailable/destructive; status chips always icon + text; destructive button #B24B3C bg, #FFFDF9 text.
Components: Home header keeps small Caco symbol + "Retome" and adds text action "Editar" (48dp). Pastime card: surface #FFFDF9, 16dp radius, 1dp border #D8D1C4, 16dp padding, min 72dp, 40dp app icon, title 16sp semibold, optional 28dp reason chip (dangerTint/onDangerTint). Management card: same identity + right-aligned text actions "Editar" (#4E7385) and "Remover" (#B24B3C), 48dp targets; card itself not tappable. Blocking alert panel: surface card, 16dp radius, 1.5dp border #D5AD58 pending / #B24B3C denied, status chip, body, 52dp primary button, text link. App selector: surface card, 12dp radius, 1dp border, min 64dp, 40dp app icon + chevron_right. Form sections: label + optional uppercase tag "OBRIGATÓRIO"/"OPCIONAL". Form bottom bar: "Cancelar" outlined + "Salvar" ink primary, 52dp. Destructive dialog action filled in danger.
Caco: also ink illustration in Home empty state, same placeholder style as History empty; only small symbol in Home header; none in Passatempos, forms, app picker, dialogs, loading or errors.
Keep all other Retome screens, tokens, typography, spacing and components unchanged. No bottom navigation, no extra features, no real brands.
```
