# Notas de ferramenta — Retome

## Telas: Google Stitch

- **Ferramenta:** Google Stitch (Google Labs, `stitch.withgoogle.com`), projeto em modo App (mobile).
- **Data da consulta:** 22/12/2026.
- **Fontes consultadas:**
  - Google Blog — “Introducing ‘vibe design’ with Stitch” (17/03/2026): https://blog.google/innovation-and-ai/models-and-research/google-labs/stitch-ai-ui-design/
  - Stitch Docs — “Everything you need to know to design with Stitch”: https://stitch.withgoogle.com/docs/learn/overview/
  - Stitch Docs — “Effective Prompting”: https://stitch.withgoogle.com/docs/learn/prompting/
  - Stitch Docs — “Using Variations”: https://stitch.withgoogle.com/docs/learn/variants/
  - Stitch Docs — “Device Types”: https://stitch.withgoogle.com/docs/learn/device-types/
  - Stitch Docs — “How to download artifacts”: https://stitch.withgoogle.com/docs/sdk/download-artifacts/
  - Stitch Docs — “How to manage design systems”: https://stitch.withgoogle.com/docs/sdk/design-systems/
  - SiliconANGLE — “Google upgrades its Stitch AI interface development tool” (19/03/2026): https://siliconangle.com/2026/03/19/google-upgrades-stitch-ai-interface-development-tool/
  - Google AI Developers Forum — “Stitch Prompt Guide”: https://discuss.ai.google.dev/t/stitch-prompt-guide/83844
  - ITmedia — “Google、‘バイブデザイン’ツール ‘Stitch’ をβ公開” (19/03/2026): https://www.itmedia.co.jp/aiplus/article/2603/19/1260319084/

### Capacidades confirmadas

- Gera interfaces de app mobile a partir de prompts em linguagem natural e aceita imagens, texto e código como contexto no canvas; o projeto tem um design agent que acompanha o histórico do projeto.
- **Modo App/mobile:** a documentação de Device Types separa App e Web e orienta que o modo App favorece rolagem vertical, zonas de polegar e conteúdo empilhado.
- **Até 5 telas por geração:** o anúncio do Google de março de 2026, reportado pela SiliconANGLE e por outras fontes, informa que o Stitch passou a gerar até cinco telas de uma vez (a versão anterior gerava uma por vez). O número não aparece no corpo do blog oficial que consultei; tratei como capacidade confirmada por múltiplas fontes secundárias que citam o anúncio.
- **Boas práticas de prompt:** a documentação oficial recomenda começar simples, descrever a vibe com adjetivos, focar em uma tela/componente por vez e fazer uma ou duas mudanças por ajuste. O guia do fórum oficial reforça começar simples e complexificar iterando tela por tela.
- **Idioma da cópia:** a documentação oficial mostra que é possível trocar todo o texto do produto e dos botões por outro idioma com um prompt (`"Switch all product copy and button text to Spanish."`); os prompts deste projeto estão em inglês e pedem a cópia em português do Brasil.
- **Tema claro/escuro:** o recurso Edit Theme permite alterar a aparência Light ou Dark, cor de acento, raio dos componentes e fonte de uma tela.
- **Variações:** é possível gerar de 1 a 5 variações de uma tela por vez, com controle de criatividade (Refined ou Creative) e aspectos como cor, layout, imagens, fonte e texto.
- **Design system e consistência:** o Stitch trabalha com design systems por projeto, um arquivo `DESIGN.md` (exportável/importável) e mantém contexto entre mensagens na mesma sessão/projeto; o design agent acompanha a evolução do projeto.
- **Exportação:** a documentação oficial lista como artefatos baixáveis o HTML completo com Tailwind inline e a imagem de screenshot da tela (o exemplo do SDK salva `.jpeg`); a interface também permite copiar para o Figma, exportar para AI Studio/Antigravity, exportar `DESIGN.md` e usar MCP/SDK. A imprensa cita download de imagem em PNG.
- **Fluxos/protótipos:** é possível conectar telas no canvas e usar “Play” para pré-visualizar o fluxo.

### Limites e incertezas

- **Tamanho exato da tela:** a documentação não confirma controle exato de 360 × 800 dp nem de proporção; o modo App gera um enquadramento de celular. **Contorno:** os prompts pedem 360 × 800 dp e o contrato em `descricao-telas.md` fixa as dimensões, margens e adaptação de 360 a 430 dp; as imagens exportadas são referência visual, não medidas de implementação.
- **Tema claro e escuro como arquivos separados:** o Edit Theme troca a aparência da tela, mas não está documentado que ele mantém as duas versões simultaneamente como telas distintas. **Contorno:** os 32 arquivos são gerados explicitamente como pares claro/escuro nos prompts, sem depender de guardar as duas versões em uma única tela.
- **Limite de tamanho do prompt:** não há limite oficial documentado. Relatos de usuários no fórum oficial indicam que prompts acima de aproximadamente 5.000 caracteres podem omitir componentes. **Contorno:** o Prompt 1 tem 4.455 caracteres (incluindo o bloco de diretrizes gerais) e os prompts 2 a 7 têm entre 866 e 2.279 caracteres; cada prompt define no máximo 5 telas e os ajustes têm menos de 400 caracteres.
- **Limites de geração/créditos:** fontes secundárias divergem sobre cotas mensais ou diárias e o Google não publica um valor fixo estável. **Contorno:** o plano usa 7 gerações de tela (5, 5, 5, 5, 5, 5 e 2 telas) mais ajustes pontuais; se a cota do dia terminar, concluir no dia seguinte ou priorizar os ajustes.
- **Fidelidade ao Caco:** o Stitch aceita imagem de referência como contexto, mas não há garantia de reproduzir a ficha V2 do Caco com fidelidade nem de manter exatamente as áreas transparentes e o traço artesanal. **Contorno:** os prompts descrevem o Caco e permitem um placeholder discreto em tinta, fácil de remover, nas ilustrações de boas-vindas e do vazio do Histórico; as ilustrações finais do Caco nessas posições ficam adiadas para produção posterior e entram em “Ideias fora de escopo” na entrega.
- **Formato da imagem exportada:** não está confirmado na documentação se o download pela interface é PNG ou JPEG. **Contorno:** salvar em `docs/design/telas/` com o nome indicado e a extensão do arquivo exportado; preferir PNG quando houver escolha (se vier JPEG, manter o conteúdo e converter se necessário).
- **Idioma da interface do Stitch:** a interface do produto é em inglês; os prompts foram escritos em inglês e a cópia da interface é especificada em pt-BR. Não há impacto no design.
- **Telas do sistema Android:** seletor de pastas, folha de compartilhamento, configurações de permissão e notificações são exibidos pelo Android e não são desenhados no Stitch, conforme o briefing. Não é uma limitação que bloqueie o escopo.

### Contorno adotado para a divisão dos prompts

- A capacidade confirmada de até 5 telas por geração e o limite empírico de tamanho de prompt justificam dividir as 32 telas em 7 prompts sequenciais de 5, 5, 5, 5, 5, 5 e 2 telas, na mesma sessão/projeto.
- O Prompt 1 contém o bloco de diretrizes gerais copiado literalmente de `estilo-base.md`; os prompts 2 a 7 apenas informam que continuam no mesmo projeto e definem as próximas telas, sem repetir o bloco.
- A pesquisa da ferramenta de marca (Recraft) e as notas correspondentes serão registradas neste arquivo antes da escrita do prompt da Etapa B, quando houver marca.
