package com.nyx;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

/** Card-style settings menu (opened with Right Shift). */
public class NyxSettingsScreen extends Screen {
    private static final int CARD_W = 124;
    private static final int CARD_H = 48;
    private static final int GAP = 6;
    private static final int COLS = 3;
    private static final int PW = COLS * CARD_W + (COLS - 1) * GAP + 28; // 412

    private final Screen parent;
    private int px, py;

    public NyxSettingsScreen(Screen parent) {
        super(Component.literal("NYX Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        NyxConfig cfg = NyxConfig.get();

        int rows = 3;
        int ph = 28 + 24 + GAP + rows * (CARD_H + GAP) + 28;
        px = (width - PW) / 2;
        py = Math.max(4, (height - ph) / 2);

        // Panel goes first so it is drawn behind everything else.
        addRenderableWidget(new PanelWidget(px, py, PW, ph));

        int ix = px + 14;
        int iw = PW - 28;
        int y = py + 28;

        int sw = (iw - GAP) / 2;
        addRenderableWidget(new IntSlider(ix, y, sw, 20, "FOV", "", 30, 110, cfg.fov, v -> {
            cfg.fov = v;
            minecraft.options.fov().set(v);
        }));
        addRenderableWidget(new IntSlider(ix + sw + GAP, y, sw, 20, "Panel opacity", "%", 10, 100,
                cfg.opacity, v -> cfg.opacity = v));
        y += 24 + GAP;

        int i = 0;
        i = card(ix, y, i, "HUD Panel", "Show the cute info", "panel on screen.",
                () -> cfg.hudEnabled, v -> cfg.hudEnabled = v);
        i = card(ix, y, i, "FPS Counter", "Frames per second", "in the panel.",
                () -> cfg.showFps, v -> cfg.showFps = v);
        i = card(ix, y, i, "Coordinates", "Your X, Y and Z", "position.",
                () -> cfg.showCoords, v -> cfg.showCoords = v);
        i = card(ix, y, i, "Direction", "Which way you are", "facing.",
                () -> cfg.showDirection, v -> cfg.showDirection = v);
        i = card(ix, y, i, "Vitals", "Health and food", "bars.",
                () -> cfg.showBars, v -> cfg.showBars = v);
        i = card(ix, y, i, "Glow Pulse", "Accent colour softly", "pulses.",
                () -> cfg.animated, v -> cfg.animated = v);
        i = card(ix, y, i, "FPS Boost", "Lower render, sim", "and entity distance.",
                () -> cfg.fpsBoost, v -> {
                    cfg.fpsBoost = v;
                    FpsBoost.apply(minecraft, v);
                });
        i = skyCard(ix, y, i);
        y += rows * (CARD_H + GAP);

        int half = (iw - GAP) / 2;
        addRenderableWidget(Button.builder(themeLabel(), btn -> {
            cfg.theme = (cfg.theme + 1) % NyxHud.THEMES.length;
            btn.setMessage(themeLabel());
        }).bounds(ix, y, half, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), btn -> onClose())
                .bounds(ix + half + GAP, y, half, 20).build());
    }

    /** Adds one card (background + ON/OFF pill) at grid slot i. Returns next slot. */
    private int card(int ix, int y0, int i, String title, String line1, String line2,
                     BooleanSupplier get, Consumer<Boolean> set) {
        int col = i % COLS;
        int row = i / COLS;
        int x = ix + col * (CARD_W + GAP);
        int y = y0 + row * (CARD_H + GAP);

        addRenderableWidget(new CardWidget(x, y, CARD_W, CARD_H, title, line1, line2));
        addRenderableWidget(Button.builder(pillLabel(get.getAsBoolean()), btn -> {
            boolean nv = !get.getAsBoolean();
            set.accept(nv);
            btn.setMessage(pillLabel(nv));
        }).bounds(x + CARD_W - 38, y + 5, 32, 14).build());
        return i + 1;
    }

    /** Sky card: one wide button that cycles through the sky colour presets. */
    private int skyCard(int ix, int y0, int i) {
        NyxConfig cfg = NyxConfig.get();
        int col = i % COLS;
        int row = i / COLS;
        int x = ix + col * (CARD_W + GAP);
        int y = y0 + row * (CARD_H + GAP);

        addRenderableWidget(new CardWidget(x, y, CARD_W, CARD_H, "Sky", "Click the button to", "change sky colour."));
        addRenderableWidget(Button.builder(Component.literal(SkyTint.name()), btn -> {
            cfg.sky = (cfg.sky + 1) % SkyTint.NAMES.length;
            btn.setMessage(Component.literal(SkyTint.name()));
        }).bounds(x + CARD_W - 70, y + 5, 64, 14).build());
        return i + 1;
    }

    private Component themeLabel() {
        return Component.literal("Theme: " + NyxHud.theme().name());
    }

    private static Component pillLabel(boolean on) {
        return Component.literal(on ? "ON" : "OFF")
                .withStyle(on ? ChatFormatting.GREEN : ChatFormatting.RED);
    }

    @Override
    public void onClose() {
        NyxConfig.save();
        minecraft.options.save();
        minecraft.gui.setScreen(parent);
    }

    /** Non-interactive background panel with title. */
    private static class PanelWidget extends AbstractWidget {
        PanelWidget(int x, int y, int w, int h) {
            super(x, y, w, h, Component.empty());
            this.active = false; // never swallows clicks meant for buttons
        }

        @Override
        protected void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
            int accent = NyxHud.accent();
            int x = getX(), y = getY();
            NyxHud.roundRect(g, x - 2, y - 2, width + 4, height + 4, accent);
            NyxHud.roundRect(g, x, y, width, height, 0xF01A1028);
            g.fill(x + 6, y + 22, x + width - 6, y + 23, (accent & 0x00FFFFFF) | 0x80000000);

            Font font = Minecraft.getInstance().font;
            String title = "~ NYX ~   Render";
            g.text(font, title, x + (width - font.width(title)) / 2, y + 8, accent, true);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
        }
    }

    /** Non-interactive card background with a title and two description lines. */
    private static class CardWidget extends AbstractWidget {
        private final String title;
        private final String line1;
        private final String line2;

        CardWidget(int x, int y, int w, int h, String title, String line1, String line2) {
            super(x, y, w, h, Component.empty());
            this.title = title;
            this.line1 = line1;
            this.line2 = line2;
            this.active = false;
        }

        @Override
        protected void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
            int x = getX(), y = getY();
            int accent = NyxHud.accent();
            NyxHud.roundRect(g, x, y, width, height, 0x55FFFFFF);
            NyxHud.roundRect(g, x + 1, y + 1, width - 2, height - 2, 0xFF241838);
            g.fill(x + 6, y + 6, x + 8, y + 18, accent); // small accent tick

            Font font = Minecraft.getInstance().font;
            g.text(font, title, x + 12, y + 9, 0xFFFFFFFF, true);
            g.text(font, line1, x + 8, y + 24, 0xFFB8AAD0, false);
            g.text(font, line2, x + 8, y + 35, 0xFFB8AAD0, false);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
        }
    }

    /** Integer slider. */
    private static class IntSlider extends AbstractSliderButton {
        private final String label;
        private final String suffix;
        private final int min;
        private final int max;
        private final IntConsumer onChange;

        IntSlider(int x, int y, int w, int h, String label, String suffix,
                  int min, int max, int current, IntConsumer onChange) {
            super(x, y, w, h, Component.empty(), (current - min) / (double) (max - min));
            this.label = label;
            this.suffix = suffix;
            this.min = min;
            this.max = max;
            this.onChange = onChange;
            updateMessage();
        }

        private int intValue() {
            return min + (int) Math.round(value * (max - min));
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.literal(label + ": " + intValue() + suffix));
        }

        @Override
        protected void applyValue() {
            onChange.accept(intValue());
        }
    }
}
