package com.nursultan;

import net.minecraft.client.MinecraftClient;

public class ZoomHandler {
    static boolean active = false;
    static int prevFov = -1;

    public static void tick(MinecraftClient mc) {
        if (mc.player == null || mc.options == null) return;
        boolean want = Config.zoomToggle || (NursultanClient.zoomKey != null && NursultanClient.zoomKey.isPressed());
        if (want && !active) {
            try {
                prevFov = mc.options.getFov().getValue();
                active = true;
                mc.options.getFov().setValue(Math.max(5, (int) (prevFov * 0.28)));
            } catch (Exception ignored) {
            }
        } else if (!want && active) {
            active = false;
            try {
                if (prevFov > 0) mc.options.getFov().setValue(prevFov);
            } catch (Exception ignored) {
            }
        }
    }
}
