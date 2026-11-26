package com.nyx;

import org.joml.Vector3f;
import org.joml.Vector3fc;

/** Sky colour presets. Keeps the day/night cycle by scaling with the vanilla sky brightness. */
public final class SkyTint {
    private SkyTint() {}

    public static final String[] NAMES = {
            "Off", "Galaxy", "Aether", "Nocturne", "Sunset", "Mint", "Sakura", "Rainbow"
    };

    private static final float[][] COLORS = {
            null,                       // Off
            {0.38f, 0.14f, 0.72f},      // Galaxy
            {0.58f, 0.66f, 0.74f},      // Aether
            {0.16f, 0.08f, 0.30f},      // Nocturne
            {0.98f, 0.48f, 0.30f},      // Sunset
            {0.35f, 0.88f, 0.72f},      // Mint
            {1.00f, 0.62f, 0.80f},      // Sakura
            null,                       // Rainbow (animated)
    };

    public static String name() {
        return NAMES[Math.floorMod(NyxConfig.get().sky, NAMES.length)];
    }

    /** Called from SkyRendererMixin with the vanilla sky colour; returns the colour to draw. */
    public static Vector3fc apply(Vector3fc original) {
        int mode = Math.floorMod(NyxConfig.get().sky, NAMES.length);
        if (mode == 0) {
            return original;
        }

        float[] c;
        if (mode == NAMES.length - 1) {
            c = hsv((System.currentTimeMillis() % 30000L) / 30000f, 0.55f, 1.0f);
        } else {
            c = COLORS[mode];
        }

        // Vanilla noon sky has a max component of about 1.0; at night it is close to 0.
        float day = Math.max(original.x(), Math.max(original.y(), original.z()));
        float scale = Math.max(0.04f, Math.min(1f, day));
        return new Vector3f(c[0] * scale, c[1] * scale, c[2] * scale);
    }

    private static float[] hsv(float h, float s, float v) {
        float r = 0, g = 0, b = 0;
        int i = (int) Math.floor(h * 6f);
        float f = h * 6f - i;
        float p = v * (1f - s);
        float q = v * (1f - f * s);
        float t = v * (1f - (1f - f) * s);
        switch (Math.floorMod(i, 6)) {
            case 0 -> { r = v; g = t; b = p; }
            case 1 -> { r = q; g = v; b = p; }
            case 2 -> { r = p; g = v; b = t; }
            case 3 -> { r = p; g = q; b = v; }
            case 4 -> { r = t; g = p; b = v; }
            default -> { r = v; g = p; b = q; }
        }
        return new float[]{r, g, b};
    }
}
