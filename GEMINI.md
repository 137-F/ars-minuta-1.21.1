# Ars Minuta — Regras do Repositório (`GEMINI.md`)

- **Papel:** **Ars Minuta** é o **Pilar Principal** do modpack **Vida Tranquila** (Minecraft `1.21.1`, NeoForge `21.1.268`, Java `21`, PT-BR como idioma primário).
- **Independência:** 100% independente do *Mo' Creatures* — nunca referenciar nem acoplar lógica ou estética a ele.
- **Pilar Estético:** Elegância genuína e **alto nível de detalhes** (obras ricas, molduras, ferragens, acabamentos de colecionador). Aceitar qualquer estilo solicitado pelo usuário (vitoriano, Art Déco, Wabi-Sabi, neoclássico, Steampunk, fantasia arcana, etc.). Zero estruturas pesadas no worldgen.
- **Fluxo Visual Antes do `.jar`:** Para mudanças estéticas/modelos, atualizar o **Estúdio Visual HTML** e aguardar aprovação do usuário **antes** de compilar ou publicar um novo `.jar`.
- **Regras Técnicas Críticas (`1.21.1`):**
  - Em `BlockEntityRenderer`, **nunca** manter dois `VertexConsumer` do `MultiBufferSource` abertos simultaneamente (sempre concluir 100% dos draws sólidos/cutout antes de chamar `buffers.getBuffer(RenderType.entityTranslucent(...))`).
  - Manter `pack.mcmeta` com `"pack_format": 34` e `"supported_formats": [34, 48]`.
  - Validar mudanças de código com `./gradlew runGameTestServer --offline` (`5/5` testes em `ArsMinutaGameTests`).
  - Para Releases no GitHub (`137-F/ars-minuta-1.21.1`), versionar o JAR em `releases/` e linkar o download raw nas notas caso `uploads.github.com` recuse upload direto.
- **Guardião de Cota (Prioridade Máxima):** Antes de executar tarefas simples/rotineiras (editar texto, cor, tradução, receita, 1–2 cubos JSON, push rápido) em um modelo avançado/caro (`Neon High/Extra`, `Carbon`, `Orchestrator`), **NÃO** chame ferramentas — responda em 1–2 linhas curtas sugerindo o modelo econômico ideal (`Helium Low` ou `Medium`) e pergunte se deseja continuar mesmo assim.
- **Economia de Resposta:** Respostas concisas em PT-BR; use Markdown direto para decisões/tabelas e reserve HTML apenas para pré-visualização visual real.
