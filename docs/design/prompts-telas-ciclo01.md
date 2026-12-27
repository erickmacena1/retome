# Prompts de telas — Retome (ciclo 01)

Prompt único para o projeto existente do Retome no Google Stitch, na mesma sessão em que as telas `01`–`07` já estão no contexto. O tema claro gera 5 imagens de referência: atualiza as telas existentes `02` e `03` para `08` e `10`, e cria `09`, `11` e `12`. O tema escuro não é gerado no Stitch: depois de exportar as telas claras em imagem e HTML, derive `...-escuro-360x800` trocando os tokens de `docs/design/estilo-base-ciclo01.md` e a tinta do Caco, sem mudar layout nem componentes.

- **Antes de enviar:** mantenha o projeto existente do Retome aberto, em modo App, tela Android retrato 360 × 800 dp, tema claro, com a ficha `docs/design/referencias/ficha.png` como referência. Não recrie as telas `01`, `05`, `06` e `07`; a tela `04-inicio-editar-nome` fica obsoleta.
- **Nomes dos arquivos claros:** `08-inicio-lista-claro-360x800.png`, `09-inicio-vazio-claro-360x800.png`, `10-inicio-bloqueado-claro-360x800.png`, `11-passatempos-lista-claro-360x800.png` e `12-adicionar-passatempo-preenchido-claro-360x800.png`.
- **Placeholders:** nenhuma marca real de app; use literalmente “Nome do app” e o ícone genérico de app. “Meu livro”, “Meus exercícios” e “Meu livro.epub” são exemplos sintéticos.

## Prompt único

Copie o bloco abaixo inteiro: primeiro o bloco de mudanças do design system (só o que mudou em relação ao estilo base anterior), em seguida os ajustes das 5 telas.

```text
Retome design system changes — cycle 01 — light theme only, same project and existing screens. Apply only these changes on top of the existing design system; everything else stays unchanged.
Model: Home lists configured pastimes instead of one hero card. Each has a runtime app icon, runtime app name (default title; use "Nome do app" placeholder, never real brands), optional custom name (title when set; app name 13sp muted secondary line, max 2 lines) and optional linked file. Tapping a pastime card starts its session in at most two taps, no confirmation; cards never contain edit/remove/menu controls. Edit/remove only in "Passatempos", opened by Home header text action "Editar". Add pastime only in "Passatempos" and Home empty state. Never truncate action/status labels.
Color semantics: #D5AD58 with tint #F6EACD/#5B430D = pending/attention; #B24B3C with tint #F7DDD8/#7A2C22 = error/unavailable/destructive; status chips always icon + text; destructive button #B24B3C bg, #FFFDF9 text.
Components: Home header keeps small Caco symbol + "Retome" and adds text action "Editar" (48dp). Pastime card: surface #FFFDF9, 16dp radius, 1dp border #D8D1C4, 16dp padding, min 72dp, 40dp app icon, title 16sp semibold, optional 28dp reason chip (dangerTint/onDangerTint). Management card: same identity + right-aligned text actions "Editar" (#4E7385) and "Remover" (#B24B3C), 48dp targets; card itself not tappable. Blocking alert panel: surface card, 16dp radius, 1.5dp border #D5AD58 pending / #B24B3C denied, status chip, body, 52dp primary button, text link. App selector: surface card, 12dp radius, 1dp border, min 64dp, 40dp app icon + chevron_right. Form sections: label + optional uppercase tag "OBRIGATÓRIO"/"OPCIONAL". Form bottom bar: "Cancelar" outlined + "Salvar" ink primary, 52dp. Destructive dialog action filled in danger.
Caco: also ink illustration in Home empty state, same placeholder style as History empty; only small symbol in Home header; none in Passatempos, forms, app picker, dialogs, loading or errors.
Keep all other Retome screens, tokens, typography, spacing and components unchanged. No bottom navigation, no extra features, no real brands.

Then update/create 5 light-theme screens in this project, 360x800dp, same 20dp margins, components and no bottom navigation; keep 01, 05, 06, 07 untouched. Use "Meu livro", "Meus exercícios" and "Meu livro.epub" as synthetic examples.

1. Update the existing Home default screen (single hero card "PASSATEMPO") into 08-inicio-lista-claro-360x800: keep header small Caco symbol + "Retome", add text action "Editar" at top right; remove the hero card, pencil, label, body, chip and large arrow. Add uppercase label "PASSATEMPOS" and 3 pastime cards: (a) generic app icon, "Meu livro" / "Nome do app", ink arrow_forward; (b) generic app icon, "Nome do app", ink arrow_forward; (c) generic app icon, "Meus exercícios" / "Nome do app", danger chip "Arquivo indisponível" with error icon and muted chevron_right. Keep grouped card "Histórico" ("Sessões e totais") and "Configurações" ("Blocos, CSV e permissões").

2. Update the existing Home blocked screen (mustard hero card, "Acesso ao uso pendente") into 10-inicio-bloqueado-claro-360x800: same header with "Editar"; replace hero card with blocking alert panel (mustard border, chip "Acesso ao uso pendente", body "Conceda o Acesso ao uso para iniciar a sessão. O Retome usa essa permissão para encerrar a sessão automaticamente quando você sai do passatempo.", ink primary "Conceder acesso", link "Entender as permissões"); no notification banner. Below: "PASSATEMPOS" and the same 3 cards without arrows/chevrons and not tappable; keep grouped card.

3. 09-inicio-vazio-claro-360x800 — Home empty: header symbol + "Retome" only (no "Editar"); no label/list; centered Caco ink illustration (calm pose, same placeholder style as History empty); heading "Nenhum passatempo ainda"; body "Adicione um passatempo para iniciar uma sessão em dois toques."; centered ink primary button "Adicionar passatempo"; grouped card below.

4. 11-passatempos-lista-claro-360x800 — Passatempos: top bar back arrow + "Passatempos"; no Caco; 3 management cards with the same 3 identities and chip, each with right-aligned text actions "Editar" and "Remover"; fixed bottom primary button "Adicionar passatempo"; no other controls.

5. 12-adicionar-passatempo-preenchido-claro-360x800 — Add pastime form, filled state: top bar back arrow + "Adicionar passatempo"; no Caco. Sections: "Aplicativo" + tag "OBRIGATÓRIO": app selector with generic app icon, "Nome do app", chevron_right; "Nome da atividade" + tag "OPCIONAL": focused single-line field with "Meu livro", supporting "Se ficar em branco, mostramos o nome do app." and counter "9/40"; "Arquivo vinculado" + tag "OPCIONAL": selected-file card with file icon, "Meu livro.epub", text actions "Trocar" and "Desvincular". Fixed bottom bar: outlined "Cancelar" and ink primary "Salvar". No keyboard, no remove button.
```

## Prompts de ajuste

Use individualmente na mesma sessão, se necessário, sem repetir o bloco de mudanças.

1. **Sem marca real:** “Replace any real app brand name, icon or logo with the literal placeholder "Nome do app" and the generic neutral app icon. Keep "Meu livro", "Meus exercícios" and "Meu livro.epub". Never show real brands.”
2. **Caco:** “Keep Caco only as a black ink #171717 placeholder: on 09 matching the History empty illustration, and as the small header symbol on 08 and 10. Do not add Caco to 11 or 12; no white fill, gradient, 3D, shadow or frame.”
3. **Textos:** “Verify Brazilian Portuguese accents and fit these exact labels without truncation: "Retome", "Editar", "PASSATEMPOS", "Meu livro", "Meus exercícios", "Nome do app", "Arquivo indisponível", "Passatempos", "Remover", "Adicionar passatempo", "Aplicativo", "OBRIGATÓRIO", "Nome da atividade", "OPCIONAL", "Se ficar em branco, mostramos o nome do app.", "Arquivo vinculado", "Trocar", "Desvincular", "Cancelar", "Salvar".”
4. **Escopo:** “Light theme only. Do not add bottom navigation, extra screens, charts, extra cards, dark theme variants or real app brands. Keep 360x800dp portrait and existing Retome components and tokens.”
