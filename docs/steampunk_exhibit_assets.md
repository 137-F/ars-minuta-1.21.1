# Assets — Coleção Steampunk 5-em-1 (*Ars Minuta* • Grande Museu)

> Pacote de assets **100% prontos para Minecraft `1.21.1` / NeoForge `21.1.268`**, extraídos dos Estúdios Visuais 3D aprovados. Nenhum código Java foi alterado e nenhum `.jar` foi compilado nesta etapa.

## Resumo das 5 Peças

| Parte | Posição | ID do Asset | Nome Sugerido (PT-BR / EN-US) | Cuboides | Materiais | Vidros / Emissivos | Limites (`[-16..32]`) |
| :---: | :--- | :--- | :--- | :---: | :---: | :---: | :--- |
| **1/5** | Centro | `steampunk_genius` | O Gênio Steampunk / *Steampunk Genius* | `118` | `22` | `3` / `7` | `X[1.2..14.8] Y[0..27.6] Z[1.15..14.5]` |
| **2/5** | Nordeste | `astral_sentinel` | O Sentinela Astral / *Astral Sentinel* | `120` | `19` | `2` / `3` | `X[-3.1..18.8] Y[0..31.45] Z[0.6..15.4]` |
| **3/5** | Sudoeste | `drafting_pantograph` | Prancheta & Pantógrafo / *Drafting Table & Pantograph* | `120` | `24` | `2` / `1` | `X[-1.48..18.45] Y[0..20.75] Z[-0.3..14.85]` |
| **4/5** | Noroeste | `aether_coil_rifle` | Rifle de Bobina de Éter / *Aether-Coil Rifle* | `116` | `24` | `3` / `6` | `X[-6.68..22.25] Y[0..14.18] Z[-1.55..14.65]` |
| **5/5** | Sudeste | `chronometric_globe` | Globo-Relógio Cronométrico / *Chronometric Globe* | `115` | `21` | `3` / `8` | `X[0.75..15.25] Y[0..22.65] Z[-1.55..15.25]` |

## Arquivos Salvos (`20` arquivos em `src/main/resources/assets/arsminuta/`)

Para cada `<id>` em `steampunk_genius`, `astral_sentinel`, `drafting_pantograph`, `aether_coil_rifle` e `chronometric_globe`:

- **Modelo de Bloco (Blockbench / Java `1.21.1`):**
  `src/main/resources/assets/arsminuta/models/block/<id>.json`
  - `parent`: `minecraft:block/block`
  - `render_type`: `minecraft:translucent`
  - `texture_size`: `[256, 128]` (`8×4` células de `32×32`, UVs normalizados `[0..16]`)
  - `textures.atlas` / `textures.particle`: `arsminuta:block/<id>_atlas`
- **Atlas de Texturas (`256×128` RGBA lossless PNG):**
  `src/main/resources/assets/arsminuta/textures/block/<id>_atlas.png`
- **Ícone de Inventário (`32×32` RGBA lossless PNG):**
  `src/main/resources/assets/arsminuta/textures/item/<id>.png`
- **Modelo de Item:**
  `src/main/resources/assets/arsminuta/models/item/<id>.json`
  - `parent`: `minecraft:item/generated`
  - `textures.layer0`: `arsminuta:item/<id>`

## Checklist para a Próxima Etapa (Integração Java no Chat do *Ars Minuta*)

1. Criar `blockstates/<id>.json` seguindo o padrão `facing=north/east/south/west` de `ship_in_bottle.json` (se forem blocos posicionáveis com rotação horizontal).
2. Registrar `Block` / `BlockItem` e definir `VoxelShape` adequado (destaque: `aether_coil_rifle` ocupa largura ~`1.8` blocos em `X[-6.68..22.25]`; `steampunk_genius` e `astral_sentinel` chegam perto de `2` blocos de altura).
3. Adicionar traduções em `assets/arsminuta/lang/pt_br.json` e `en_us.json` (mantendo PT-BR como idioma primário).
4. **Regra `1.21.1` para BER (caso adicione animações de engrenagens/turbilhão em Java):** nunca manter dois `VertexConsumer` do `MultiBufferSource` abertos simultaneamente — concluir 100% dos draws sólidos/cutout antes de `RenderType.entityTranslucent(...)`.
5. Manter `pack.mcmeta` com `"pack_format": 34` e `"supported_formats": [34, 48]`.
6. Validar com `./gradlew runGameTestServer --offline` (`ArsMinutaGameTests`).
