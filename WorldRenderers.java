package com.nursultan;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

public class WorldRenderers {
    static final int[][] COLORS = {
            {255, 85, 85}, {85, 255, 85}, {85, 170, 255}, {255, 255, 85},
            {255, 85, 255}, {85, 255, 255}, {255, 255, 255}, {255, 136, 0}
    };

    public static void render(WorldRenderContext context) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!Config.hitboxes) return;
        if (mc.player == null || mc.world == null) return;
        MatrixStack matrices = context.matrixStack();
        if (matrices == null) return;
        if (context.consumers() == null) return;
        Vec3d cam = context.camera().getPos();
        matrices.push();
        try {
            matrices.translate(-cam.x, -cam.y, -cam.z);
            VertexConsumer vc = context.consumers().getBuffer(RenderLayer.getLines());
            int[] rgb = COLORS[Math.max(0, Math.min(7, Config.hitboxColor))];
            int alpha = (int) (Math.max(0.2f, Math.min(1.0f, Config.hitboxOpacity)) * 255.0f);
            float range = Math.max(8f, Config.hitboxRange);
            for (Entity e : mc.world.getEntities()) {
                if (!(e instanceof LivingEntity) || e == mc.player) continue;
                if (!e.isAlive() || e.isSpectator()) continue;
                if (e.squaredDistanceTo(mc.player) > range * range) continue;
                if (!Particles.canSee(mc, e)) continue;
                drawEdges(matrices, vc, e.getBoundingBox(), rgb[0], rgb[1], rgb[2], alpha);
            }
        } finally {
            matrices.pop();
        }
    }

    static void drawEdges(MatrixStack m, VertexConsumer vc, Box b, int r, int g, int bl, int a) {
        double x1 = b.minX, y1 = b.minY, z1 = b.minZ;
        double x2 = b.maxX, y2 = b.maxY, z2 = b.maxZ;
        line(m, vc, x1, y1, z1, x2, y1, z1, r, g, bl, a);
        line(m, vc, x1, y2, z1, x2, y2, z1, r, g, bl, a);
        line(m, vc, x1, y1, z2, x2, y1, z2, r, g, bl, a);
        line(m, vc, x1, y2, z2, x2, y2, z2, r, g, bl, a);
        line(m, vc, x1, y1, z1, x1, y2, z1, r, g, bl, a);
        line(m, vc, x2, y1, z1, x2, y2, z1, r, g, bl, a);
        line(m, vc, x1, y1, z2, x1, y2, z2, r, g, bl, a);
        line(m, vc, x2, y1, z2, x2, y2, z2, r, g, bl, a);
        line(m, vc, x1, y1, z1, x1, y1, z2, r, g, bl, a);
        line(m, vc, x2, y1, z1, x2, y1, z2, r, g, bl, a);
        line(m, vc, x1, y2, z1, x1, y2, z2, r, g, bl, a);
        line(m, vc, x2, y2, z1, x2, y2, z2, r, g, bl, a);
    }

    static void line(MatrixStack m, VertexConsumer vc, double ax, double ay, double az,
                     double bx, double by, double bz, int r, int g, int bl, int a) {
        MatrixStack.Entry e = m.peek();
        vc.vertex(e.getPositionMatrix(), (float) ax, (float) ay, (float) az).color(r, g, bl, a).normal(e, 0.0f, 1.0f, 0.0f);
        vc.vertex(e.getPositionMatrix(), (float) bx, (float) by, (float) bz).color(r, g, bl, a).normal(e, 0.0f, 1.0f, 0.0f);
    }
}
