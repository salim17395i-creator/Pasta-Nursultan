package com.nursultan;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

public class ClickGuiScreen extends Screen {

    public interface FloatSupplier {
        float getAsFloat();
    }

    public interface FloatConsumer {
        void accept(float value);
    }

    static final int HEADER_H = 14, BTN_H = 12, PAD = 2, SLIDER_H = 20;
    static final int BG = 0xE60D0D14, HEADER_BG = 0xF00A0A12, BLUE = 0xFF2D7DFF, ON = 0xFF2D6BFF, OFF = 0xFF181822, HOVER = 0xFF23233A;
    static final String[] PALETTE = {"Red", "Green", "Blue", "Yellow", "Pink", "Cyan", "White", "Orange"};
    static final String[] STYLES = {"Hearts", "Flames", "Explosion"};

    static int pw = 112;

    final List<Panel> panels = new ArrayList<>();
    Panel dragPanel = null;
    int dragDX = 0, dragDY = 0;
    Slider activeSlider = null;

    public ClickGuiScreen() {
        super(Text.literal("Nursultan"));
    }

    @Override
    protected void init() {
        panels.clear();
        pw = Math.max(84, Math.min(112, (this.width - 30) / 5 - 4));
        int step = pw + 5;
        boolean oneRow = (8 + 4 * step + pw) <= this.width - 8;
        String[] titles = {"Combat", "Movement", "Visuals", "Player", "Miscellaneous"};
        for (int i = 0; i < 5; i++) {
            int px, py;
            if (oneRow) {
                px = 8 + i * step;
                py = 36;
            } else {
                px = 8 + (i % 3) * step;
                py = 36 + (i / 3) * 195;
            }
            if (i < 5 && Config.panelX[i] >= 0 && Config.panelY[i] >= 0 && Config.panelX[i] + pw <= this.width) {
                px = Config.panelX[i];
                py = Config.panelY[i];
            }
            Panel p = new Panel(titles[i], px, py);
            fillEntries(p, titles[i]);
            panels.add(p);
        }
        Panel cfg;
        if (Config.panelX[5] >= 0 && Config.panelY[5] >= 0 && Config.panelX[5] + pw <= this.width) {
            cfg = new Panel("Config Manager", Config.panelX[5], Config.panelY[5]);
        } else {
            cfg = new Panel("Config Manager", Math.max(4, this.width - pw - 8), Math.max(4, this.height - 58));
        }
        cfg.add(new Module("Save Config", null, () -> Config.save()));
        cfg.add(new Module("Reset All", null, () -> Config.resetAll()));
        panels.add(cfg);
    }

    static int entryH(Object e) {
        return (e instanceof Module) ? BTN_H + PAD : SLIDER_H;
    }

    void fillEntries(Panel p, String title) {
        switch (title) {
            case "Combat":
                p.add(new Module("Hitboxes", () -> Config.hitboxes, () -> Config.hitboxes = !Config.hitboxes));
                p.add(new Slider("Color", 0, 7, () -> (float) Config.hitboxColor, v -> Config.hitboxColor = Math.round(v), true));
                p.add(new Slider("Opacity", 20, 100, () -> Config.hitboxOpacity * 100.0f, v -> Config.hitboxOpacity = v / 100.0f, false));
                p.add(new Slider("Range", 8, 64, () -> Config.hitboxRange, v -> Config.hitboxRange = v, false));
                p.add(new Module("Target ESP", () -> Config.targetEsp, () -> Config.targetEsp = !Config.targetEsp));
                p.add(new Slider("ESP Range", 8, 64, () -> Config.particleRange, v -> Config.particleRange = v, false));
                p.add(new Module("CPS Counter", () -> Config.cps, () -> Config.cps = !Config.cps));
                break;
            case "Movement":
                p.add(new Module("Zoom (hold C)", () -> Config.zoomToggle, () -> Config.zoomToggle = !Config.zoomToggle));
                p.add(new Module("Auto Jump", () -> MinecraftClient.getInstance().options.getAutoJump().getValue(),
                        () -> {
                            var o = MinecraftClient.getInstance().options.getAutoJump();
                            o.setValue(!o.getValue());
                        }));
                p.add(new Module("Keystrokes", () -> Config.keystrokes, () -> Config.keystrokes = !Config.keystrokes));
                p.add(new Module("Sprint HUD", () -> Config.sprintHud, () -> Config.sprintHud = !Config.sprintHud));
                break;
            case "Visuals":
                p.add(new Module("Fullbright", () -> Config.fullbright, () -> {
                    Config.fullbright = !Config.fullbright;
                    Fullbright.set(Config.fullbright);
                }));
                p.add(new Module("Crosshair Ring", () -> Config.crosshairRing, () -> Config.crosshairRing = !Config.crosshairRing));
                p.add(new Slider("Ring Color", 0, 7, () -> (float) Config.crosshairColor, v -> Config.crosshairColor = Math.round(v), true));
                p.add(new Slider("Ring Size", 2, 12, () -> Config.crosshairSize, v -> Config.crosshairSize = v, false));
                p.add(new Module("FPS Graph", () -> Config.fpsGraph, () -> Config.fpsGraph = !Config.fpsGraph));
                break;
            case "Player":
                p.add(new Module("Coordinates", () -> Config.coords, () -> Config.coords = !Config.coords));
                p.add(new Module("Armor Status", () -> Config.armorStatus, () -> Config.armorStatus = !Config.armorStatus));
                p.add(new Module("Potion Effects", () -> Config.potions, () -> Config.potions = !Config.potions));
                p.add(new Module("Biome", () -> Config.biome, () -> Config.biome = !Config.biome));
                p.add(new Module("Direction", () -> Config.direction, () -> Config.direction = !Config.direction));
                break;
            case "Miscellaneous":
                p.add(new Module("Watermark", () -> Config.watermark, () -> Config.watermark = !Config.watermark));
                p.add(new Module("Kill Effect", () -> Config.killEffect, () -> Config.killEffect = !Config.killEffect));
                p.add(new Slider("Style", 0, 2, () -> (float) Config.killEffectStyle, v -> Config.killEffectStyle = Math.round(v), true));
                break;
        }
    }

    @Override
    public void render(DrawContext g, int mouseX, int mouseY, float delta) {
        for (Panel p : panels) {
            p.render(g, mouseX, mouseY, this.textRenderer);
        }
        g.drawCenteredTextWithShadow(this.textRenderer, Text.literal("Right Shift - close"), this.width / 2, this.height - 11, 0xFF70708A);
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float deltaTick) {
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT || keyCode == GLFW.GLFW_KEY_ESCAPE) {
            this.close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0) {
            for (int i = panels.size() - 1; i >= 0; i--) {
                Panel p = panels.get(i);
                int h = p.totalH();
                if (mx >= p.x && mx <= p.x + pw && my >= p.y && my <= p.y + h) {
                    if (my < p.y + HEADER_H) {
                        dragPanel = p;
                        dragDX = (int) mx - p.x;
                        dragDY = (int) my - p.y;
                        return true;
                    }
                    int ey = p.y + HEADER_H + PAD;
                    for (Object e : p.entries) {
                        int eh = entryH(e);
                        if (my >= ey && my < ey + eh) {
                            if (e instanceof Module) {
                                ((Module) e).onClick.run();
                            } else {
                                activeSlider = (Slider) e;
                                updateSlider((int) mx);
                            }
                            return true;
                        }
                        ey += eh;
                    }
                    return true;
                }
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (activeSlider != null) {
            updateSlider((int) mx);
            return true;
        }
        if (dragPanel != null) {
            dragPanel.x = Math.max(0, Math.min(this.width - pw, (int) mx - dragDX));
            dragPanel.y = Math.max(0, Math.min(this.height - 30, (int) my - dragDY));
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        activeSlider = null;
        dragPanel = null;
        return super.mouseReleased(mx, my, button);
    }

    void updateSlider(int mx) {
        Slider s = activeSlider;
        if (s == null || s.trackW <= 0) return;
        float f = (mx - s.trackX) / (float) s.trackW;
        f = Math.max(0.0f, Math.min(1.0f, f));
        float v = s.min + f * (s.max - s.min);
        if (s.discrete) v = Math.round(v);
        s.set.accept(v);
    }

    @Override
    public void removed() {
        super.removed();
        int i = 0;
        for (Panel p : panels) {
            if (i < 6) {
                Config.panelX[i] = p.x;
                Config.panelY[i] = p.y;
            }
            i++;
        }
        Config.save();
    }

    class Panel {
        final String title;
        int x, y;
        final List<Object> entries = new ArrayList<>();

        Panel(String title, int x, int y) {
            this.title = title;
            this.x = x;
            this.y = y;
        }

        void add(Object e) {
            entries.add(e);
        }

        int totalH() {
            int h = HEADER_H + PAD;
            for (Object e : entries) h += entryH(e);
            return h;
        }

        void render(DrawContext g, int mx, int my, TextRenderer tr) {
            int h = totalH();
            g.fill(x, y, x + pw, y + h, BG);
            g.fill(x, y, x + pw, y + HEADER_H, HEADER_BG);
            g.fill(x, y + HEADER_H - 2, x + pw, y + HEADER_H, BLUE);
            g.drawText(tr, Text.literal(title), x + 4, y + 3, 0xFFFFFFFF, false);
            int ey = y + HEADER_H + PAD;
            for (Object e : entries) {
                if (e instanceof Module) {
                    Module m = (Module) e;
                    boolean hover = mx >= x + 2 && mx <= x + pw - 2 && my >= ey && my < ey + BTN_H;
                    boolean on = m.isOn != null && m.isOn.getAsBoolean();
                    g.fill(x + 2, ey, x + pw - 2, ey + BTN_H, on ? ON : (hover ? HOVER : OFF));
                    String label = m.label + (m.isOn != null ? (on ? "  o" : "") : "  >");
                    g.drawText(tr, Text.literal(label), x + 5, ey + 2, on ? 0xFFFFFFFF : 0xFFB8B8C8, false);
                    ey += BTN_H + PAD;
                } else {
                    Slider s = (Slider) e;
                    g.drawText(tr, Text.literal(s.label + ": " + s.display()), x + 4, ey, 0xFF9A9AB4, false);
                    ey += 9;
                    int trackY = ey;
                    g.fill(x + 4, trackY, x + pw - 4, trackY + 4, OFF);
                    float f = (s.get.getAsFloat() - s.min) / (s.max - s.min);
                    f = Math.max(0.0f, Math.min(1.0f, f));
                    int kx = (int) (x + 4 + f * (pw - 8));
                    g.fill(Math.max(x + 4, kx - 2), trackY - 2, Math.min(x + pw - 4, kx + 2), trackY + 6, BLUE);
                    s.trackX = x + 4;
                    s.trackW = pw - 8;
                    s.trackY = trackY;
                    ey += 11;
                }
            }
        }
    }

    static class Module {
        final String label;
        final BooleanSupplier isOn;
        final Runnable onClick;

        Module(String label, BooleanSupplier isOn, Runnable onClick) {
            this.label = label;
            this.isOn = isOn;
            this.onClick = onClick;
        }
    }

    static class Slider {
        final String label;
        final float min, max;
        final FloatSupplier get;
        final FloatConsumer set;
        final boolean discrete;
        int trackX = 0, trackY = 0, trackW = 0;

        Slider(String label, float min, float max, FloatSupplier get, FloatConsumer set, boolean discrete) {
            this.label = label;
            this.min = min;
            this.max = max;
            this.get = get;
            this.set = set;
            this.discrete = discrete;
        }

        String display() {
            float v = get.getAsFloat();
            if (discrete) {
                int i = Math.round(v);
                if (label.equals("Style")) {
                    return STYLES[Math.max(0, Math.min(2, i))];
                }
                return PALETTE[Math.max(0, Math.min(7, i))];
            }
            return String.valueOf((int) v);
        }
    }
}
