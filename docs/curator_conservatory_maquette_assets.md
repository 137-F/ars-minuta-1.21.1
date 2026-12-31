# Assets — Maquete *O Curador da Vida Tranquila* & Skin `64×64` (*Ars Minuta* • Grande Museu)

> Pacote de assets **100% prontos para Minecraft `1.21.1` / NeoForge `21.1.268`**, extraídos do Estúdio Visual 3D aprovado (`estudio_skin_curador.html`). Nenhum código Java foi alterado e nenhum `.jar` foi compilado nesta etapa.

## Resumo da Peça

| ID do Asset | Nome Sugerido (PT-BR / EN-US) | Estética | Cuboides | Atlas | Translúcidos / Emissivos | Limites (`[-16..32]`) |
| :--- | :--- | :--- | :---: | :---: | :---: | :--- |
| `curator_conservatory_maquette` | O Curador da Vida Tranquila / *Curator's Conservatory* | Conservatório Tropical • Relojoaria Astral | `98` | `256×128` (`16` tiles `32×32` + skin `64×64` embutida) | `4` / `3` | `X[-3.3..19.3] Y[0..22.65] Z[-0.15..16.15]` |

### Divisão por Grupos (`5` grupos • escala `0.50`, frente `north/-Z`)

| Grupo | Cuboides | Conteúdo |
| :--- | :---: | :--- |
| `terrace_plinth` | `18` | Terraço escalonado em travertino/nogueira, rosa-dos-ventos dourada, cantoneiras e plaqueta frontal |
| `conservatory_arch` | `23` | Arco de ferro forjado e latão, lanterna âmbar emissiva e `3` panos de vidro solar translúcidos |
| `tropical_flora` | `22` | Vasos de terracota/latão, palmeiras tropicais em camadas (`±22.5°`) e heras escalando as colunas |
| `curator_atelier` | `23` | Mesa de nogueira com cianotipia, astrolábio, caderno e café (esq.); pedestal travertino com redoma translúcida e engrenagem astral giratória (dir.) |
| `curator_figure` | `12` | Estátua fiel do Curador (`6` base + `6` relevos 3D: cabelo cacheado, lapelas/pin, punhos dobrados, **cronógrafo dourado** no pulso esquerdo inclinado `+22.5°` X, bainha e fivela nas botas) |

## Arquivos Salvos

### Skin Jogável `64×64` (Java `1.21.1` Classic 4px — fora de `assets/`)
- `docs/skins/skin_curador_vida_tranquila_64x64.png` (`1.167` bytes, `64×64` RGBA, `0` buracos na base, pele morena `#B87A59`, olhos castanhos escuros `#3B261C`, cronógrafo dourado no pulso esquerdo)

### Assets da Maquete (`4` arquivos em `src/main/resources/assets/arsminuta/`)
- **Modelo de Bloco (Blockbench / Java `1.21.1`):**
  `src/main/resources/assets/arsminuta/models/block/curator_conservatory_maquette.json` (`112.533` bytes)
  - `parent`: `minecraft:block/block`
  - `render_type`: `minecraft:translucent`
  - `texture_size`: `[256, 128]`
  - `textures.atlas` / `textures.particle`: `arsminuta:block/curator_conservatory_maquette_atlas`
  - `98` elementos · `19` rotações em eixo único (`-22.5`, `22.5`)
- **Atlas Combinado (`256×128` RGBA lossless PNG):**
  `src/main/resources/assets/arsminuta/textures/block/curator_conservatory_maquette_atlas.png` (`23.298` bytes, `1.268` cores únicas, `1.131` px translúcidos)
  - Linhas `0–1` (`y = 0..63`): `16` materiais `32×32` do conservatório
  - Quadrante inferior esquerdo (`x = 0..63, y = 64..127`): skin `64×64` oficial embutida pixel a pixel
- **Ícone de Inventário (`32×32` RGBA lossless PNG):**
  `src/main/resources/assets/arsminuta/textures/item/curator_conservatory_maquette.png` (`550` bytes, cantos transparentes `α=0`, arco dourado, palmeiras, colete verde-floresta, olhos castanhos escuros, cinto/fivela e brilho do cronógrafo dourado)
- **Modelo de Item:**
  `src/main/resources/assets/arsminuta/models/item/curator_conservatory_maquette.json` (`125` bytes)
  - `parent`: `minecraft:item/generated`
  - `textures.layer0`: `arsminuta:item/curator_conservatory_maquette`

## Checklist para a Próxima Etapa (Integração Java no *Ars Minuta*)

1. Criar `blockstates/curator_conservatory_maquette.json` seguindo o padrão `facing=north/east/south/west` de `ship_in_bottle.json`.
2. Registrar `Block` / `BlockItem` e definir `VoxelShape` (ocupa ~`1,4 × 1,0` blocos em planta e ~`1,42` blocos de altura: `Y[0..22.65]`).
3. Adicionar traduções em `assets/arsminuta/lang/pt_br.json` e `en_us.json` (PT-BR primário).
4. **Regra `1.21.1` para BER (caso anime a engrenagem astral e o astrolábio em Java):** nunca manter dois `VertexConsumer` do `MultiBufferSource` abertos simultaneamente — concluir 100% dos draws sólidos/cutout antes de `RenderType.entityTranslucent(...)`.
5. Manter `pack.mcmeta` com `"pack_format": 34` e `"supported_formats": [34, 48]`.
6. Validar com `./gradlew runGameTestServer --offline` (`ArsMinutaGameTests`).
