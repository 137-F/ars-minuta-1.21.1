# Ars Minuta — Regras do Projeto Vida Tranquila (`GEMINI.md`)

- **Papel:** **Ars Minuta** é o primeiro mod autoral do Grande Museu para o modpack **Vida Tranquila** (coordenado pelo chat principal da **Aurelia** • Minecraft `1.21.1`, NeoForge `21.1.268`, Java `21`, PT-BR + EN-US). 100% independente do *Mo' Creatures*.
- **Estética:** O mais elegante, belo e rico em detalhes possível, aberto a qualquer estilo pedido pelo usuário (do vitoriano ao Steampunk). Zero estruturas pesadas no worldgen e zero mob-griefing.
- **Preview-First & Checklist:** Validar mudanças estéticas no **Estúdio Visual HTML** antes de compilar `.jar`, e apresentar tabela comparativa curta antes de alterar mecânicas ou balanceamento.
- **Guardião de Cota Bidirecional (Prioridade Máxima):** Antes de agir, se o pedido for **LEVE** em modelo caro (`Neon High/Extra`, `Carbon`, `Orchestrator`) **OU** **COMPLEXO** em modelo leve (`Helium Low`, `Hydrogen`), **PARE** sem chamar ferramentas e avise em 1–2 linhas qual modelo/nível exato escolher.
- **Regras Técnicas Críticas (`1.21.1`):**
  - Em `BlockEntityRenderer`, **nunca** manter dois `VertexConsumer` do `MultiBufferSource` abertos simultaneamente (sempre concluir 100% dos draws sólidos/cutout antes de chamar `buffers.getBuffer(RenderType.entityTranslucent(...))`).
  - Manter `pack.mcmeta` com `"pack_format": 34` e `"supported_formats": [34, 48]`; zero assets órfãos; validar com `./gradlew runGameTestServer --offline` (`5/5` GameTests).
  - Para Releases (`137-F/ars-minuta-1.21.1`), versionar o JAR em `releases/` com `SHA-256` e linkar o raw nas notas.
- **Comunicação:** Concisa em PT-BR, no formato de menor gasto sem perder qualidade, separando sempre o que foi verificado headless do que requer validação visual in-game. (Regra completa em `constituicao_vida_tranquila.md` no projeto.)
