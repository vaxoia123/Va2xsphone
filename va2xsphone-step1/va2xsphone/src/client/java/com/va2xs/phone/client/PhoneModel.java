package com.va2xs.phone.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

/** The 3D phone drawn in your first-person hand. Plain coloured boxes, no texture file needed. */
public final class PhoneModel {
    private static final Identifier WHITE = Identifier.fromNamespaceAndPath("minecraft", "textures/block/white_concrete.png");
    private static final float HX = 0.085f, HY = 0.165f, HZ = 0.012f;

    private PhoneModel() {}

    public static void draw(PoseStack ps, SubmitNodeCollector queue, int light, boolean rightArm) {
        float f = rightArm ? 1f : -1f;
        ps.pushPose();
        ps.translate(f * 0.28f, -0.30f, -0.55f);
        ps.rotateDegrees(Axis.XP, -22f);
        ps.rotateDegrees(Axis.YP, -f * 14f);
        RenderType type = RenderTypes.breezeWind(WHITE, 0f, 0f);
        queue.submitCustomGeometry(ps, type, (pose, vc) -> {
            // body faces (outside-facing corners, listed top-right, top-left, bottom-left, bottom-right)
            face(vc, pose, light, 38, 40, 50, 0, 0, 1,
                    HX, HY, HZ, -HX, HY, HZ, -HX, -HY, HZ, HX, -HY, HZ);            // front
            face(vc, pose, light, 24, 25, 32, 0, 0, -1,
                    -HX, HY, -HZ, HX, HY, -HZ, HX, -HY, -HZ, -HX, -HY, -HZ);        // back
            face(vc, pose, light, 60, 62, 74, 1, 0, 0,
                    HX, HY, -HZ, HX, HY, HZ, HX, -HY, HZ, HX, -HY, -HZ);            // right
            face(vc, pose, light, 60, 62, 74, -1, 0, 0,
                    -HX, HY, HZ, -HX, HY, -HZ, -HX, -HY, -HZ, -HX, -HY, HZ);        // left
            face(vc, pose, light, 70, 72, 84, 0, 1, 0,
                    HX, HY, -HZ, -HX, HY, -HZ, -HX, HY, HZ, HX, HY, HZ);            // top
            face(vc, pose, light, 50, 52, 62, 0, -1, 0,
                    HX, -HY, HZ, -HX, -HY, HZ, -HX, -HY, -HZ, HX, -HY, -HZ);        // bottom

            // screen, slightly in front of the front face
            float z = HZ + 0.0008f;
            float sx = HX * 0.86f, sy = HY * 0.92f;
            face(vc, pose, 15728880, 30, 48, 80, 0, 0, 1,
                    sx, sy, z, -sx, sy, z, -sx, -sy, z, sx, -sy, z);
            // app icons: 2 columns x 4 rows
            int[][] colors = {{80, 140, 230}, {90, 200, 120}, {235, 170, 60}, {200, 90, 90},
                    {150, 110, 220}, {70, 190, 200}, {230, 120, 160}, {160, 160, 170}};
            float iw = sx * 0.38f, ih = sy * 0.16f;
            for (int row = 0; row < 4; row++) {
                for (int col = 0; col < 2; col++) {
                    int[] c = colors[row * 2 + col];
                    float cx = (col == 0 ? -1 : 1) * sx * 0.48f;
                    float cy = sy * 0.62f - row * sy * 0.38f;
                    float zz = z + 0.0008f;
                    face(vc, pose, 15728880, c[0], c[1], c[2], 0, 0, 1,
                            cx + iw, cy + ih, zz, cx - iw, cy + ih, zz, cx - iw, cy - ih, zz, cx + iw, cy - ih, zz);
                }
            }
        });
        ps.popPose();
    }

    /** Draws a quad twice (both windings) so it shows whichever way face culling goes. */
    private static void face(VertexConsumer vc, PoseStack.Pose pose, int light, int r, int g, int b,
                             float nx, float ny, float nz,
                             float x1, float y1, float z1, float x2, float y2, float z2,
                             float x3, float y3, float z3, float x4, float y4, float z4) {
        vert(vc, pose, light, r, g, b, nx, ny, nz, x1, y1, z1, 1f, 0f);
        vert(vc, pose, light, r, g, b, nx, ny, nz, x2, y2, z2, 0f, 0f);
        vert(vc, pose, light, r, g, b, nx, ny, nz, x3, y3, z3, 0f, 1f);
        vert(vc, pose, light, r, g, b, nx, ny, nz, x4, y4, z4, 1f, 1f);
        vert(vc, pose, light, r, g, b, -nx, -ny, -nz, x4, y4, z4, 1f, 1f);
        vert(vc, pose, light, r, g, b, -nx, -ny, -nz, x3, y3, z3, 0f, 1f);
        vert(vc, pose, light, r, g, b, -nx, -ny, -nz, x2, y2, z2, 0f, 0f);
        vert(vc, pose, light, r, g, b, -nx, -ny, -nz, x1, y1, z1, 1f, 0f);
    }

    private static void vert(VertexConsumer vc, PoseStack.Pose pose, int light, int r, int g, int b,
                             float nx, float ny, float nz, float x, float y, float z, float u, float v) {
        vc.addVertex(pose, x, y, z)
                .setColor(r, g, b, 255)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(nx, ny, nz);
    }
}
