# Notas de ferramenta — Retome (ciclo 01)

> Complementa `docs/design/notas-ferramenta.md` (consulta anterior). Neste ciclo só há telas; a marca não muda e o Recraft não é usado.

## Telas: Google Stitch

- **Ferramenta:** Google Stitch (Google Labs, `stitch.withgoogle.com`), projeto existente do Retome, em modo App (mobile).
- **Data da consulta:** 27/12/2026.
- **Fontes consultadas:**
  - Stitch Docs — “Everything you need to know to design with Stitch”: https://stitch.withgoogle.com/docs/learn/overview/
  - Stitch Docs — “Effective Prompting”: https://stitch.withgoogle.com/docs/learn/prompting/
  - Stitch Docs — “Using Variations”: https://stitch.withgoogle.com/docs/learn/variants/
  - Stitch Docs — “Design Modes”: https://stitch.withgoogle.com/docs/learn/design-modes/
  - Stitch Docs — “How to edit a screen” (SDK): https://stitch.withgoogle.com/docs/sdk/edit-screen/
  - Stitch Docs — “Reference” (MCP): https://stitch.withgoogle.com/docs/mcp/reference/
  - Stitch — `llms.txt`: https://stitch.withgoogle.com/llms.txt
  - Google Labs — skill oficial `generate-design` em `google-labs-code/stitch-skills` (consulta em 16/12/2026): https://github.com/google-labs-code/stitch-skills/blob/10b1e077b1f59054af29a3bce87988741f4784e3/plugins/stitch-design/skills/generate-design/SKILL.md
  - Espelho não oficial do texto das páginas oficiais (extração de 22/05/2026, usado porque as páginas oficiais são renderizadas por JavaScript): https://michaeljeisner.github.io/stitch-docs-llms/llms-full.txt
  - Google Blog — “Introducing ‘vibe design’ with Stitch” (17/03/2026): https://blog.google/innovation-and-ai/models-and-research/google-labs/stitch-ai-ui-design/
  - Sleek — “Google Stitch: qué es y cómo usarlo para apps” (16/12/2026), relato secundário sobre créditos diários: https://sleek.design/es/blog/google-stitch-guide

### Capacidades confirmadas

- **Edição de telas existentes por prompt:** a documentação oficial mostra o fluxo “Select the Screen you want to change, click Edit, Add to Chat, and write a prompt”, ou seja, a edição incide sobre a tela selecionada no canvas e é um fluxo separado da geração de telas novas; o MCP tem `edit_screens` com `projectId`, `selectedScreenIds` e `prompt`; o SDK `screen.edit()` recebe uma instrução em linguagem natural, retorna uma nova `Screen` e mantém a original intacta. A skill oficial também trata geração, edição e variantes como fluxos do mesmo projeto/sessão (V2 usando `conversation_send_message`).
- **Contexto e consistência no projeto:** o projeto mantém o design system, os tokens e o histórico da sessão; a skill oficial orienta, no V2, referenciar o `DESIGN.md`/design system existente em vez de repetir cores e fontes no prompt.
- **Boas práticas de edição:** a documentação recomenda “Make one major change at a time”, selecionar a tela a mudar e ser específico; no guia de prompting, focar uma tela/componente e fazer uma ou duas mudanças por prompt.
- **Até 5 telas por geração:** mantido como na consulta anterior (anúncio de março de 2026 reportado por fontes secundárias; a página oficial de prompting não fixa um número).
- **Exportação:** HTML e imagem da tela; o fluxo de edição também expõe HTML para comparação (SDK). Edit Theme continua disponível para luz/escuro, cor de acento, raio e fonte.

### Limites e incertezas

- **Limite de tamanho do prompt:** não há limite oficial documentado; relatos no fórum oficial indicam que prompts acima de aproximadamente 5.000 caracteres podem omitir componentes. **Contorno:** o Prompt 1 tem 4.739 caracteres (2.729 do bloco de diretrizes gerais + 2.010 de especificação), o Prompt 2 tem 1.740 e o Prompt 3 tem 3.222; os prompts de ajuste têm entre 262 e 498 caracteres.
- **Edição e geração de novas telas em fluxos separados:** a documentação oficial descreve a edição como seleção da tela existente + “Edit/Add to Chat” e, no MCP, separa `edit_screens` de `generate_screen_from_text`; não há um envio único documentado que aplique uma especificação a uma tela existente e crie outras três telas novas. **Contorno:** dividir em 3 envios na mesma sessão/projeto: Prompt 1 edita a Início padrão (tela selecionada `02` → `08`), Prompt 2 edita a Início bloqueada (tela selecionada `03` → `10`) e Prompt 3 gera as 3 telas novas (dentro do limite de até 5 telas por geração). O Prompt 1 começa com o bloco de diretrizes gerais copiado literalmente de `estilo-base-ciclo01.md`; os demais dizem para continuar seguindo as diretrizes já enviadas e não repetem o bloco.
- **Preservação da tela original na interface web:** o SDK afirma que a edição retorna nova `Screen` e mantém a original, mas a interface web não documenta explicitamente se a edição substitui a tela no canvas ou cria cópia. **Contorno:** trabalhar no projeto existente sem criar projeto novo; exportar as telas editadas com os nomes novos (`08` e `10`) e manter as imagens antigas (`02` e `03`) no repositório. Se a interface web substituir a tela no canvas, exportar/duplicar a original antes ou usar desfazer; o contrato local não depende do canvas preservar a original.
- **Tamanho exato 360 × 800 dp:** não confirmado na documentação; o modo App gera enquadramento de celular. **Contorno:** os prompts pedem 360 × 800 dp e o contrato fixa dimensões, margens e fluidez de 360 a 430 dp; as imagens exportadas são referência visual, não medidas de implementação (observado no ciclo anterior: PNG 390 × 884 px, Configurações 390 × 1041 px).
- **Créditos e cotas:** o Google não publica valor fixo estável; relatos secundários de dezembro/2026 citam cerca de 400 créditos diários, sem plano pago. **Contorno:** o plano usa 3 envios (2 edições de uma tela + 1 geração de 3 telas) e alguns ajustes pontuais; se a cota acabar, concluir no dia seguinte ou priorizar os ajustes.
- **Tema escuro:** o Edit Theme existe, mas não está documentado que mantém luz e escuro simultâneos nem que gera os dois arquivos. **Contorno:** manter a decisão do ciclo anterior: gerar somente o tema claro no Stitch e derivar o escuro dos HTMLs exportados, trocando os tokens de `estilo-base-ciclo01.md` e a tinta do Caco, sem mudar layout nem componentes. Os estados sem imagem gerada não têm HTML: o tema escuro deles fica definido pelos tokens no contrato textual.
- **Fidelidade ao Caco:** o Stitch aceita imagem de referência, mas não garante reproduzir a ficha V2 nem as áreas transparentes. **Contorno:** os prompts descrevem o Caco e pedem placeholder em tinta alinhado à ilustração já existente do vazio do Histórico; a arte final do Caco continua adiada para produção posterior e entra em “Ideias fora de escopo”.
- **Escopo textual da opção B (decisão do usuário):** ficam sem imagem de referência gerada “Escolher app”, “Editar passatempo”, os diálogos de indisponibilidade/remoção/descarte, o aviso de notificações, carregamento/erro, validações de arquivo e o vazio de “Passatempos”. **Contorno:** esses estados usam os componentes e tokens já definidos em `estilo-base-ciclo01.md` e estão descritos em `descricao-telas-ciclo01.md`; não há HTML do Stitch para eles, então o tema escuro é aplicado por tokens na implementação.

## Contorno adotado para as telas do ciclo 01

- **Escopo das imagens:** 5 telas de referência no tema claro — `08-inicio-lista-claro-360x800` (edição da `02`), `09-inicio-vazio-claro-360x800` (nova), `10-inicio-bloqueado-claro-360x800` (edição da `03`), `11-passatempos-lista-claro-360x800` (nova) e `12-adicionar-passatempo-preenchido-claro-360x800` (nova). As telas `01`, `05`, `06` e `07` não mudam; `04-inicio-editar-nome` fica obsoleta.
- **Divisão em 3 prompts na mesma sessão/projeto, por limitação de fluxo confirmada:** a edição é feita por tela selecionada e a geração de telas novas é outro fluxo. Prompt 1 (ajuste da `02` para `08`, com o bloco de diretrizes gerais copiado literalmente), Prompt 2 (ajuste da `03` para `10`, sem repetir o bloco) e Prompt 3 (geração das 3 telas novas, sem repetir o bloco; 3 está dentro do limite de até 5 telas por geração). Os prompts estão em `docs/design/prompts-telas-ciclo01.md`.
- **Sem recriar do zero:** as duas telas existentes são editadas no projeto já existente; as três novas entram no mesmo projeto, herdando design system e componentes.
- **Nomes e exports:** as telas claras geradas/editadas são salvas em `docs/design/telas/` com os nomes acima; os HTMLs claros ficam em `docs/design/telas/html/` para a derivação do tema escuro, que gera os arquivos `...-escuro-360x800.png` e HTMLs escuros correspondentes. As imagens antigas `02`, `03` e `04` permanecem em `docs/design/telas/` e serão marcadas como substituídas/obsoletas na consolidação do contrato.
- **Placeholders:** nenhuma marca real; “Nome do app” e ícone genérico de app; “Meu livro”, “Meus exercícios” e “Meu livro.epub” são dados sintéticos.
