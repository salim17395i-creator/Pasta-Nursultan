package com.nursultan;

import net.minecraft.client.MinecraftClient;

public class Fullbright {
    static double prev = -1;

    public static void set(boolean on) {
        try {
            var opt = MinecraftClient.getInstance().options.getGamma();
            if (opt == null) return;
            if (on) {
                if (prev < 0) prev = opt.getValue();
                opt.setValue(15.0);
            } else if (prev >= 0) {
                opt.setValue(Math.max(0.0, prev));
                prev = -1;
            }
        } catch (Exception ignored) {
        }
    }
}
