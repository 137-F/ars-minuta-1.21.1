package com.vidatranquila.arsminuta.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.vidatranquila.arsminuta.content.FigurineFinish;
import com.vidatranquila.arsminuta.content.FigurineType;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;

/**
 * Procedural 3D multi-part miniature renderer for all 36 FigurineTypes x 4 FigurineFinishes
 * and miniature Ships-in-Bottles using solid untextured/white-sprite shaded cuboids.
 */
public final class MiniatureGeometryHelper {

    public static final ResourceLocation WHITE_TEX =
            ResourceLocation.fromNamespaceAndPath("arsminuta", "textures/misc/white.png");

    public static void renderFigurine(PoseStack poseStack, MultiBufferSource buffers,
                                      FigurineType type, FigurineFinish finish, int packedLight) {
        VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(WHITE_TEX));

        int headCol = resolveColor(type.headColor(), finish, 1.05F);
        int bodyCol = resolveColor(type.bodyColor(), finish, 0.95F);
        int accentCol = resolveColor(type.accentColor(), finish, 1.12F);
        int socleWood = finish == FigurineFinish.IMPERIAL_GOLD ? 0xFF5C3420
                : (finish == FigurineFinish.PATINATED_BRONZE ? 0xFF3E3229 : 0xFF4A2A1D);
        int socleRing = finish == FigurineFinish.IMPERIAL_GOLD ? 0xFFE8B948
                : (finish == FigurineFinish.PATINATED_BRONZE ? 0xFF8C7252 : 0xFFC49642);

        // Two-tier classical museum socle (dark mahogany base + bevelled brass/gold upper ring)
        drawBox(poseStack, vc, -0.27F, 0.0F, -0.27F, 0.27F, 0.055F, 0.27F, socleWood, packedLight);
        drawBox(poseStack, vc, -0.22F, 0.055F, -0.22F, 0.22F, 0.085F, 0.22F, socleRing, packedLight);

        switch (type.pose()) {
            case FLOATING -> {
                // Brass exhibition rod + hovering entity & articulated tendrils (Ghast / Blaze / Kraken)
                drawBox(poseStack, vc, -0.025F, 0.085F, -0.025F, 0.025F, 0.36F, 0.025F, 0xFFB5924C, packedLight);
                drawBox(poseStack, vc, -0.22F, 0.38F, -0.22F, 0.22F, 0.78F, 0.22F, headCol, packedLight);
                int glowLight = (type == FigurineType.INFERNAL_BLAZE || type == FigurineType.ABYSSAL_KRAKEN)
                        ? LightTexture.FULL_BRIGHT : packedLight;
                drawBox(poseStack, vc, -0.16F, 0.52F, -0.24F, -0.05F, 0.62F, -0.21F, accentCol, glowLight);
                drawBox(poseStack, vc, 0.05F, 0.52F, -0.24F, 0.16F, 0.62F, -0.21F, accentCol, glowLight);
                for (int t = -1; t <= 1; t++) {
                    drawBox(poseStack, vc, t * 0.13F - 0.03F, 0.16F, -0.12F, t * 0.13F + 0.03F, 0.38F, -0.05F, bodyCol, packedLight);
                    drawBox(poseStack, vc, t * 0.13F - 0.03F, 0.16F, 0.06F, t * 0.13F + 0.03F, 0.38F, 0.13F, bodyCol, packedLight);
                }
            }
            case BEAST_QUAD -> {
                // Abyssal Guardian / sea beast body + dorsal spines + tail + central glowing eye
                drawBox(poseStack, vc, -0.025F, 0.085F, -0.025F, 0.025F, 0.19F, 0.025F, 0xFFB5924C, packedLight);
                drawBox(poseStack, vc, -0.22F, 0.19F, -0.24F, 0.22F, 0.58F, 0.20F, headCol, packedLight);
                drawBox(poseStack, vc, -0.04F, 0.58F, -0.14F, 0.04F, 0.66F, 0.10F, accentCol, packedLight);
                drawBox(poseStack, vc, -0.10F, 0.28F, 0.20F, 0.10F, 0.48F, 0.43F, bodyCol, packedLight);
                drawBox(poseStack, vc, -0.08F, 0.33F, -0.26F, 0.08F, 0.45F, -0.23F, accentCol, LightTexture.FULL_BRIGHT);
            }
            case COLOSSUS -> {
                // Broad-shouldered Iron Sentinel Golem with vine accent
                drawBox(poseStack, vc, -0.16F, 0.085F, -0.09F, -0.03F, 0.39F, 0.09F, bodyCol, packedLight);
                drawBox(poseStack, vc, 0.03F, 0.085F, -0.09F, 0.16F, 0.39F, 0.09F, bodyCol, packedLight);
                drawBox(poseStack, vc, -0.26F, 0.39F, -0.14F, 0.26F, 0.79F, 0.14F, headCol, packedLight);
                drawBox(poseStack, vc, -0.14F, 0.79F, -0.14F, 0.14F, 1.03F, 0.12F, headCol, packedLight);
                drawBox(poseStack, vc, -0.04F, 0.82F, -0.18F, 0.04F, 0.92F, -0.14F, bodyCol, packedLight);
                drawBox(poseStack, vc, -0.36F, 0.24F, -0.10F, -0.26F, 0.76F, 0.10F, accentCol, packedLight);
                drawBox(poseStack, vc, 0.26F, 0.24F, -0.10F, 0.36F, 0.76F, 0.10F, bodyCol, packedLight);
            }
            default -> {
                // Humanoid / Winged / Diving / Royal poses
                // Legs
                drawBox(poseStack, vc, -0.13F, 0.085F, -0.07F, -0.01F, 0.39F, 0.07F, bodyCol, packedLight);
                drawBox(poseStack, vc, 0.01F, 0.085F, -0.07F, 0.13F, 0.39F, 0.07F, bodyCol, packedLight);
                // Torso
                drawBox(poseStack, vc, -0.15F, 0.39F, -0.09F, 0.15F, 0.73F, 0.09F, bodyCol, packedLight);
                // Head
                drawBox(poseStack, vc, -0.14F, 0.73F, -0.14F, 0.14F, 0.99F, 0.14F, headCol, packedLight);

                if (type.pose() == FigurineType.Pose.DIVING_HELM) {
                    // Copper diving viewport glowing cyan + top valve
                    drawBox(poseStack, vc, -0.09F, 0.79F, -0.16F, 0.09F, 0.93F, -0.13F, accentCol, LightTexture.FULL_BRIGHT);
                    drawBox(poseStack, vc, -0.05F, 0.99F, -0.05F, 0.05F, 1.05F, 0.05F, headCol, packedLight);
                } else if (type == FigurineType.CROWNED_KING || type == FigurineType.IMPERIAL_QUEEN) {
                    // Imperial Crown with jewel crest
                    drawBox(poseStack, vc, -0.15F, 0.99F, -0.15F, 0.15F, 1.07F, 0.15F, accentCol, packedLight);
                    drawBox(poseStack, vc, -0.05F, 1.07F, -0.15F, 0.05F, 1.12F, -0.08F, accentCol, packedLight);
                } else if (type == FigurineType.NAVAL_CAPTAIN || type == FigurineType.CORSAIR) {
                    // Naval Tricorne Hat
                    drawBox(poseStack, vc, -0.21F, 0.97F, -0.19F, 0.21F, 1.05F, 0.19F, bodyCol, packedLight);
                } else if (type == FigurineType.ARCHMAGE) {
                    // Pointed Astral Hat brim + spire
                    drawBox(poseStack, vc, -0.22F, 0.98F, -0.22F, 0.22F, 1.03F, 0.22F, bodyCol, packedLight);
                    drawBox(poseStack, vc, -0.11F, 1.03F, -0.11F, 0.11F, 1.16F, 0.11F, bodyCol, packedLight);
                } else if (type == FigurineType.JOUSTING_KNIGHT) {
                    // Heraldic Helmet Plume + Heater Shield
                    drawBox(poseStack, vc, -0.04F, 0.99F, -0.12F, 0.04F, 1.11F, 0.16F, accentCol, packedLight);
                    drawBox(poseStack, vc, -0.29F, 0.36F, -0.15F, -0.23F, 0.68F, 0.09F, accentCol, packedLight);
                } else if (type == FigurineType.CLOCKWORK_AUTOMATON) {
                    // Brass dorsal wind-up key + glowing chest core
                    drawBox(poseStack, vc, -0.02F, 0.50F, 0.09F, 0.02F, 0.66F, 0.22F, socleRing, packedLight);
                    drawBox(poseStack, vc, -0.09F, 0.56F, 0.19F, 0.09F, 0.62F, 0.23F, socleRing, packedLight);
                    drawBox(poseStack, vc, -0.06F, 0.52F, -0.11F, 0.06F, 0.62F, -0.08F, accentCol, LightTexture.FULL_BRIGHT);
                } else if (type == FigurineType.SOARING_DRAGON) {
                    // Draconic snout, twin horns & tail
                    drawBox(poseStack, vc, -0.09F, 0.76F, -0.26F, 0.09F, 0.88F, -0.14F, headCol, packedLight);
                    drawBox(poseStack, vc, -0.11F, 0.99F, 0.02F, -0.05F, 1.10F, 0.14F, accentCol, packedLight);
                    drawBox(poseStack, vc, 0.05F, 0.99F, 0.02F, 0.11F, 1.10F, 0.14F, accentCol, packedLight);
                    drawBox(poseStack, vc, -0.05F, 0.24F, 0.09F, 0.05F, 0.36F, 0.34F, bodyCol, packedLight);
                }

                // Pose-specific arms & props
                switch (type.pose()) {
                    case TOOL_RAISED -> {
                        drawBox(poseStack, vc, -0.24F, 0.41F, -0.07F, -0.15F, 0.71F, 0.07F, bodyCol, packedLight);
                        drawBox(poseStack, vc, 0.15F, 0.63F, -0.14F, 0.24F, 0.97F, 0.04F, bodyCol, packedLight);
                        drawBox(poseStack, vc, 0.17F, 0.95F, -0.24F, 0.23F, 1.13F, -0.04F, accentCol, packedLight);
                    }
                    case SPYGLASS -> {
                        drawBox(poseStack, vc, -0.24F, 0.41F, -0.07F, -0.15F, 0.71F, 0.07F, bodyCol, packedLight);
                        drawBox(poseStack, vc, 0.12F, 0.65F, -0.24F, 0.22F, 0.81F, 0.02F, bodyCol, packedLight);
                        drawBox(poseStack, vc, 0.04F, 0.81F, -0.38F, 0.11F, 0.88F, -0.14F, accentCol, packedLight);
                    }
                    case SPEAR_GUARD -> {
                        drawBox(poseStack, vc, -0.24F, 0.41F, -0.07F, -0.15F, 0.71F, 0.07F, bodyCol, packedLight);
                        drawBox(poseStack, vc, 0.15F, 0.45F, -0.12F, 0.24F, 0.73F, 0.06F, bodyCol, packedLight);
                        drawBox(poseStack, vc, 0.21F, 0.085F, -0.14F, 0.26F, 1.17F, -0.09F, accentCol, packedLight);
                    }
                    case LANTERN_BEARER -> {
                        drawBox(poseStack, vc, -0.24F, 0.41F, -0.07F, -0.15F, 0.71F, 0.07F, bodyCol, packedLight);
                        drawBox(poseStack, vc, 0.15F, 0.57F, -0.22F, 0.24F, 0.71F, 0.04F, bodyCol, packedLight);
                        drawBox(poseStack, vc, 0.15F, 0.43F, -0.26F, 0.25F, 0.57F, -0.16F, accentCol, LightTexture.FULL_BRIGHT);
                    }
                    case BOOK_HOLDING -> {
                        drawBox(poseStack, vc, -0.23F, 0.47F, -0.16F, -0.14F, 0.71F, 0.05F, bodyCol, packedLight);
                        drawBox(poseStack, vc, 0.14F, 0.47F, -0.16F, 0.23F, 0.71F, 0.05F, bodyCol, packedLight);
                        drawBox(poseStack, vc, -0.13F, 0.51F, -0.22F, 0.13F, 0.63F, -0.10F, accentCol, packedLight);
                    }
                    case WINGED -> {
                        drawBox(poseStack, vc, -0.24F, 0.41F, -0.07F, -0.15F, 0.71F, 0.07F, bodyCol, packedLight);
                        drawBox(poseStack, vc, 0.15F, 0.41F, -0.07F, 0.24F, 0.71F, 0.07F, bodyCol, packedLight);
                        poseStack.pushPose();
                        poseStack.translate(-0.12F, 0.63F, 0.09F);
                        poseStack.mulPose(Axis.YP.rotationDegrees(-28.0F));
                        drawBox(poseStack, vc, -0.36F, -0.12F, 0.0F, 0.0F, 0.28F, 0.04F, accentCol, packedLight);
                        poseStack.popPose();
                        poseStack.pushPose();
                        poseStack.translate(0.12F, 0.63F, 0.09F);
                        poseStack.mulPose(Axis.YP.rotationDegrees(28.0F));
                        drawBox(poseStack, vc, 0.0F, -0.12F, 0.0F, 0.36F, 0.28F, 0.04F, accentCol, packedLight);
                        poseStack.popPose();
                    }
                    default -> {
                        drawBox(poseStack, vc, -0.24F, 0.41F, -0.07F, -0.15F, 0.71F, 0.07F, bodyCol, packedLight);
                        drawBox(poseStack, vc, 0.15F, 0.41F, -0.07F, 0.24F, 0.71F, 0.07F, bodyCol, packedLight);
                        drawBox(poseStack, vc, -0.16F, 0.51F, -0.10F, 0.16F, 0.58F, 0.10F, accentCol, packedLight);
                    }
                }
            }
        }
    }

    public static int resolveColor(int baseArgb, FigurineFinish finish, float brightness) {
        if (finish == FigurineFinish.RAW_PEWTER) {
            return scaleRgb(finish.metallicTint(), brightness);
        }
        if (finish.metallicOverride()) {
            // Blend 75% metallic sheen + 25% original character tint for subtle detail contrast
            int m = finish.metallicTint();
            int r = (FastColor.ARGB32.red(m) * 3 + FastColor.ARGB32.red(baseArgb)) / 4;
            int g = (FastColor.ARGB32.green(m) * 3 + FastColor.ARGB32.green(baseArgb)) / 4;
            int b = (FastColor.ARGB32.blue(m) * 3 + FastColor.ARGB32.blue(baseArgb)) / 4;
            return scaleRgb(FastColor.ARGB32.color(255, r, g, b), brightness);
        }
        return scaleRgb(baseArgb, brightness);
    }

    private static int scaleRgb(int argb, float factor) {
        int r = Math.min(255, Math.max(0, (int) (FastColor.ARGB32.red(argb) * factor)));
        int g = Math.min(255, Math.max(0, (int) (FastColor.ARGB32.green(argb) * factor)));
        int b = Math.min(255, Math.max(0, (int) (FastColor.ARGB32.blue(argb) * factor)));
        return FastColor.ARGB32.color(FastColor.ARGB32.alpha(argb), r, g, b);
    }

    public static void drawBox(PoseStack poseStack, VertexConsumer vc,
                               float x0, float y0, float z0, float x1, float y1, float z1,
                               int argb, int light) {
        PoseStack.Pose pose = poseStack.last();
        int a = FastColor.ARGB32.alpha(argb);
        int r = FastColor.ARGB32.red(argb);
        int g = FastColor.ARGB32.green(argb);
        int b = FastColor.ARGB32.blue(argb);

        // UP
        quad(pose, vc, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0, r, g, b, a, light, 0, 1, 0);
        // DOWN
        int rd = (int) (r * 0.6F), gd = (int) (g * 0.6F), bd = (int) (b * 0.6F);
        quad(pose, vc, x0, y0, z1, x0, y0, z0, x1, y0, z0, x1, y0, z1, rd, gd, bd, a, light, 0, -1, 0);
        // NORTH (-Z)
        int rn = (int) (r * 0.86F), gn = (int) (g * 0.86F), bn = (int) (b * 0.86F);
        quad(pose, vc, x1, y1, z0, x1, y0, z0, x0, y0, z0, x0, y1, z0, rn, gn, bn, a, light, 0, 0, -1);
        // SOUTH (+Z)
        quad(pose, vc, x0, y1, z1, x0, y0, z1, x1, y0, z1, x1, y1, z1, rn, gn, bn, a, light, 0, 0, 1);
        // WEST (-X)
        int rw = (int) (r * 0.74F), gw = (int) (g * 0.74F), bw = (int) (b * 0.74F);
        quad(pose, vc, x0, y1, z0, x0, y0, z0, x0, y0, z1, x0, y1, z1, rw, gw, bw, a, light, -1, 0, 0);
        // EAST (+X)
        quad(pose, vc, x1, y1, z1, x1, y0, z1, x1, y0, z0, x1, y1, z0, rw, gw, bw, a, light, 1, 0, 0);
    }

    private static void quad(PoseStack.Pose pose, VertexConsumer vc,
                             float x0, float y0, float z0,
                             float x1, float y1, float z1,
                             float x2, float y2, float z2,
                             float x3, float y3, float z3,
                             int r, int g, int b, int a, int light,
                             float nx, float ny, float nz) {
        vc.addVertex(pose, x0, y0, z0).setColor(r, g, b, a).setUv(0.0F, 0.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
        vc.addVertex(pose, x1, y1, z1).setColor(r, g, b, a).setUv(0.0F, 1.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
        vc.addVertex(pose, x2, y2, z2).setColor(r, g, b, a).setUv(1.0F, 1.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
        vc.addVertex(pose, x3, y3, z3).setColor(r, g, b, a).setUv(1.0F, 0.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
    }

    private MiniatureGeometryHelper() {
    }
}
