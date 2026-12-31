package com.vidatranquila.arsminuta.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.vidatranquila.arsminuta.ArsMinuta;
import com.vidatranquila.arsminuta.block.FigurineDisplayCaseBlock;
import com.vidatranquila.arsminuta.block.ShipInBottleBlock;
import com.vidatranquila.arsminuta.block.entity.FigurineDisplayCaseBlockEntity;
import com.vidatranquila.arsminuta.block.entity.MaquettePlinthBlockEntity;
import com.vidatranquila.arsminuta.block.entity.ShipInBottleBlockEntity;
import com.vidatranquila.arsminuta.content.BottleShipType;
import com.vidatranquila.arsminuta.content.DioramaSampleType;
import com.vidatranquila.arsminuta.content.FigurineFinish;
import com.vidatranquila.arsminuta.content.FigurineType;
import com.vidatranquila.arsminuta.item.CollectibleItems;
import com.vidatranquila.arsminuta.item.FigurineItem;
import com.vidatranquila.arsminuta.maquette.MaquetteRaycaster;
import com.vidatranquila.arsminuta.registry.AMBlockEntities;
import com.vidatranquila.arsminuta.registry.AMDataComponents;
import com.vidatranquila.arsminuta.registry.AMDataComponents.BottleShipData;
import com.vidatranquila.arsminuta.registry.AMDataComponents.FigurineData;
import com.vidatranquila.arsminuta.registry.AMDataComponents.PlacedFigurine;
import com.vidatranquila.arsminuta.registry.AMItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

public final class AMClientRenderers {

    public record MicroQuad(
            Direction face,
            float x0, float y0, float z0,
            float x1, float y1, float z1,
            float u0, float v0, float u1, float v1,
            int r, int g, int b, int a,
            boolean emissive,
            boolean translucent
    ) {
    }

    /**
     * Renders an understated, aristocratic Museum Placard billboard above a titled exhibit
     * ONLY when the curator aims directly at it within gallery inspection distance.
     */
    public static void renderFocusedMuseumPlacard(Font font, BlockPos pos, Component titleLine, float yOffset,
                                                  PoseStack poseStack, MultiBufferSource buffers) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !(mc.hitResult instanceof BlockHitResult bhr) || !bhr.getBlockPos().equals(pos)) {
            return;
        }
        if (mc.player.distanceToSqr(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) > 22.0D) {
            return;
        }

        poseStack.pushPose();
        poseStack.translate(0.5F, yOffset, 0.5F);
        poseStack.mulPose(mc.getEntityRenderDispatcher().cameraOrientation());
        float scale = 0.0145F;
        poseStack.scale(scale, -scale, scale);

        Matrix4f matrix = poseStack.last().pose();
        float x = -font.width(titleLine) / 2.0F;
        font.drawInBatch(titleLine, x, 0.0F, 0xFFF7DC88, false, matrix, buffers,
                Font.DisplayMode.NORMAL, 0x881A0E13, LightTexture.FULL_BRIGHT);
        poseStack.popPose();
    }

    /**
     * High-FPS Cached Face-Culled 1:16 Maquette Renderer + Placed 3D Figurines + Ornate Finial Glass Cloche.
     */
    public static class MaquettePlinthRenderer implements BlockEntityRenderer<MaquettePlinthBlockEntity> {
        private final Font font;

        public MaquettePlinthRenderer(BlockEntityRendererProvider.Context ctx) {
            this.font = ctx.getFont();
        }

        @Override
        @SuppressWarnings("unchecked")
        public void render(MaquettePlinthBlockEntity be, float partialTick, PoseStack poseStack,
                           MultiBufferSource buffers, int packedLight, int packedOverlay) {
            if (be.getFilledCount() > 0) {
                List<MicroQuad> mesh;
                if (be.clientMeshCache instanceof List<?> cached && be.clientCachedRevision == be.getMeshRevision()) {
                    mesh = (List<MicroQuad>) cached;
                } else {
                    mesh = bakeCulledMesh(be);
                    be.clientMeshCache = mesh;
                    be.clientCachedRevision = be.getMeshRevision();
                }

                if (!mesh.isEmpty()) {
                    PoseStack.Pose pose = poseStack.last();
                    boolean hasTranslucent = false;

                    // Pass 1: Opaque / cutout micro-blocks (never hold two VertexConsumers from MultiBufferSource at once!)
                    VertexConsumer cutoutVc = null;
                    for (MicroQuad q : mesh) {
                        if (q.translucent()) {
                            hasTranslucent = true;
                            continue;
                        }
                        if (cutoutVc == null) {
                            cutoutVc = buffers.getBuffer(Sheets.cutoutBlockSheet());
                        }
                        int light = q.emissive() ? LightTexture.FULL_BRIGHT : packedLight;
                        emitFace(pose, cutoutVc, q, light);
                    }

                    // Pass 2: Translucent micro-blocks (stained glass, resin water, ice)
                    if (hasTranslucent) {
                        VertexConsumer transVc = buffers.getBuffer(Sheets.translucentCullBlockSheet());
                        for (MicroQuad q : mesh) {
                            if (!q.translucent()) continue;
                            int light = q.emissive() ? LightTexture.FULL_BRIGHT : packedLight;
                            emitFace(pose, transVc, q, light);
                        }
                    }
                }
            }

            // Render placed 1:16 Collectible 3D Figurines
            List<PlacedFigurine> figs = be.getFigurines();
            if (!figs.isEmpty()) {
                for (PlacedFigurine fig : figs) {
                    poseStack.pushPose();
                    float wx = (fig.mx() + 0.5F) / 16.0F;
                    float wy = (float) MaquetteRaycaster.BASE_Y + (fig.my() / 16.0F);
                    float wz = (fig.mz() + 0.5F) / 16.0F;
                    poseStack.translate(wx, wy, wz);
                    poseStack.mulPose(Axis.YP.rotationDegrees(-fig.rotation16() * 22.5F));
                    // Scale figurine neatly to ~2.2 micro-blocks tall (realistic 1:16 human scale!)
                    float s = 0.135F;
                    poseStack.scale(s, s, s);
                    MiniatureGeometryHelper.renderFigurine(poseStack, buffers,
                            FigurineType.byId(fig.typeId()), FigurineFinish.byId(fig.finishId()), packedLight);
                    poseStack.popPose();
                }
            }

            // Render Victorian Antique Brass Frame, Finial & Bevelled Crystal Cloche when sealed
            if (be.hasCloche()) {
                int brass = 0xFFD4A647;
                int darkBrass = 0xFF9E7428;
                float min = 0.015F, max = 0.985F, y0 = 0.125F, y1 = 1.125F, t = 0.018F;

                // Pass 1: Solid brass pilasters, cornice & turned Imperial finial
                VertexConsumer solid = buffers.getBuffer(RenderType.entityCutoutNoCull(MiniatureGeometryHelper.WHITE_TEX));
                MiniatureGeometryHelper.drawBox(poseStack, solid, min, y0, min, min + t, y1, min + t, brass, packedLight);
                MiniatureGeometryHelper.drawBox(poseStack, solid, max - t, y0, min, max, y1, min + t, brass, packedLight);
                MiniatureGeometryHelper.drawBox(poseStack, solid, min, y0, max - t, min + t, y1, max, brass, packedLight);
                MiniatureGeometryHelper.drawBox(poseStack, solid, max - t, y0, max - t, max, y1, max, brass, packedLight);

                MiniatureGeometryHelper.drawBox(poseStack, solid, min, y1 - t, min, max, y1, min + t, brass, packedLight);
                MiniatureGeometryHelper.drawBox(poseStack, solid, min, y1 - t, max - t, max, y1, max, brass, packedLight);
                MiniatureGeometryHelper.drawBox(poseStack, solid, min, y1 - t, min + t, min + t, y1, max - t, brass, packedLight);
                MiniatureGeometryHelper.drawBox(poseStack, solid, max - t, y1 - t, min + t, max, y1, max - t, brass, packedLight);

                MiniatureGeometryHelper.drawBox(poseStack, solid, 0.44F, y1, 0.44F, 0.56F, y1 + 0.018F, 0.56F, darkBrass, packedLight);
                MiniatureGeometryHelper.drawBox(poseStack, solid, 0.475F, y1 + 0.018F, 0.475F, 0.525F, y1 + 0.058F, 0.525F, brass, packedLight);

                // Pass 2: Acquire translucent buffer ONLY AFTER all solid draws finish!
                VertexConsumer trans = buffers.getBuffer(RenderType.entityTranslucent(MiniatureGeometryHelper.WHITE_TEX));
                MiniatureGeometryHelper.drawBox(poseStack, trans, min + 0.004F, y0, min + 0.004F, max - 0.004F, y1 - 0.004F, max - 0.004F,
                        0x22DCF6FF, packedLight);
            }

            // Floating Museum Placard when curator focuses on a titled or cloched exhibit
            if (!be.getTitle().isEmpty() || be.hasCloche()) {
                Component titleComp = be.getTitle().isEmpty()
                        ? Component.translatable("arsminuta.plaque.untitled")
                        : (be.getTitle().contains("_") && !be.getTitle().contains(" ")
                        ? Component.translatable("arsminuta.preset." + be.getTitle())
                        : Component.literal(be.getTitle()));
                Component placard = Component.literal("« ").append(titleComp).append(" »");
                renderFocusedMuseumPlacard(this.font, be.getBlockPos(), placard, be.hasCloche() ? 1.30F : 1.18F, poseStack, buffers);
            }
        }

        private static List<MicroQuad> bakeCulledMesh(MaquettePlinthBlockEntity be) {
            List<MicroQuad> out = new ArrayList<>(Math.min(4096, be.getFilledCount() * 3));
            Minecraft mc = Minecraft.getInstance();
            BlockRenderDispatcher dispatcher = mc.getBlockRenderer();
            BlockColors blockColors = mc.getBlockColors();
            Level level = be.getLevel();
            BlockPos worldPos = be.getBlockPos();
            RandomSource rand = RandomSource.create(42L);

            for (int my = 0; my < 16; my++) {
                for (int mz = 0; mz < 16; mz++) {
                    for (int mx = 0; mx < 16; mx++) {
                        BlockState st = be.getMicroBlock(mx, my, mz);
                        if (st.isAir()) continue;

                        boolean translucent = !st.canOcclude();
                        boolean emissive = st.getLightEmission() >= 8;
                        BakedModel model = dispatcher.getBlockModel(st);
                        TextureAtlasSprite fallback = model.getParticleIcon(ModelData.EMPTY);

                        float x0 = mx / 16.0F;
                        float x1 = (mx + 1) / 16.0F;
                        float y0 = (float) MaquetteRaycaster.BASE_Y + (my / 16.0F);
                        float y1 = (float) MaquetteRaycaster.BASE_Y + ((my + 1) / 16.0F);
                        float z0 = mz / 16.0F;
                        float z1 = (mz + 1) / 16.0F;

                        for (Direction dir : Direction.values()) {
                            int nx = mx + dir.getStepX();
                            int ny = my + dir.getStepY();
                            int nz = mz + dir.getStepZ();
                            if (be.inBounds(nx, ny, nz)) {
                                BlockState neighbor = be.getMicroBlock(nx, ny, nz);
                                if (!neighbor.isAir()) {
                                    // Cull face if neighbor is opaque OR identical block (e.g., seamless stained-glass sea!)
                                    if (neighbor.canOcclude() || neighbor.getBlock() == st.getBlock()) {
                                        continue;
                                    }
                                }
                            }

                            rand.setSeed(42L);
                            List<BakedQuad> quads = model.getQuads(st, dir, rand, ModelData.EMPTY, null);
                            if (quads.isEmpty()) {
                                quads = model.getQuads(st, null, rand, ModelData.EMPTY, null);
                            }
                            TextureAtlasSprite sprite = quads.isEmpty() ? fallback : quads.get(0).getSprite();
                            int tintIndex = quads.isEmpty() ? -1 : quads.get(0).getTintIndex();

                            int rgb = 0xFFFFFF;
                            if (tintIndex >= 0 && level != null) {
                                int col = blockColors.getColor(st, level, worldPos, tintIndex);
                                if (col != -1) rgb = col;
                            }

                            float shade = switch (dir) {
                                case DOWN -> 0.55F;
                                case UP -> 1.0F;
                                case NORTH, SOUTH -> 0.84F;
                                case WEST, EAST -> 0.68F;
                            };
                            int r = Math.min(255, (int) (((rgb >> 16) & 0xFF) * shade));
                            int g = Math.min(255, (int) (((rgb >> 8) & 0xFF) * shade));
                            int b = Math.min(255, (int) ((rgb & 0xFF) * shade));
                            int a = translucent ? 190 : 255;

                            out.add(new MicroQuad(
                                    dir, x0, y0, z0, x1, y1, z1,
                                    sprite.getU0(), sprite.getV0(), sprite.getU1(), sprite.getV1(),
                                    r, g, b, a, emissive, translucent
                            ));
                        }
                    }
                }
            }
            return out;
        }

        private static void emitFace(PoseStack.Pose pose, VertexConsumer vc, MicroQuad q, int light) {
            float x0 = q.x0(), y0 = q.y0(), z0 = q.z0();
            float x1 = q.x1(), y1 = q.y1(), z1 = q.z1();
            float u0 = q.u0(), v0 = q.v0(), u1 = q.u1(), v1 = q.v1();
            int r = q.r(), g = q.g(), b = q.b(), a = q.a();

            switch (q.face()) {
                case UP -> {
                    vtx(pose, vc, x0, y1, z0, u0, v0, r, g, b, a, light, 0, 1, 0);
                    vtx(pose, vc, x0, y1, z1, u0, v1, r, g, b, a, light, 0, 1, 0);
                    vtx(pose, vc, x1, y1, z1, u1, v1, r, g, b, a, light, 0, 1, 0);
                    vtx(pose, vc, x1, y1, z0, u1, v0, r, g, b, a, light, 0, 1, 0);
                }
                case DOWN -> {
                    vtx(pose, vc, x0, y0, z1, u0, v0, r, g, b, a, light, 0, -1, 0);
                    vtx(pose, vc, x0, y0, z0, u0, v1, r, g, b, a, light, 0, -1, 0);
                    vtx(pose, vc, x1, y0, z0, u1, v1, r, g, b, a, light, 0, -1, 0);
                    vtx(pose, vc, x1, y0, z1, u1, v0, r, g, b, a, light, 0, -1, 0);
                }
                case NORTH -> {
                    vtx(pose, vc, x1, y1, z0, u0, v0, r, g, b, a, light, 0, 0, -1);
                    vtx(pose, vc, x1, y0, z0, u0, v1, r, g, b, a, light, 0, 0, -1);
                    vtx(pose, vc, x0, y0, z0, u1, v1, r, g, b, a, light, 0, 0, -1);
                    vtx(pose, vc, x0, y1, z0, u1, v0, r, g, b, a, light, 0, 0, -1);
                }
                case SOUTH -> {
                    vtx(pose, vc, x0, y1, z1, u0, v0, r, g, b, a, light, 0, 0, 1);
                    vtx(pose, vc, x0, y0, z1, u0, v1, r, g, b, a, light, 0, 0, 1);
                    vtx(pose, vc, x1, y0, z1, u1, v1, r, g, b, a, light, 0, 0, 1);
                    vtx(pose, vc, x1, y1, z1, u1, v0, r, g, b, a, light, 0, 0, 1);
                }
                case WEST -> {
                    vtx(pose, vc, x0, y1, z0, u0, v0, r, g, b, a, light, -1, 0, 0);
                    vtx(pose, vc, x0, y0, z0, u0, v1, r, g, b, a, light, -1, 0, 0);
                    vtx(pose, vc, x0, y0, z1, u1, v1, r, g, b, a, light, -1, 0, 0);
                    vtx(pose, vc, x0, y1, z1, u1, v0, r, g, b, a, light, -1, 0, 0);
                }
                case EAST -> {
                    vtx(pose, vc, x1, y1, z1, u0, v0, r, g, b, a, light, 1, 0, 0);
                    vtx(pose, vc, x1, y0, z1, u0, v1, r, g, b, a, light, 1, 0, 0);
                    vtx(pose, vc, x1, y0, z0, u1, v1, r, g, b, a, light, 1, 0, 0);
                    vtx(pose, vc, x1, y1, z0, u1, v0, r, g, b, a, light, 1, 0, 0);
                }
            }
        }

        private static void vtx(PoseStack.Pose pose, VertexConsumer vc,
                                float x, float y, float z, float u, float v,
                                int r, int g, int b, int a, int light, float nx, float ny, float nz) {
            vc.addVertex(pose, x, y, z)
                    .setColor(r, g, b, a)
                    .setUv(u, v)
                    .setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(light)
                    .setNormal(pose, nx, ny, nz);
        }
    }

    /**
     * 12-Niche Stepped Burgundy Velvet Vitrine Renderer (glass & brass mullions baked into 3D block model).
     */
    public static class FigurineDisplayCaseRenderer implements BlockEntityRenderer<FigurineDisplayCaseBlockEntity> {

        public FigurineDisplayCaseRenderer(BlockEntityRendererProvider.Context ctx) {
        }

        @Override
        public void render(FigurineDisplayCaseBlockEntity be, float partialTick, PoseStack poseStack,
                           MultiBufferSource buffers, int packedLight, int packedOverlay) {
            if (be.getFilledCount() == 0) return;

            Direction facing = be.getBlockState().getValue(FigurineDisplayCaseBlock.FACING);
            poseStack.pushPose();
            poseStack.translate(0.5D, 0.0D, 0.5D);
            poseStack.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));

            for (int row = 0; row < 3; row++) {
                float tierY = switch (row) {
                    case 0 -> 0.156F;
                    case 1 -> 0.350F;
                    default -> 0.563F;
                };
                float tierZ = -0.22F + row * 0.23F;
                for (int col = 0; col < 4; col++) {
                    int idx = row * 4 + col;
                    FigurineData d = be.getSlot(idx);
                    if (d == null) continue;

                    poseStack.pushPose();
                    float x = -0.285F + col * 0.19F;
                    poseStack.translate(x, tierY, tierZ);
                    float scale = 0.21F;
                    poseStack.scale(scale, scale, scale);
                    MiniatureGeometryHelper.renderFigurine(poseStack, buffers,
                            FigurineType.byId(d.typeId()), FigurineFinish.byId(d.finishId()), packedLight);
                    poseStack.popPose();
                }
            }
            poseStack.popPose();
        }
    }

    /**
     * Artisanal 3D Ship / Nautilus / Airship inside Faceted Crystal Blown-Glass Bottle across all 4 assembly stages!
     */
    public static class ShipInBottleRenderer implements BlockEntityRenderer<ShipInBottleBlockEntity> {
        private final Font font;

        public ShipInBottleRenderer(BlockEntityRendererProvider.Context ctx) {
            this.font = ctx.getFont();
        }

        @Override
        public void render(ShipInBottleBlockEntity be, float partialTick, PoseStack poseStack,
                           MultiBufferSource buffers, int packedLight, int packedOverlay) {
            Direction facing = be.getBlockState().getValue(ShipInBottleBlock.FACING);
            int stage = be.getStage();
            BottleShipType ship = be.getShipType();
            int shipLight = ship.emissive() && stage >= 2 ? LightTexture.FULL_BRIGHT : packedLight;

            poseStack.pushPose();
            poseStack.translate(0.5D, 0.0D, 0.5D);
            poseStack.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));

            // Pass 1 (Solid): Miniature Ship / Nautilus / Airship + Cork & Wax Signet
            if (stage >= 2) {
                VertexConsumer solid = buffers.getBuffer(RenderType.entityCutoutNoCull(MiniatureGeometryHelper.WHITE_TEX));
                int brassTrim = 0xFFD8AB4C;
                if (ship == BottleShipType.BRASS_NAUTILUS) {
                    // Cigar-shaped riveted brass submarine + dorsal raker fin + glowing cyan portholes
                    MiniatureGeometryHelper.drawBox(poseStack, solid, -0.072F, 0.22F, -0.24F, 0.072F, 0.34F, 0.18F,
                            ship.hullColor(), shipLight);
                    MiniatureGeometryHelper.drawBox(poseStack, solid, -0.042F, 0.34F, -0.07F, 0.042F, 0.415F, 0.04F,
                            ship.hullColor(), shipLight);
                    MiniatureGeometryHelper.drawBox(poseStack, solid, -0.01F, 0.34F, -0.20F, 0.01F, 0.385F, 0.15F,
                            brassTrim, shipLight);
                    MiniatureGeometryHelper.drawBox(poseStack, solid, -0.082F, 0.265F, -0.16F, 0.082F, 0.305F, 0.10F,
                            ship.sailColor(), LightTexture.FULL_BRIGHT);
                } else if (ship == BottleShipType.CLOCKWORK_AIRSHIP) {
                    // Mahogany gondola + twin brass outrigger propellers + overhead dirigible envelope
                    MiniatureGeometryHelper.drawBox(poseStack, solid, -0.052F, 0.215F, -0.15F, 0.052F, 0.275F, 0.10F,
                            ship.hullColor(), shipLight);
                    MiniatureGeometryHelper.drawBox(poseStack, solid, -0.085F, 0.235F, -0.04F, 0.085F, 0.26F, 0.02F,
                            brassTrim, shipLight);
                    float envY = stage >= 3 ? 0.325F : 0.27F;
                    MiniatureGeometryHelper.drawBox(poseStack, solid, -0.112F, envY, -0.25F, 0.112F, envY + 0.145F, 0.19F,
                            ship.sailColor(), shipLight);
                    MiniatureGeometryHelper.drawBox(poseStack, solid, -0.118F, envY + 0.055F, -0.255F, 0.118F, envY + 0.08F, 0.195F,
                            brassTrim, shipLight);
                } else {
                    // Tapered Ship Hull + Brass Gunwale Sheer Stripe + Quarterdeck Poop Cabin + Bowsprit
                    MiniatureGeometryHelper.drawBox(poseStack, solid, -0.055F, 0.20F, -0.21F, 0.055F, 0.23F, 0.15F,
                            ship.hullColor(), shipLight);
                    MiniatureGeometryHelper.drawBox(poseStack, solid, -0.078F, 0.23F, -0.23F, 0.078F, 0.295F, 0.165F,
                            ship.hullColor(), shipLight);
                    // Gilded gunwale sheer stripe
                    MiniatureGeometryHelper.drawBox(poseStack, solid, -0.081F, 0.272F, -0.22F, 0.081F, 0.286F, 0.168F,
                            brassTrim, shipLight);
                    // Raised stern castle
                    MiniatureGeometryHelper.drawBox(poseStack, solid, -0.068F, 0.295F, 0.06F, 0.068F, 0.345F, 0.165F,
                            ship.hullColor(), shipLight);
                    // Bowsprit spar
                    MiniatureGeometryHelper.drawBox(poseStack, solid, -0.014F, 0.278F, -0.32F, 0.014F, 0.304F, -0.20F,
                            0xFF9C7644, shipLight);

                    if (ship == BottleShipType.PADDLE_STEAMER) {
                        // Twin side paddlewheel housings + brass-collared funnel
                        MiniatureGeometryHelper.drawBox(poseStack, solid, -0.112F, 0.225F, -0.06F, -0.078F, 0.305F, 0.04F,
                                brassTrim, shipLight);
                        MiniatureGeometryHelper.drawBox(poseStack, solid, 0.078F, 0.225F, -0.06F, 0.112F, 0.305F, 0.04F,
                                brassTrim, shipLight);
                        MiniatureGeometryHelper.drawBox(poseStack, solid, -0.024F, 0.295F, -0.05F, 0.024F, 0.44F, -0.002F,
                                0xFF282423, shipLight);
                        MiniatureGeometryHelper.drawBox(poseStack, solid, -0.028F, 0.40F, -0.054F, 0.028F, 0.425F, 0.002F,
                                brassTrim, shipLight);
                    }

                    int mastCount = Math.max(1, ship.masts());
                    if (stage == 2) {
                        // Stage 2: Masts & yards still folded flat along the deck!
                        MiniatureGeometryHelper.drawBox(poseStack, solid, -0.025F, 0.30F, -0.20F, 0.025F, 0.33F, 0.14F,
                                ship.sailColor(), shipLight);
                    } else {
                        // Stage >= 3: Masts, cross-yards, billowed sails & royal pennant raised inside the bottle!
                        for (int m = 0; m < mastCount; m++) {
                            float mz = -0.14F + m * (mastCount == 1 ? 0.01F : (0.22F / (mastCount - 1)));
                            boolean mainMast = (m == mastCount / 2);
                            float topY = mainMast ? 0.495F : 0.465F;
                            // Mast spar
                            MiniatureGeometryHelper.drawBox(poseStack, solid, -0.011F, 0.295F, mz - 0.011F,
                                    0.011F, topY, mz + 0.011F, 0xFF8B6234, shipLight);
                            // Upper & lower cross-yards
                            MiniatureGeometryHelper.drawBox(poseStack, solid, -0.118F, topY - 0.035F, mz - 0.016F,
                                    0.118F, topY - 0.020F, mz - 0.004F, 0xFF755028, shipLight);
                            // Billowed square/lateen sail
                            MiniatureGeometryHelper.drawBox(poseStack, solid, -0.11F, 0.33F, mz - 0.026F,
                                    0.11F, topY - 0.03F, mz - 0.012F, ship.sailColor(), shipLight);
                            // Fluttering golden/crimson masthead pennant on mainmast
                            if (mainMast) {
                                MiniatureGeometryHelper.drawBox(poseStack, solid, -0.008F, topY - 0.01F, mz,
                                        0.008F, topY + 0.012F, mz + 0.065F, brassTrim, shipLight);
                            }
                        }
                    }
                }

                // Stage == 4: Natural Cork + Imperial Crimson Sealing Wax with Embossed Gold Signet!
                if (stage >= 4) {
                    MiniatureGeometryHelper.drawBox(poseStack, solid, -0.052F, 0.27F, -0.46F, 0.052F, 0.37F, -0.39F,
                            0xFFB88454, packedLight);
                    MiniatureGeometryHelper.drawBox(poseStack, solid, -0.066F, 0.255F, -0.495F, 0.066F, 0.385F, -0.445F,
                            0xFFA82028, packedLight);
                    MiniatureGeometryHelper.drawBox(poseStack, solid, -0.034F, 0.29F, -0.502F, 0.034F, 0.35F, -0.492F,
                            0xFFE2B44D, packedLight);
                }
            }

            // Pass 2 (Translucent): Resin sea & Faceted Blown-Glass Bottle (acquired ONLY AFTER all solid draws finish!)
            VertexConsumer trans = buffers.getBuffer(RenderType.entityTranslucent(MiniatureGeometryHelper.WHITE_TEX));
            if (stage >= 1) {
                int seaTint = stage >= 2 ? ship.seaColor() : be.getSampleType().tint();
                int translucentSea = FastColor.ARGB32.color(192,
                        FastColor.ARGB32.red(seaTint), FastColor.ARGB32.green(seaTint), FastColor.ARGB32.blue(seaTint));
                MiniatureGeometryHelper.drawBox(poseStack, trans, -0.168F, 0.155F, -0.31F, 0.168F, 0.242F, 0.265F,
                        translucentSea, shipLight);
                if (stage >= 2) {
                    MiniatureGeometryHelper.drawBox(poseStack, trans, -0.09F, 0.240F, -0.25F, 0.09F, 0.247F, 0.18F,
                            0x48FFFFFF, shipLight);
                }
            }

            // Faceted Blown-Glass Bottle: main chamber + tapered shoulder + bottleneck + flanged lip + specular gleam!
            MiniatureGeometryHelper.drawBox(poseStack, trans, -0.195F, 0.14F, -0.32F, 0.195F, 0.525F, 0.285F,
                    0x2EDCF6FF, packedLight);
            MiniatureGeometryHelper.drawBox(poseStack, trans, -0.135F, 0.20F, -0.385F, 0.135F, 0.455F, -0.32F,
                    0x36DCF6FF, packedLight);
            MiniatureGeometryHelper.drawBox(poseStack, trans, -0.075F, 0.25F, -0.465F, 0.075F, 0.395F, -0.385F,
                    0x42DCF6FF, packedLight);
            MiniatureGeometryHelper.drawBox(poseStack, trans, -0.088F, 0.24F, -0.482F, 0.088F, 0.405F, -0.462F,
                    0x52E8FAFF, packedLight);
            MiniatureGeometryHelper.drawBox(poseStack, trans, -0.12F, 0.515F, -0.29F, -0.06F, 0.528F, 0.25F,
                    0x4CFFFFFF, packedLight);

            poseStack.popPose();

            if (stage == 4) {
                Component placard = Component.literal("« ")
                        .append(Component.translatable(ship.translationKey()))
                        .append(" » ")
                        .append(Component.literal(be.getGrade().stars()));
                renderFocusedMuseumPlacard(this.font, be.getBlockPos(), placard, 0.72F, poseStack, buffers);
            }
        }
    }

    @EventBusSubscriber(modid = ArsMinuta.MOD_ID, value = Dist.CLIENT)
    public static class ModClientEvents {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            event.enqueueWork(() -> ItemProperties.register(
                    AMItems.SHIP_IN_BOTTLE.get(),
                    ResourceLocation.fromNamespaceAndPath(ArsMinuta.MOD_ID, "filled"),
                    (stack, level, entity, seed) -> {
                        BottleShipData d = stack.get(AMDataComponents.BOTTLE_SHIP.get());
                        return (d != null && d.stage() >= 1) ? 1.0F : 0.0F;
                    }
            ));
        }

        @SubscribeEvent
        public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerBlockEntityRenderer(AMBlockEntities.MAQUETTE_PLINTH.get(), MaquettePlinthRenderer::new);
            event.registerBlockEntityRenderer(AMBlockEntities.FIGURINE_DISPLAY_CASE.get(), FigurineDisplayCaseRenderer::new);
            event.registerBlockEntityRenderer(AMBlockEntities.SHIP_IN_BOTTLE.get(), ShipInBottleRenderer::new);
        }

        @SubscribeEvent
        public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
            // 1. All 144 Figurine variants (36 characters x 4 finishes) dynamically tinted in inventory!
            event.register((stack, tintIndex) -> {
                if (tintIndex == 1) {
                    FigurineType t = FigurineItem.getType(stack);
                    FigurineFinish f = FigurineItem.getFinish(stack);
                    return FastColor.ARGB32.opaque(MiniatureGeometryHelper.resolveColor(t.bodyColor(), f, 1.02F));
                }
                if (tintIndex == 2) {
                    FigurineType t = FigurineItem.getType(stack);
                    FigurineFinish f = FigurineItem.getFinish(stack);
                    return FastColor.ARGB32.opaque(MiniatureGeometryHelper.resolveColor(t.accentColor(), f, 1.12F));
                }
                return 0xFFFFFFFF;
            }, AMItems.FIGURINE.get());

            // 2. All 6 Environmental Diorama Samples glow in their authentic apothecary hue!
            event.register((stack, tintIndex) -> {
                if (tintIndex == 1) {
                    return FastColor.ARGB32.opaque(CollectibleItems.DioramaSampleItem.getSample(stack).tint());
                }
                return 0xFFFFFFFF;
            }, AMItems.DIORAMA_SAMPLE.get());

            // 3. All 12 Folded Naval Hull Kits match their exact timber & sail colors!
            event.register((stack, tintIndex) -> {
                BottleShipType ship = CollectibleItems.NavalHullKitItem.getShip(stack);
                if (tintIndex == 0) {
                    return FastColor.ARGB32.opaque(ship.hullColor());
                }
                if (tintIndex == 1) {
                    return FastColor.ARGB32.opaque(ship.sailColor());
                }
                return 0xFFFFFFFF;
            }, AMItems.NAVAL_HULL_KIT.get());

            // 4. All 12 Completed Ships-in-Bottles display their distinct sea resin & sail colors!
            event.register((stack, tintIndex) -> {
                BottleShipData d = stack.get(AMDataComponents.BOTTLE_SHIP.get());
                if (d == null) return 0xFFFFFFFF;
                BottleShipType ship = BottleShipType.byId(d.shipId());
                if (tintIndex == 1) {
                    int sea = d.stage() >= 2 ? ship.seaColor() : DioramaSampleType.ABYSSAL_FOAM.tint();
                    return FastColor.ARGB32.opaque(sea);
                }
                if (tintIndex == 2) {
                    return FastColor.ARGB32.opaque(d.stage() >= 2 ? ship.sailColor() : 0xFFE8F6FF);
                }
                return 0xFFFFFFFF;
            }, AMItems.SHIP_IN_BOTTLE.get());
        }
    }

    @EventBusSubscriber(modid = ArsMinuta.MOD_ID, value = Dist.CLIENT)
    public static class GameClientEvents {
        /**
         * Renders a crisp golden 1/16 sub-voxel wireframe highlight when aiming Modeler's Tools or Figurines
         * at an unsealed MaquettePlinthBlock!
         */
        @SubscribeEvent
        public static void onHighlightBlock(RenderHighlightEvent.Block event) {
            Minecraft mc = Minecraft.getInstance();
            Player player = mc.player;
            Level level = mc.level;
            if (player == null || level == null) return;

            BlockPos pos = event.getTarget().getBlockPos();
            if (!(level.getBlockEntity(pos) instanceof MaquettePlinthBlockEntity be) || be.hasCloche()) {
                return;
            }

            ItemStack main = player.getMainHandItem();
            ItemStack off = player.getOffhandItem();
            boolean holdingMaquetteTool = main.is(AMItems.MODELER_TWEEZERS.get()) || off.is(AMItems.MODELER_TWEEZERS.get())
                    || main.is(AMItems.MODELER_SPATULA.get()) || main.is(AMItems.FIGURINE.get())
                    || ((main.getItem() instanceof BlockItem || off.getItem() instanceof BlockItem)
                    && (main.is(AMItems.MODELER_LOUPE.get()) || off.is(AMItems.MODELER_LOUPE.get())));

            if (!holdingMaquetteTool) return;

            MaquetteRaycaster.SubVoxelHit sub = MaquetteRaycaster.raycast(player, pos, be::isFilled);
            if (sub == null) return;

            boolean removing = player.isShiftKeyDown() && sub.hitExistingVoxel();
            int gx = removing ? sub.hitX() : sub.placeX();
            int gy = removing ? sub.hitY() : sub.placeY();
            int gz = removing ? sub.hitZ() : sub.placeZ();
            if (gy < 0 || gy >= 16) return;

            Vec3 cam = event.getCamera().getPosition();
            double minX = pos.getX() + gx / 16.0D - cam.x;
            double minY = pos.getY() + MaquetteRaycaster.BASE_Y + gy / 16.0D - cam.y;
            double minZ = pos.getZ() + gz / 16.0D - cam.z;

            VertexConsumer lineVc = event.getMultiBufferSource().getBuffer(RenderType.lines());
            float r = 1.0F;
            float g = removing ? 0.35F : 0.84F;
            float b = removing ? 0.30F : 0.28F;
            LevelRenderer.renderLineBox(event.getPoseStack(), lineVc,
                    minX, minY, minZ,
                    minX + 1.0D / 16.0D, minY + 1.0D / 16.0D, minZ + 1.0D / 16.0D,
                    r, g, b, 0.95F);
        }
    }

    private AMClientRenderers() {
    }
}
