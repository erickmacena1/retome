# Prompts de telas — Retome

Ferramenta: Google Stitch (ver `docs/design/notas-ferramenta.md`).

- Use os prompts na ordem, na mesma sessão e no mesmo projeto do Stitch, em modo **App** (mobile), retrato 360 × 800 dp.
- Os prompts estão em inglês para melhor aderência à ferramenta; toda a cópia da interface está definida em português do Brasil.
- Antes do Prompt 1, anexe `docs/design/referencias/ficha.png` como referência do personagem, se a ferramenta permitir; ela é referência do Caco, não de layout ou estilo.
- O limite confirmado é de até 5 telas por geração; por isso as 32 telas estão divididas em 7 prompts. Aguarde a geração de cada prompt antes de enviar o próximo.
- Exporte a imagem de cada tela gerada para `docs/design/telas/` com o nome exato indicado em cada item (formato `NN-tela-estado-tamanho`, acrescido da extensão do arquivo exportado; prefira PNG).

## Prompt 1

```text
Design the Android app Retome in Brazilian Portuguese (pt-BR).
Product: a calm personal Android app that replaces unconscious social media opening with ReadEra. Opening Retome and tapping the ReadEra card starts a reading session in at most two taps, with no confirmation.
Visual direction "Paper and ink": warm, calm, editorial, spacious. Light theme: bg #F5F2EB, surface #FFFDF9, text #171717, muted #57524A, border #D8D1C4, outline #6B655B. Dark theme: bg #171717, surface #232220, text #F5F2EB, muted #BDB6A8, border #3D3A33, outline #8E8779.
Accents: blue-gray #4E7385 / #9EBFCE (links, selection, info), mustard #D5AD58 / #E1BC6B (pending/warning), burnt red #B24B3C / #E58F7F (errors, destructive only) for light/dark. Primary button: #171717 bg, #FFFDF9 text (light); #F5F2EB bg, #171717 text (dark). Destructive button: #B24B3C bg, #FFFDF9 text (light); #E58F7F bg, #171717 text (dark). Minimal shadows; use borders and spacing.
Typography: Plus Jakarta Sans, weights 400/500/600/700; hero 32sp bold, screen titles 20sp bold, section titles 16-18sp semibold, body 15-16sp, labels 12-14sp; tabular numbers for times.
Layout: Android phone portrait 360x800dp, single column, 20dp side margins, 4dp spacing grid, vertical gaps 8/12/16/24/32dp. Cards radius 16dp with 1dp border; buttons and fields radius 12dp; dialogs radius 24dp. Touch targets 48dp+; primary buttons 52dp high. Top app bar: back arrow on secondary screens, title left, optional right text action. Use only the standard Android status bar as chrome; no browser chrome.
Components: ink-filled primary button, outlined secondary button, text button, grouped cards, segmented control with ink-selected segment, status chips with icon and text, list rows with chevrons.
Character Caco: white-tufted marmoset in bold hand-drawn black ink cartoon style: thick expressive outlines, varied line weight, filled ink areas, transparent negative space, no white fills, no gradients, no 3D. Use off-white ink on dark theme. Show Caco only where specified. Other icons: Material Symbols Rounded, 24dp, 2dp stroke.
Copy: all interface text in Brazilian Portuguese with correct accents; no lorem ipsum. Do not design Android system screens, the share sheet, or the folder picker. Do not add extra features or navigation.

Create these 5 separate screens in the same project (App mode), 360x800dp portrait, in Brazilian Portuguese. The file names below are for saving the exported screenshots. Use the attached Caco reference only for the character; if exact reproduction is not possible, use a discreet single-color ink placeholder.

1. 01-boas-vindas-pendente-claro-360x800.png — Welcome/permissions, pending, light. No back arrow. Top-left wordmark "Retome"; centered Caco ink illustration (calm bust). Heading "Vamos preparar sua leitura"; subtitle "O Retome registra suas sessões no ReadEra e precisa de duas permissões do Android." Two stacked permission cards: (1) "Acesso ao uso", label "OBRIGATÓRIA", description "Permite perceber quando você sai do ReadEra para encerrar a sessão e registrar o tempo real.", status chip "Pendente", outlined button "Conceder acesso"; (2) "Notificações", description "Mostra o tempo decorrido, os avisos de bloco e a confirmação ao final.", status chip "Pendente", outlined button "Ativar notificações". Footnote "O Retome registra apenas atividade e duração — nunca o conteúdo dos seus livros." Bottom disabled primary button "Continuar" with helper "Conceda o Acesso ao uso para continuar." Vertical scroll if needed.
2. 01-boas-vindas-pendente-escuro-360x800.png — Same as screen 1 in dark theme; dark tokens, off-white Caco and wordmark.
3. 02-boas-vindas-negada-claro-360x800.png — Same welcome layout in light, after returning without permissions. "Acesso ao uso": chip "Negada" in red tone and helper "Sem o Acesso ao uso, a sessão não pode ser iniciada." "Notificações": chip "Negada" and helper "A leitura funciona, mas você não verá o tempo nem os avisos." Keep actions, footnote and disabled "Continuar".
4. 02-boas-vindas-negada-escuro-360x800.png — Same as screen 3 in dark theme; dark tokens, off-white Caco and wordmark.
5. 03-boas-vindas-concedida-claro-360x800.png — Same welcome layout in light, granted. Heading "Tudo pronto"; subtitle "As permissões estão concedidas. Você já pode começar a ler." Both cards show chip "Concedida" with check icon and no action button. Caco smiling; enabled primary button "Começar a ler"; keep footnote.
```

## Prompt 2

```text
Continue in the same Stitch project and session, following the general guidelines and design system already provided in Prompt 1. Do not repeat the general guidelines. Create these 5 separate screens, all 360x800dp portrait, in Brazilian Portuguese, with the exact output file names below:

1. 03-boas-vindas-concedida-escuro-360x800.png — Same granted welcome screen as the light version, now in dark theme: dark tokens, off-white Caco and wordmark, both permissions "Concedida", enabled primary button "Começar a ler".
2. 04-inicio-padrao-claro-360x800.png — Home screen, default state, light theme. Header: small simplified Caco head symbol in ink at left plus wordmark "Retome". Main hero card (whole card is the single tap target, no separate confirmation button): small label "PASSATEMPO", large title "ReadEra", body "Toque para abrir o ReadEra e iniciar a sessão.", small info chip "Blocos de 15 min" with clock icon, and a clear arrow affordance at bottom right. Below, a grouped card with two lockup rows: "Histórico" with clock icon, subtitle "Sessões e totais", chevron; "Configurações" with sliders icon, subtitle "Blocos, CSV e permissões", chevron. No bottom navigation.
3. 04-inicio-padrao-escuro-360x800.png — Same Home default layout and copy as screen 2 in dark theme; dark tokens and off-white ink header symbol.
4. 05-inicio-bloqueado-claro-360x800.png — Home with usage access not granted, light theme. Same header and same two secondary rows as Home default. Hero card keeps label "PASSATEMPO" and title "ReadEra", with a 1.5dp mustard border and status chip "Acesso ao uso pendente" in warning tone. Body "Conceda o Acesso ao uso para iniciar a sessão. O Retome usa essa permissão para encerrar a leitura automaticamente quando você sai do ReadEra." Primary button "Conceder acesso" and text link "Entender as permissões". The card is not tappable in this state; no notification banner.
5. 05-inicio-bloqueado-escuro-360x800.png — Same blocked Home layout and copy as screen 4 in dark theme; dark tokens.
```

## Prompt 3

```text
Continue in the same Stitch project and session, following the general guidelines and design system already provided in Prompt 1. Do not repeat the general guidelines. Create these 5 separate screens, all 360x800dp portrait, in Brazilian Portuguese, with the exact output file names below:

1. 06-inicio-aviso-notificacoes-claro-360x800.png — Home default state in light theme (same active ReadEra hero card and secondary rows as the approved default Home), plus a non-blocking inline warning banner between header and hero card: warning tone background, bell-off icon, text "Notificações desativadas. O tempo decorrido e os avisos de bloco não serão exibidos.", text action "Ativar". The ReadEra card remains fully active and tappable.
2. 06-inicio-aviso-notificacoes-escuro-360x800.png — Same notification-warning Home state in dark theme; dark tokens.
3. 07-historico-carregando-claro-360x800.png — History loading state, light theme. Top app bar with back arrow, title "Histórico", right text action "Exportar" with share icon shown disabled. Centered around 32dp accent spinner and text "Carregando sessões...". No segmented control, no summary cards.
4. 07-historico-carregando-escuro-360x800.png — Same History loading state in dark theme; dark tokens.
5. 08-historico-vazio-claro-360x800.png — History empty state, light theme. Top app bar with back arrow, title "Histórico", disabled "Exportar" action. Centered Caco ink illustration (calm expression; placeholder allowed), heading "Nenhuma leitura registrada ainda", body "Quando você abrir o ReadEra pelo Retome, suas sessões aparecem aqui.", outlined secondary button "Ir para o Início". No segmented control, no summary cards.
```

## Prompt 4

```text
Continue in the same Stitch project and session, following the general guidelines and design system already provided in Prompt 1. Do not repeat the general guidelines. Create these 5 separate screens, all 360x800dp portrait, in Brazilian Portuguese, with the exact output file names below:

1. 08-historico-vazio-escuro-360x800.png — Same History empty state as the light version, now in dark theme: dark tokens and off-white ink Caco illustration.
2. 09-historico-semana-claro-360x800.png — History with data, Week selected, light theme. Top app bar: back arrow, title "Histórico", enabled text action "Exportar" with share icon. Below, segmented control "Dia | Semana | Mês" with "Semana" selected (ink-filled segment). Summary: small label "Esta semana · 14–20 dez", large total "2 h 10 min" in tabular numbers, caption "8 sessões". Section "Por atividade" with one card row: book icon, "ReadEra", right-aligned total "2 h 10 min". Section "Sessões" with list grouped by day: day header "Hoje, 20 dez" with rows "09:12 · ReadEra — 32 min" and "07:40 · ReadEra — 18 min"; day header "Ontem, 19 dez" with rows "21:05 · ReadEra — 24 min" and "20:12 · ReadEra — menos de 1 min". Clean editorial list, no charts; vertical scroll.
3. 09-historico-semana-escuro-360x800.png — Same History Week data screen as screen 2 in dark theme; dark tokens.
4. 09-historico-dia-claro-360x800.png — History with data, Day selected, light theme. Same layout as the Week screen, but segmented control "Dia" selected, summary label "Hoje · 20 dez", total "50 min", caption "2 sessões"; activity row "ReadEra — 50 min"; session list with day header "Hoje, 20 dez" and rows "09:12 · ReadEra — 32 min" and "07:40 · ReadEra — 18 min"; "Exportar" enabled.
5. 09-historico-dia-escuro-360x800.png — Same History Day data screen in dark theme; dark tokens.
```

## Prompt 5

```text
Continue in the same Stitch project and session, following the general guidelines and design system already provided in Prompt 1. Do not repeat the general guidelines. Create these 5 separate screens, all 360x800dp portrait, in Brazilian Portuguese, with the exact output file names below:

1. 09-historico-mes-claro-360x800.png — History with data, Month selected, light theme. Same layout as the Week screen, but segmented control "Mês" selected, summary label "Este mês · dezembro", total "9 h 25 min", caption "34 sessões"; activity row "ReadEra — 9 h 25 min"; session list grouped by day with headers "Hoje, 20 dez", "Ontem, 19 dez" and "18 dez", each with realistic sample rows shown until the list scrolls; "Exportar" enabled.
2. 09-historico-mes-escuro-360x800.png — Same History Month data screen in dark theme; dark tokens.
3. 10-historico-erro-claro-360x800.png — History read error state, light theme. Top app bar with back arrow, title "Histórico", disabled "Exportar" action. Error panel: red-tone icon in tinted circle, heading "Não foi possível ler o arquivo de sessões", body "Não conseguimos abrir o sessoes.csv na pasta atual. Verifique se o arquivo existe ou escolha outra pasta.", primary button "Tentar novamente", outlined secondary button "Abrir Configurações". No segmented control.
4. 10-historico-erro-escuro-360x800.png — Same History error state in dark theme; dark tokens.
5. 11-configuracoes-padrao-claro-360x800.png — Settings screen, default state, light theme. Top app bar: back arrow, title "Configurações". Vertical sections: "LEITURA" card with "Intervalo dos blocos", helper "Avisos a cada bloco concluído, entre 5 e 120 minutos.", stepper with minus button, editable value "15 min", plus button; "ARMAZENAMENTO" card with "Pasta do CSV", value "Armazenamento interno do app", helper "sessoes.csv", outlined button "Escolher pasta"; "PERMISSÕES" card with "Acesso ao uso" status chip "Concedida" with check icon, helper "Encerra a sessão quando você sai do ReadEra.", text action "Gerenciar", then "Notificações" status chip "Concedida", helper "Mostra o tempo decorrido, os avisos de bloco e a confirmação final.", text action "Gerenciar". Below the permissions card, text button "Entender as permissões". Vertical scroll, generous spacing.
```

## Prompt 6

```text
Continue in the same Stitch project and session, following the general guidelines and design system already provided in Prompt 1. Do not repeat the general guidelines. Create these 5 separate screens, all 360x800dp portrait, in Brazilian Portuguese, with the exact output file names below:

1. 11-configuracoes-padrao-escuro-360x800.png — Same Settings default screen in dark theme; dark tokens.
2. 12-configuracoes-pendencias-claro-360x800.png — Settings with pending/denied permissions and chosen folder, light theme. Same layout as default Settings, but folder value "Downloads/Retome" with button "Alterar pasta"; "Acesso ao uso" status chip "Pendente" in warning tone, helper "Sem esta permissão, a sessão não pode ser iniciada.", action button "Conceder"; "Notificações" status chip "Negada" in red tone, helper "A leitura funciona, mas você não verá o tempo nem os avisos.", action button "Ativar". Keep interval "15 min" and "Entender as permissões".
3. 12-configuracoes-pendencias-escuro-360x800.png — Same Settings pending/denied state in dark theme; dark tokens.
4. 13-configuracoes-erro-csv-claro-360x800.png — Settings write error state, light theme. Use the chosen folder "Downloads/Retome", permissions granted and interval "15 min". Inside the storage section, directly below the folder row, add an inline error card in danger tint: error icon, heading "Não foi possível salvar o sessoes.csv", body "A pasta escolhida está indisponível ou sem permissão de escrita.", small primary button "Tentar novamente" and outlined/text button "Escolher outra pasta". Keep the rest of the screen as default Settings.
5. 13-configuracoes-erro-csv-escuro-360x800.png — Same Settings CSV write-error screen as the light version in dark theme; dark tokens, danger tones adapted for dark, same "Tentar novamente" and "Escolher outra pasta" actions.
```

## Prompt 7

```text
Continue in the same Stitch project and session, following the general guidelines and design system already provided in Prompt 1. Do not repeat the general guidelines. Create these 2 separate screens, all 360x800dp portrait, in Brazilian Portuguese, with the exact output file names below:

1. 14-configuracoes-conflito-claro-360x800.png — Settings screen in light theme with chosen folder "Downloads/Retome", permissions granted and interval "15 min", dimmed by a 32% black scrim, with a centered modal dialog: title "Já existe um sessoes.csv", body "A pasta escolhida já contém um arquivo de sessões. Substituir o arquivo existente pelo atual?", actions "Cancelar" as text button and "Substituir" as danger-filled button. Dialog radius 24dp; no merge option.
2. 14-configuracoes-conflito-escuro-360x800.png — Same conflict dialog screen in dark theme; dark tokens.
```

## Prompts de ajuste

Use apenas se a geração precisar de correção, um ajuste por vez, na mesma sessão. Eles não repetem o bloco de diretrizes gerais.

### Ajuste 1 — Consistência global

```text
Apply to all generated screens: keep the same design tokens, typography, radii, borders and component styles already established. Remove any extra navigation, extra screens, bottom navigation, decorative gradients, heavy shadows or inconsistent colors. Keep every screen at 360x800dp portrait and in Brazilian Portuguese.
```

### Ajuste 2 — Caco como placeholder discreto

```text
On the welcome screens and the empty History screen, replace the Caco illustration with a discreet single-color ink placeholder illustration in the same position and size: simple hand-drawn ink silhouette, no white fills, no gradients, transparent background. Keep the layout and copy unchanged. Do not change the small Caco head symbol in the Home header.
```

### Ajuste 3 — Cópia em português e truncamento

```text
On all screens, verify all copy is in Brazilian Portuguese with correct accents and no truncated labels or ellipsis. Ensure these exact labels fit on one line where possible: "ReadEra", "Histórico", "Configurações", "Exportar", "Acesso ao uso", "Notificações", "Concedida", "Pendente", "Negada", "Tentar novamente", "Escolher outra pasta", "Substituir", "Cancelar". Preserve the layout.
```

### Ajuste 4 — Início com um toque

```text
On the Home default screen, make the whole ReadEra card the only tap target and remove any separate confirmation button or extra CTA inside it. Keep the visual affordance and the copy "Toque para abrir o ReadEra e iniciar a sessão." The card must still look clearly actionable.
```

### Ajuste 5 — Configurações acessíveis

```text
On the Settings screens, make the block interval stepper clearly show minus button, value "15 min" and plus button with at least 48dp touch targets. Ensure every permission status chip shows an icon plus the text label, never color alone, and that the actions "Conceder", "Ativar" and "Gerenciar" are clearly visible. Keep the layout and copy.
```

### Ajuste 6 — Tema escuro

```text
On the dark-theme screens, replace any remaining pure white surface, card or Caco fill with the approved dark-theme surface and off-white ink. Keep text contrast high and preserve the layout. Do not alter the light-theme screens.
```
