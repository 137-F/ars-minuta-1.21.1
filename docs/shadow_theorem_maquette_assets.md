# Assets — Maquete *O Teorema da Sombra* (Sombra Astral) (*Ars Minuta* • Grande Museu)

> Pacote de assets **100% prontos para Minecraft `1.21.1` / NeoForge `21.1.268`**, extraídos do Estúdio Visual 3D aprovado (`estudio_maquete_equacoes.html`). Nenhum código Java foi alterado e nenhum `.jar` foi compilado nesta etapa.

## Resumo da Peça

| ID do Asset | Nome Sugerido (PT-BR / EN-US) | Estética | Cuboides | Materiais | Translúcidos / Emissivos | Limites (`[-16..32]`) |
| :--- | :--- | :--- | :---: | :---: | :---: | :--- |
| `shadow_theorem_maquette` | O Teorema da Sombra / *The Shadow Theorem* | Dark Academia Noir • Sombra Astral | `118` | `18` (`32×32`) | `6` / `40` | `X[0.02..15.98] Y[0..21.35] Z[0.45..15.32]` |

### Divisão por Grupos (`5` grupos)

| Grupo | Cuboides | Conteúdo |
| :--- | :---: | :--- |
| `obsidian_plinth` | `18` | Plinto em ardósia obsidiana, bordas Art Déco em ouro, plano cartesiano, anel estelar polar giratório e plaqueta `π` |
| `chalkboard_triptych` | `24` | Tríptico de quadros-negros com moldura em ébano, lousas (`32×32`) e holofotes |
| `shadow_scholar` | `37` | Silhueta astral levitante, casaco esvoaçante, véu translúcido, halo de eclipse e centelha giratória |
| `floating_equations` | `21` | Parábola dourada, painéis translúcidos de fórmulas (`glass_formula`) e partículas estelares |
| `scholar_desk_props` | `18` | Tomos em couro obsidiana, tinteiro, gizes, atril e fólios de pergaminho |

## Arquivos Salvos (`4` arquivos em `src/main/resources/assets/arsminuta/`)

- **Modelo de Bloco (Blockbench / Java `1.21.1`):**
  `src/main/resources/assets/arsminuta/models/block/shadow_theorem_maquette.json` (`139.354` bytes)
  - `parent`: `minecraft:block/block`
  - `render_type`: `minecraft:translucent`
  - `texture_size`: `[256, 128]` (`8×4` células de `32×32`, UVs normalizados `[0..16]`)
  - `textures.atlas` / `textures.particle`: `arsminuta:block/shadow_theorem_maquette_atlas`
  - `51` elementos com rotação em eixo único (`-45`, `-22.5`, `0`, `22.5`, `45`)
- **Atlas de Texturas (`256×128` RGBA lossless PNG):**
  `src/main/resources/assets/arsminuta/textures/block/shadow_theorem_maquette_atlas.png` (`21.003` bytes, `1.395` cores únicas, `2.048` pixels translúcidos para `glass_formula` + `astral_veil`)
- **Ícone de Inventário (`32×32` RGBA lossless PNG):**
  `src/main/resources/assets/arsminuta/textures/item/shadow_theorem_maquette.png` (`520` bytes, `15` cores únicas, cantos transparentes `α=0`)
- **Modelo de Item:**
  `src/main/resources/assets/arsminuta/models/item/shadow_theorem_maquette.json` (`119` bytes)
  - `parent`: `minecraft:item/generated`
  - `textures.layer0`: `arsminuta:item/shadow_theorem_maquette`

## Checklist para a Próxima Etapa (Integração Java no *Ars Minuta*)

1. Criar `blockstates/shadow_theorem_maquette.json` seguindo o padrão `facing=north/east/south/west` de `ship_in_bottle.json`.
2. Registrar `Block` / `BlockItem` e definir `VoxelShape` (ocupa ~`1×1` em planta e ~`1,33` blocos de altura: `Y[0..21.35]`).
3. Adicionar traduções em `assets/arsminuta/lang/pt_br.json` e `en_us.json` (PT-BR como idioma primário).
4. **Regra `1.21.1` para BER (caso adicione levitação da figura e rotação do anel/centelha em Java):** nunca manter dois `VertexConsumer` do `MultiBufferSource` abertos simultaneamente — concluir 100% dos draws sólidos/cutout antes de chamar `RenderType.entityTranslucent(...)` para `glass_formula` e `astral_veil`.
5. Manter `pack.mcmeta` com `"pack_format": 34` e `"supported_formats": [34, 48]`.
6. Validar com `./gradlew runGameTestServer --offline` (`ArsMinutaGameTests`).
