package com.nursultan;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

import java.util.Locale;

public class HudOverlay {
    static final int[] graph = new int[60];
    static int graphIndex = -1;
    static int tickCounter = 0;
    static int cpsL = 0, cpsR = 0;
    static int clicksL = 0, clicksR = 0;
    static boolean prevAtk = false, prevUse = false;
    static final String[] ROMAN = {"I", "II", "III", "IV", "V"};

    public static void tick(MinecraftClient mc) {
        if (mc.currentScreen == null) {
            boolean atk = mc.options.attackKey.isPressed();
            boolean use = mc.options.useKey.isPressed();
            if (atk && !prevAtk) clicksL++;
            if (use && !prevUse) clicksR++;
            prevAtk = atk;
            prevUse = use;
        }
        if (++tickCounter >= 20) {
            tickCounter = 0;
            cpsL = clicksL;
            cpsR = clicksR;
            clicksL = 0;
            clicksR = 0;
            graphIndex = (graphIndex + 1) % graph.length;
            graph[graphIndex] = mc.getCurrentFps();
        }
    }

    public static void render(DrawContext g) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;
        if (mc.options.hudHidden) return;
        TextRenderer tr = mc.textRenderer;
        int sw = mc.getWindow().getScaledWidth();
        int sh = mc.getWindow().getScaledHeight();

        if (Config.watermark) {
            int ping = 0;
            try {
                if (mc.getNetworkHandler() != null) {
                    PlayerListEntry pe = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
                    if (pe != null) ping = pe.getLatency();
                }
            } catch (Exception ignored) {
            }
            String s = "Nursultan v1.0 | FPS: " + mc.getCurrentFps() + " | Ping: " + ping;
            g.fill(4, 4, 8 + tr.getWidth(s), 15, 0xA00D0D14);
            g.drawText(tr, Text.literal(s), 7, 7, 0xFF55AAFF, false);
        }

        int top = 18;
        if (Config.direction) {
            String dir = mc.player.getHorizontalFacing().getName();
            if (dir.length() > 0) {
                dir = Character.toUpperCase(dir.charAt(0)) + dir.substring(1);
            }
            int yaw = Math.round(Math.abs(mc.player.getYaw()) % 360.0f);
            String s = "Facing: " + dir + " (" + yaw + ")";
            g.drawText(tr, Text.literal(s), 6, top, 0xFFE0E0FF, false);
            top += 10;
        }
        if (Config.biome) {
            String b = "unknown";
            try {
                var key = mc.world.getBiome(mc.player.getBlockPos()).getKey();
                if (key.isPresent()) b = key.get().getValue().getPath().replace('_', ' ');
                if (b.length() > 0) b = Character.toUpperCase(b.charAt(0)) + b.substring(1);
            } catch (Exception ignored) {
            }
            g.drawText(tr, Text.literal("Biome: " + b), 6, top, 0xFFE0E0FF, false);
        }

        if (Config.fpsGraph) {
            int gx0 = sw - 124;
            g.fill(gx0, 4, sw - 4, 36, 0x900D0D14);
            for (int i = 0; i < graph.length; i++) {
                int hgt = Math.min(30, graph[i] / 10);
                if (hgt > 0) {
                    int x = gx0 + 2 + i * 2;
                    g.fill(x, 34 - hgt, x + 1, 34, 0xFF55AAFF);
                }
            }
        }

        if (Config.potions) {
            int py = 40;
            try {
                for (StatusEffectInstance se : mc.player.getStatusEffects()) {
                    String name = Text.translatable(se.getEffectType().value().getTranslationKey()).getString();
                    int amp = Math.min(ROMAN.length, Math.max(1, se.getAmplifier() + 1));
                    String line = name + " " + ROMAN[amp - 1] + " " + (se.getDuration() / 20) + "s";
                    g.drawText(tr, Text.literal(line), sw - 6 - tr.getWidth(line), py, 0xFFE0E0FF, false);
                    py += 10;
                }
            } catch (Exception ignored) {
            }
        }

        if (Config.coords) {
            String s = String.format(Locale.ROOT, "XYZ: %.1f / %.1f / %.1f",
                    mc.player.getX(), mc.player.getY(), mc.player.getZ());
            g.drawText(tr, Text.literal(s), 6, sh - 40, 0xFFE0E0FF, false);
            String dim = mc.world.getRegistryKey().getValue().getPath();
            if (dim.length() > 0) dim = Character.toUpperCase(dim.charAt(0)) + dim.substring(1);
            g.drawText(tr, Text.literal(dim), 6, sh - 30, 0xFF9090A8, false);
        }

        if (Config.sprintHud) {
            String s = mc.player.isSprinting() ? "Sprinting" : "Walking";
            g.drawText(tr, Text.literal(s), 6, sh - 52, mc.player.isSprinting() ? 0xFF55FF55 : 0xFF9090A8, false);
        }

        if (Config.cps) {
            String s = "CPS: L " + cpsL + " | R " + cpsR;
            g.drawText(tr, Text.literal(s), 6, sh - 64, 0xFFE0E0FF, false);
        }

        if (Config.keystrokes) {
            boolean f = mc.options.forwardKey.isPressed();
            boolean bk = mc.options.backKey.isPressed();
            boolean l = mc.options.leftKey.isPressed();
            boolean r2 = mc.options.rightKey.isPressed();
            int bx = sw - 64;
            key(g, "W", bx, sh - 60, f);
            key(g, "A", bx - 18, sh - 42, l);
            key(g, "S", bx, sh - 42, bk);
            key(g, "D", bx + 18, sh - 42, r2);
        }

        if (Config.armorStatus) {
            int ax = sw / 2 - 40;
            int[] order = {3, 2, 1, 0};
            for (int idx = 0; idx < 4; idx++) {
                ItemStack st = mc.player.getInventory().armor.get(order[idx]);
                int ix = ax + idx * 20;
                if (!st.isEmpty()) {
                    g.drawItem(st, ix, sh - 44);
                    if (st.getMaxDamage() > 0) {
                        float frac = 1.0f - (float) st.getDamage() / (float) st.getMaxDamage();
                        int w = (int) (16.0f * frac);
                        int col = frac > 0.5f ? 0xFF55FF55 : (frac > 0.25f ? 0xFFFFFF55 : 0xFFFF5555);
                        if (w > 0) g.fill(ix, sh - 27, ix + w, sh - 25, col);
                    }
                }
            }
        }

        if (Config.crosshairRing) {
            int cx = sw / 2, cy = sh / 2;
            int[] rgb = WorldRenderers.COLORS[Math.max(0, Math.min(7, Config.crosshairColor))];
            int col = 0xFF000000 | (rgb[0] << 16) | (rgb[1] << 8) | rgb[2];
            int r = 4 + (int) Config.crosshairSize;
            for (int a2 = 0; a2 < 360; a2 += 15) {
                int x = cx + (int) Math.round(Math.cos(Math.toRadians(a2)) * r);
                int y = cy + (int) Math.round(Math.sin(Math.toRadians(a2)) * r);
                g.fill(x, y, x + 1, y + 1, col);
            }
        }
    }

    static void key(DrawContext g, String s, int x, int y, boolean on) {
        MinecraftClient mc = MinecraftClient.getInstance();
        g.fill(x, y, x + 16, y + 16, on ? 0x902D6BFF : 0x90101018);
        g.drawCenteredTextWithShadow(mc.textRenderer, Text.literal(s), x + 8, y + 4, 0xFFFFFFFF);
    }
}
