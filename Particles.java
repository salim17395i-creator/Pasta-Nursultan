package com.nursultan;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class Particles {
    static float angle = 0f;
    static final Set<UUID> killDone = new LinkedHashSet<>();
    static final Map<UUID, double[]> seen = new HashMap<>();

    public static void tick(MinecraftClient mc) {
        if (mc.player == null || mc.world == null) return;
        angle += 0.18f;
        if (Config.targetEsp) targetTick(mc);
        if (Config.killEffect) killTick(mc);
    }

    public static boolean canSee(MinecraftClient mc, Entity e) {
        try {
            Vec3d from = mc.player.getEyePos();
            Vec3d to = e.getBoundingBox().getCenter();
            BlockHitResult hit = mc.world.raycast(new RaycastContext(from, to,
                    RaycastContext.ShapeType.VISUAL, RaycastContext.FluidHandling.NONE, mc.player));
            return hit.getType() == HitResult.Type.MISS;
        } catch (Exception ex) {
            return false;
        }
    }

    static void targetTick(MinecraftClient mc) {
        float range = Math.max(8f, Config.particleRange);
        List<Entity> list = new ArrayList<>();
        for (Entity e : mc.world.getEntities()) {
            if (e instanceof PlayerEntity && e != mc.player && e.isAlive()
                    && !e.isSpectator() && e.squaredDistanceTo(mc.player) <= range * range) {
                if (canSee(mc, e)) list.add(e);
            }
        }
        for (Entity e : list) {
            Box b = e.getBoundingBox();
            double cx = b.getCenter().x;
            double cz = b.getCenter().z;
            double cy = b.minY + (b.maxY - b.minY) * 0.5;
            double h = (b.maxY - b.minY) * 0.5;
            double r = Math.max(0.55, Math.max(b.maxX - b.minX, b.maxZ - b.minZ) * 0.5 + 0.25);
            for (int k = 0; k < 4; k++) {
                double a = angle + k * Math.PI / 2;
                double x = cx + Math.cos(a) * r;
                double z = cz + Math.sin(a) * r;
                double y = cy + Math.sin(angle * 0.7f + k * Math.PI / 2) * h * 0.8;
                mc.world.addParticle(ParticleTypes.END_ROD, x, y, z, 0.0, 0.0, 0.0);
            }
            mc.world.addParticle(ParticleTypes.END_ROD, cx, b.maxY + 0.15, cz, 0.0, 0.0, 0.0);
            mc.world.addParticle(ParticleTypes.END_ROD, cx, b.minY - 0.1, cz, 0.0, 0.0, 0.0);
        }
    }

    static void killTick(MinecraftClient mc) {
        Set<UUID> present = new HashSet<>();
        List<double[]> toSpawn = new ArrayList<>();
        for (Entity e : mc.world.getEntities()) {
            if (e == mc.player || !(e instanceof LivingEntity)) continue;
            LivingEntity le = (LivingEntity) e;
            if (le.isDead() && !killDone.contains(e.getUuid())) {
                toSpawn.add(new double[]{e.getX(), e.getY(), e.getZ()});
                killDone.add(e.getUuid());
            } else if (!le.isDead()) {
                present.add(e.getUuid());
            }
        }
        Iterator<Map.Entry<UUID, double[]>> it = seen.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, double[]> en = it.next();
            if (!present.contains(en.getKey()) && !killDone.contains(en.getKey())) {
                double[] d = en.getValue();
                double dx = d[0] - mc.player.getX();
                double dy = d[1] - mc.player.getY();
                double dz = d[2] - mc.player.getZ();
                if (dx * dx + dy * dy + dz * dz < 1600.0) {
                    toSpawn.add(d);
                    killDone.add(en.getKey());
                }
                it.remove();
            }
        }
        for (Entity e : mc.world.getEntities()) {
            if (e == mc.player || !(e instanceof LivingEntity)) continue;
            LivingEntity le = (LivingEntity) e;
            if (le.isDead()) continue;
            seen.put(e.getUuid(), new double[]{e.getX(), e.getY(), e.getZ()});
        }
        if (killDone.size() > 500) {
            Iterator<UUID> kit = killDone.iterator();
            for (int i = 0; i < 250 && kit.hasNext(); i++) {
                kit.next();
                kit.remove();
            }
        }
        for (double[] d : toSpawn) spawn(mc, d[0], d[1], d[2]);
    }

    static void spawn(MinecraftClient mc, double x, double y, double z) {
        try {
            int style = Math.max(0, Math.min(2, Config.killEffectStyle));
            if (style == 0) {
                for (int i = 0; i < 8; i++) {
                    mc.world.addParticle(ParticleTypes.HEART, x, y + 0.9, z,
                            (mc.world.random.nextDouble() - 0.5) * 0.15, 0.08,
                            (mc.world.random.nextDouble() - 0.5) * 0.15);
                }
            } else if (style == 1) {
                for (int i = 0; i < 14; i++) {
                    mc.world.addParticle(ParticleTypes.FLAME, x, y + 0.6, z,
                            (mc.world.random.nextDouble() - 0.5) * 0.25,
                            mc.world.random.nextDouble() * 0.12,
                            (mc.world.random.nextDouble() - 0.5) * 0.25);
                }
            } else {
                mc.world.addParticle(ParticleTypes.EXPLOSION, x, y + 0.8, z, 0.0, 0.0, 0.0);
                for (int i = 0; i < 12; i++) {
                    mc.world.addParticle(ParticleTypes.POOF, x, y + 0.5, z,
                            (mc.world.random.nextDouble() - 0.5) * 0.3,
                            mc.world.random.nextDouble() * 0.15,
                            (mc.world.random.nextDouble() - 0.5) * 0.3);
                }
            }
        } catch (Exception ignored) {
        }
    }
}
