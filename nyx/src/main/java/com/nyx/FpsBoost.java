package com.nyx;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;

/**
 * Simple FPS preset: lowers render distance, simulation distance, entity distance and biome blend
 * while enabled, and restores the player's own values when disabled.
 */
public final class FpsBoost {
    private FpsBoost() {}

    public static void apply(Minecraft mc, boolean on) {
        NyxConfig cfg = NyxConfig.get();
        Options o = mc.options;
        if (on) {
            cfg.prevRender = o.renderDistance().get();
            cfg.prevSim = o.simulationDistance().get();
            cfg.prevEntity = o.entityDistanceScaling().get();
            cfg.prevBlend = o.biomeBlendRadius().get();
            o.renderDistance().set(Math.min(cfg.prevRender, 8));
            o.simulationDistance().set(Math.min(cfg.prevSim, 6));
            o.entityDistanceScaling().set(Math.min(cfg.prevEntity, 0.75));
            o.biomeBlendRadius().set(Math.min(cfg.prevBlend, 1));
        } else if (cfg.prevRender > 0) {
            o.renderDistance().set(cfg.prevRender);
            o.simulationDistance().set(cfg.prevSim);
            o.entityDistanceScaling().set(cfg.prevEntity);
            o.biomeBlendRadius().set(cfg.prevBlend);
            cfg.prevRender = 0;
        }
    }
}
