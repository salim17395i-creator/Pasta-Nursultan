package com.nursultan;

import net.fabricmc.loader.api.FabricLoader;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Properties;

public class Config {
    public static boolean watermark = true;
    public static boolean coords = true;
    public static boolean armorStatus = false;
    public static boolean cps = false;
    public static boolean sprintHud = false;
    public static boolean potions = false;
    public static boolean fpsGraph = false;
    public static boolean keystrokes = false;
    public static boolean direction = false;
    public static boolean biome = false;

    public static boolean fullbright = false;
    public static boolean hitboxes = false;
    public static boolean targetEsp = false;
    public static boolean crosshairRing = false;
    public static boolean zoomToggle = false;
    public static boolean killEffect = false;

    public static int hitboxColor = 2;
    public static float hitboxOpacity = 1.0f;
    public static float hitboxRange = 24f;
    public static float particleRange = 24f;
    public static int crosshairColor = 2;
    public static float crosshairSize = 4f;
    public static int killEffectStyle = 0;

    public static int[] panelX = new int[6];
    public static int[] panelY = new int[6];

    static final java.io.File FILE = FabricLoader.getInstance().getConfigDir().resolve("nursultan.cfg").toFile();

    static {
        for (int i = 0; i < 6; i++) {
            panelX[i] = -1;
            panelY[i] = -1;
        }
    }

    public static void defaults() {
        watermark = true;
        coords = true;
        armorStatus = false;
        cps = false;
        sprintHud = false;
        potions = false;
        fpsGraph = false;
        keystrokes = false;
        direction = false;
        biome = false;
        fullbright = false;
        hitboxes = false;
        targetEsp = false;
        crosshairRing = false;
        zoomToggle = false;
        killEffect = false;
        hitboxColor = 2;
        hitboxOpacity = 1.0f;
        hitboxRange = 24f;
        particleRange = 24f;
        crosshairColor = 2;
        crosshairSize = 4f;
        killEffectStyle = 0;
        for (int i = 0; i < 6; i++) {
            panelX[i] = -1;
            panelY[i] = -1;
        }
    }

    public static void load() {
        defaults();
        Properties p = new Properties();
        try (FileInputStream in = new FileInputStream(FILE)) {
            p.load(in);
        } catch (Exception e) {
            return;
        }
        watermark = getB(p, "watermark", true);
        coords = getB(p, "coords", true);
        armorStatus = getB(p, "armorStatus", false);
        cps = getB(p, "cps", false);
        sprintHud = getB(p, "sprintHud", false);
        potions = getB(p, "potions", false);
        fpsGraph = getB(p, "fpsGraph", false);
        keystrokes = getB(p, "keystrokes", false);
        direction = getB(p, "direction", false);
        biome = getB(p, "biome", false);
        fullbright = getB(p, "fullbright", false);
        hitboxes = getB(p, "hitboxes", false);
        targetEsp = getB(p, "targetEsp", false);
        crosshairRing = getB(p, "crosshairRing", false);
        zoomToggle = getB(p, "zoomToggle", false);
        killEffect = getB(p, "killEffect", false);
        hitboxColor = getI(p, "hitboxColor", 2);
        hitboxOpacity = getF(p, "hitboxOpacity", 1.0f);
        hitboxRange = getF(p, "hitboxRange", 24f);
        particleRange = getF(p, "particleRange", 24f);
        crosshairColor = getI(p, "crosshairColor", 2);
        crosshairSize = getF(p, "crosshairSize", 4f);
        killEffectStyle = getI(p, "killEffectStyle", 0);
        for (int i = 0; i < 6; i++) {
            panelX[i] = getI(p, "panelX" + i, -1);
            panelY[i] = getI(p, "panelY" + i, -1);
        }
    }

    static boolean getB(Properties p, String k, boolean d) {
        try {
            return Boolean.parseBoolean(p.getProperty(k, String.valueOf(d)));
        } catch (Exception e) {
            return d;
        }
    }

    static int getI(Properties p, String k, int d) {
        try {
            return Integer.parseInt(p.getProperty(k, String.valueOf(d)));
        } catch (Exception e) {
            return d;
        }
    }

    static float getF(Properties p, String k, float d) {
        try {
            return Float.parseFloat(p.getProperty(k, String.valueOf(d)));
        } catch (Exception e) {
            return d;
        }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("watermark", String.valueOf(watermark));
        p.setProperty("coords", String.valueOf(coords));
        p.setProperty("armorStatus", String.valueOf(armorStatus));
        p.setProperty("cps", String.valueOf(cps));
        p.setProperty("sprintHud", String.valueOf(sprintHud));
        p.setProperty("potions", String.valueOf(potions));
        p.setProperty("fpsGraph", String.valueOf(fpsGraph));
        p.setProperty("keystrokes", String.valueOf(keystrokes));
        p.setProperty("direction", String.valueOf(direction));
        p.setProperty("biome", String.valueOf(biome));
        p.setProperty("fullbright", String.valueOf(fullbright));
        p.setProperty("hitboxes", String.valueOf(hitboxes));
        p.setProperty("targetEsp", String.valueOf(targetEsp));
        p.setProperty("crosshairRing", String.valueOf(crosshairRing));
        p.setProperty("zoomToggle", String.valueOf(zoomToggle));
        p.setProperty("killEffect", String.valueOf(killEffect));
        p.setProperty("hitboxColor", String.valueOf(hitboxColor));
        p.setProperty("hitboxOpacity", String.valueOf(hitboxOpacity));
        p.setProperty("hitboxRange", String.valueOf(hitboxRange));
        p.setProperty("particleRange", String.valueOf(particleRange));
        p.setProperty("crosshairColor", String.valueOf(crosshairColor));
        p.setProperty("crosshairSize", String.valueOf(crosshairSize));
        p.setProperty("killEffectStyle", String.valueOf(killEffectStyle));
        for (int i = 0; i < 6; i++) {
            p.setProperty("panelX" + i, String.valueOf(panelX[i]));
            p.setProperty("panelY" + i, String.valueOf(panelY[i]));
        }
        try (FileOutputStream out = new FileOutputStream(FILE)) {
            p.store(out, "Nursultan Legit config");
        } catch (Exception ignored) {
        }
    }

    public static void resetAll() {
        defaults();
        save();
    }
}
