package com.nyx;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;

import java.util.ArrayList;
import java.util.List;

/** Draws the cute HUD panel and shared drawing helpers (Mojang names, MC 26.x). */
public final class NyxHud {
    private NyxHud() {}

    public record Theme(String name, int accent, int soft) {}

    public static final Theme[] THEMES = {
            new Theme("Sakura Pink", 0xFFFF7FB5, 0xFFFFC4DD),
            new Theme("Lavender", 0xFFB58CFF, 0xFFDCCBFF),
            new Theme("Mint", 0xFF6FE3B5, 0xFFC2F5E0),
            new Theme("Sky Blue", 0xFF6FC3FF, 0xFFC5E6FF),
            new Theme("Peach", 0xFFFFA77A, 0xFFFFD6BF),
    };

    // Own FPS counter (counts HUD frames per second).
    private static long lastNs = System.nanoTime();
    private static int frames = 0;
    private static int fps = 0;

    public static Theme theme() {
        int i = Math.floorMod(NyxConfig.get().theme, THEMES.length);
        return THEMES[i];
    }

    /** Accent color; softly pulses between accent and soft color when animation is on. */
    public static int accent() {
        Theme t = theme();
        if (!NyxConfig.get().animated) {
            return t.accent();
        }
        float time = (System.currentTimeMillis() % 100000L) / 1000f;
        float k = (float) (Math.sin(time * 2.2) * 0.5 + 0.5);
        return lerp(t.accent(), t.soft(), k * 0.6f);
    }

    public static int lerp(int a, int b, float t) {
        int ar = (a >> 16) & 255, ag = (a >> 8) & 255, ab = a & 255;
        int br = (b >> 16) & 255, bg = (b >> 8) & 255, bb = b & 255;
        int r = (int) (ar + (br - ar) * t);
        int g = (int) (ag + (bg - ag) * t);
        int bl = (int) (ab + (bb - ab) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }

    /** Rectangle with the four corner pixels cut off, for a soft rounded look. */
    public static void roundRect(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        g.fill(x + 1, y, x + w - 1, y + h, color);
        g.fill(x, y + 1, x + 1, y + h - 1, color);
        g.fill(x + w - 1, y + 1, x + w, y + h - 1, color);
    }

    private static void bar(GuiGraphicsExtractor g, Font font, int x, int y, int w, int h,
                            float frac, int color, String label) {
        frac = Math.max(0f, Math.min(1f, frac));
        roundRect(g, x, y, w, h, 0x66000000);
        int fw = Math.round((w - 2) * frac);
        if (fw > 0) {
            roundRect(g, x + 1, y + 1, fw, h - 2, color);
        }
        int tw = font.width(label);
        g.text(font, label, x + (w - tw) / 2, y + (h - 8) / 2 + 1, 0xFFFFFFFF, true);
    }

    /** HUD element callback: (GuiGraphicsExtractor, DeltaTracker). */
    public static void extract(GuiGraphicsExtractor g, DeltaTracker tickCounter) {
        NyxConfig cfg = NyxConfig.get();
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (!cfg.hudEnabled || player == null) {
            return;
        }

        frames++;
        long now = System.nanoTime();
        if (now - lastNs >= 1_000_000_000L) {
            fps = frames;
            frames = 0;
            lastNs = now;
        }

        Font font = mc.font;
        List<String> lines = new ArrayList<>();
        if (cfg.showFps) {
            lines.add(fps + " FPS");
        }
        if (cfg.showCoords) {
            lines.add("XYZ " + player.getBlockX() + " " + player.getBlockY() + " " + player.getBlockZ());
        }
        if (cfg.showDirection) {
            String d = player.getDirection().getSerializedName();
            lines.add("Facing " + Character.toUpperCase(d.charAt(0)) + d.substring(1));
        }
        boolean bars = cfg.showBars;
        if (lines.isEmpty() && !bars) {
            return;
        }

        String title = "~ NYX ~";
        int textW = font.width(title);
        for (String s : lines) {
            textW = Math.max(textW, font.width(s));
        }
        if (bars) {
            textW = Math.max(textW, 90);
        }

        int x = 6, y = 6;
        int pw = textW + 16;
        int ph = 6 + 13 + lines.size() * 11 + (bars ? 2 * 12 : 0) + 3;

        int accent = accent();
        int alpha = Math.round(cfg.opacity * 255 / 100f);
        int bg = (alpha << 24) | 0x1E1230;

        roundRect(g, x - 1, y - 1, pw + 2, ph + 2, (accent & 0x00FFFFFF) | 0xC0000000);
        roundRect(g, x, y, pw, ph, bg);
        g.fill(x + 3, y + 1, x + pw - 3, y + 2, accent);

        g.text(font, title, x + 8, y + 5, accent, true);

        int ty = y + 19;
        for (String s : lines) {
            g.text(font, s, x + 8, ty, 0xFFFFFFFF, true);
            ty += 11;
        }

        if (bars) {
            float hp = player.getHealth();
            float max = Math.max(1f, player.getMaxHealth());
            int hpColor = hp <= 6f ? 0xFFFF4D6D : 0xFFFF7FA0;
            bar(g, font, x + 8, ty, pw - 16, 10, hp / max, hpColor,
                    (int) Math.ceil(hp) + "/" + (int) max);
            ty += 12;
            int food = player.getFoodData().getFoodLevel();
            bar(g, font, x + 8, ty, pw - 16, 10, food / 20f, 0xFFFFC36B, food + "/20");
        }
    }
}
