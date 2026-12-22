# Prompts de telas — Retome

Este arquivo contém prompts para gerar **7 telas de referência no tema claro** (5 + 2) no Google Stitch. O tema escuro não é gerado no Stitch: depois de gerar e exportar as telas claras em HTML, o tema escuro é derivado manualmente a partir desses HTMLs, trocando os tokens de cor e a tinta do Caco conforme `docs/design/estilo-base.md`, sem mudar layout nem componentes.

- **Antes do Prompt 1:** anexe `docs/design/referencias/ficha.png` ao projeto, use o modo **App**, tela Android retrato 360 × 800 dp e mantenha a mesma sessão/projeto para os dois prompts.
- **Nomes dos arquivos claros:** `NN-tela-estado-claro-360x800.png`. Os arquivos finais escuros derivados usarão `escuro` no lugar de `claro`.
- **Marcas de apps:** nenhuma marca real deve aparecer. Onde a interface exibe o nome do app em tempo de execução, os prompts usam literalmente o placeholder **“Nome do app”**; o ícone de app é um placeholder genérico (quadrado arredondado com glifo abstrato). **“Meu livro”** é apenas exemplo de nome de atividade digitado pelo usuário.
- **Caco:** use a ficha apenas como referência de grafismo (traço preto grosso, áreas preenchidas, espaços transparentes, sem preenchimento branco, gradiente, 3D ou moldura). As ilustrações geradas são placeholders.

## Prompt 1 — boas-vindas, Início e Histórico vazio (5 telas, tema claro)

Copie o bloco abaixo inteiro, incluindo o bloco de diretrizes gerais de `estilo-base.md` e as 5 especificações.

```text
Design the Android app Retome in Brazilian Portuguese (pt-BR).
Product: a calm Android app replacing unconscious social media opening with chosen activities. Tapping the Home activity card starts a session in at most two taps, with no confirmation. Each activity has a runtime app name (default title) and optional custom activity name (title when set, app name secondary). Never use real app brands/logos; use "Nome do app" for runtime app names.
"Paper and ink": warm, calm, editorial, spacious. Light: bg #F5F2EB, surface #FFFDF9, text #171717, muted #57524A, border #D8D1C4, outline #6B655B. Accents: blue-gray #4E7385 (links, selection, info), mustard #D5AD58 (warning), burnt red #B24B3C (errors/destructive). Primary button #171717 bg, #FFFDF9 text; destructive #B24B3C bg, #FFFDF9 text. Minimal shadows; use borders.
Font: Plus Jakarta Sans 400-700; hero 32sp bold, screen title 20sp bold, section 16-18sp semibold, body 15-16sp, labels 12-14sp; tabular numbers.
Layout: Android portrait 360x800dp, single column, 20dp margins, 4dp grid. Cards radius 16dp + 1dp border; buttons/fields 12dp; dialogs 24dp; touch targets 48dp+; primary buttons 52dp. Standard Android status bar only; no bottom navigation.
Components: ink primary button, outlined secondary button, text button, grouped cards, segmented control with ink-selected segment, status chips (icon + text), list rows with chevrons, text field with supporting text, centered modal dialog with scrim.
Caco: white-tufted marmoset in bold hand-drawn black ink style: thick expressive outlines, varied line weight, filled ink areas, transparent negative space, no white fills/gradients/3D. Show only where specified. Other icons: Material Symbols Rounded 24dp.
Copy: Brazilian Portuguese with accents. Light-theme screens only. Do not design Android system screens, share sheet or folder picker; do not add extra features or navigation.

Generate 5 light-theme screens, 360x800dp, consistent style. Use "Nome do app" placeholder; no real app brands.

1. 01-boas-vindas-permissoes-claro-360x800.png — Welcome/permissions, pending, no back arrow. Top-left wordmark "Retome"; centered Caco ink illustration (calm bust); heading "Vamos preparar suas sessões"; subtitle "O Retome registra suas sessões e precisa de duas permissões do Android." Permission cards: (1) "Acesso ao uso", label "OBRIGATÓRIA", description "Permite perceber quando você sai do passatempo para encerrar a sessão e registrar o tempo real.", chip "Pendente", outlined button "Conceder acesso"; (2) "Notificações", description "Mostra o tempo decorrido durante a sessão, os avisos de bloco e a confirmação ao final.", chip "Pendente", outlined button "Ativar notificações". Footnote "O Retome registra apenas atividade e duração — nunca o conteúdo dos apps." Bottom disabled primary button "Continuar", helper "Conceda o Acesso ao uso para continuar."

2. 02-inicio-padrao-claro-360x800.png — Home default. Header: small simplified Caco head symbol + wordmark "Retome". Hero card is the tap target to start a session except the top-right pencil edit button. Card: label "PASSATEMPO"; pencil icon button top right (48dp, no text); large title "Nome do app"; body "Toque para iniciar a sessão."; chip "Blocos de 15 min" with clock icon; arrow affordance bottom right. Below, grouped card with two rows: "Histórico" (clock icon, subtitle "Sessões e totais", chevron) and "Configurações" (sliders icon, subtitle "Blocos, CSV e permissões", chevron).

3. 03-inicio-bloqueado-claro-360x800.png — Home with usage access not granted. Same header and lower rows. Hero card keeps label "PASSATEMPO" and top-right pencil icon (enabled), title "Nome do app", 1.5dp mustard border and warning chip "Acesso ao uso pendente". Body "Conceda o Acesso ao uso para iniciar a sessão. O Retome usa essa permissão para encerrar a sessão automaticamente quando você sai do passatempo." Primary button "Conceder acesso"; text link "Entender as permissões". Card body not tappable; no notification banner.

4. 04-inicio-editar-nome-claro-360x800.png — Home default with modal dialog open. Dim scrim over Home; centered 24dp-radius dialog. Title "Nome da atividade"; readonly row with generic app icon placeholder (rounded square, abstract glyph), label "Aplicativo", value "Nome do app"; text field labeled "Nome da atividade" with sample value "Meu livro" and supporting text "Se ficar em branco, mostramos o nome do app."; right-aligned actions "Cancelar" (text) and "Salvar" (ink primary). No keyboard.

5. 05-historico-vazio-claro-360x800.png — History empty. Top app bar: back arrow, title "Histórico", disabled "Exportar". Centered Caco ink illustration (calm expression; placeholder allowed); heading "Nenhuma sessão registrada ainda"; body "Quando você iniciar um passatempo pelo Retome, suas sessões aparecem aqui."; outlined button "Ir para o Início". No segmented control or summary cards.
```

## Prompt 2 — Histórico com dados e Configurações (2 telas, tema claro)

Use na mesma sessão/projeto, depois de conferir o Prompt 1.

```text
Continue the Retome Android app project in the same style, components and light theme only. Use the literal placeholder "Nome do app" for the runtime app name and generic app icons; never show real app brands. Generate 2 screens, both 360x800dp and light theme only.

1. 06-historico-dados-claro-360x800.png — History with data, Week selected, light theme only. Top app bar: back arrow, title "Histórico", enabled text action "Exportar" with share icon. Below, segmented control "Dia | Semana | Mês" with "Semana" selected (ink-filled segment). Summary: small label "Esta semana · 14–20 dez", large total "2 h 10 min" in tabular numbers, caption "8 sessões". Section "Por atividade" with one card row: generic app icon placeholder, primary text "Meu livro", secondary text "Nome do app", right-aligned total "2 h 10 min". Section "Sessões" with list grouped by day: day header "Hoje, 20 dez" with rows "09:12 · Meu livro — 32 min" and "07:40 · Meu livro — 18 min"; day header "Ontem, 19 dez" with rows "21:05 · Meu livro — 24 min" and "20:12 · Meu livro — menos de 1 min". Clean editorial list, no charts; vertical scroll.

2. 07-configuracoes-padrao-claro-360x800.png — Settings screen, default state, light theme only. Top app bar: back arrow, title "Configurações". Vertical sections: "SESSÃO" card with "Intervalo dos blocos", helper "Avisos a cada bloco concluído, entre 5 e 120 minutos.", stepper with minus button, editable value "15 min", plus button; "ARMAZENAMENTO" card with "Pasta do CSV", value "Armazenamento interno do app", helper "sessoes.csv", outlined button "Escolher pasta"; "PERMISSÕES" card with "Acesso ao uso" status chip "Concedida" with check icon, helper "Encerra a sessão quando você sai do passatempo.", text action "Gerenciar", then "Notificações" status chip "Concedida", helper "Mostra o tempo decorrido durante a sessão, os avisos de bloco e a confirmação final.", text action "Gerenciar". Below the permissions card, text button "Entender as permissões". Vertical scroll, generous spacing.
```

## Prompts de ajuste (se necessário)

1. **Caco placeholder:** “Revise all generated screens. Keep the Caco illustrations as graphic placeholders consistent with the attached reference ficha.png: thick expressive black ink outlines, filled ink areas, transparent negative space, no white fill, no gradient, no 3D, no shadows, no frame or background. Use ink #171717 on the light screens. Do not add Caco to screens where it does not appear: the Home header has only the small symbol, and Settings has none.”
2. **Sem marca real:** “Replace any real app brand name, icon, or logo with the literal placeholder "Nome do app" and a neutral generic app icon (rounded square with an abstract glyph). Never hardcode or display any real app brand. Keep the exact placeholder wherever the runtime app name appears.”
3. **Textos em pt-BR:** “Verify all copy is in Brazilian Portuguese with correct accents and no truncated labels or ellipsis. Ensure these exact labels fit on one line where possible: "Nome do app", "Meu livro", "Nome da atividade", "Aplicativo", "PASSATEMPO", "Histórico", "Configurações", "Exportar", "Acesso ao uso", "Notificações", "Concedida", "Pendente", "Negada", "Tentar novamente", "Escolher outra pasta", "Substituir", "Cancelar", "Salvar". Preserve the layout.”
4. **Toque no cartão da Início:** “On Home default, the whole activity card is the tap target to start the session, except the small pencil edit icon button that opens the name dialog. Remove any separate confirmation button or extra CTA inside the card. Keep the copy "Toque para iniciar a sessão." On the blocked Home screen, the card body is not tappable and the pencil icon remains enabled.”
5. **Diálogo de nome:** “In the name dialog, keep the app reference as a readonly row "Aplicativo / Nome do app", the field value "Meu livro", the supporting text "Se ficar em branco, mostramos o nome do app.", and the right-aligned actions "Cancelar" and "Salvar". Do not show a keyboard.”
6. **Configurações e permissões:** “On Settings, keep the section labels SESSÃO, ARMAZENAMENTO and PERMISSÕES; remove any mention of a specific app or leitura; use the exact helper "Encerra a sessão quando você sai do passatempo." and keep the permission labels and status chips with icon plus text.”
7. **Escopo e tema:** “Keep light theme only. Do not add bottom navigation, extra screens, charts, extra cards, dark theme variants, real app brands or logos. Preserve the single-column layout and the specified copy.”
