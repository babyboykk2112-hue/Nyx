package com.nyx;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.OptionInstance;
import net.minecraft.resources.Identifier;

public class NyxClient implements ClientModInitializer {
    public static final String MOD_ID = "nyx";

    private static KeyMapping openKey;
    private static KeyMapping zoomKey;

    private static boolean fovApplied = false;
    private static boolean zooming = false;
    private static int savedFov = 70;

    @Override
    public void onInitializeClient() {
        NyxConfig.load();

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(MOD_ID, "main"));

        // NOTE: on Minecraft 26.3 change InputConstants.Type.KEYSYM to InputConstants.Type.KEYBOARD.
        openKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.nyx.open", InputConstants.Type.KEYSYM, InputConstants.KEY_RSHIFT, category));
        zoomKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.nyx.zoom", InputConstants.Type.KEYSYM, InputConstants.KEY_C, category));

        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath(MOD_ID, "panel"), NyxHud::extract);

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (openKey.consumeClick()) {
                if (mc.gui.screen() == null) {
                    mc.gui.setScreen(new NyxSettingsScreen(null));
                }
            }

            OptionInstance<Integer> fov = mc.options.fov();

            // Apply the saved FOV once per game session.
            if (!fovApplied) {
                fov.set(NyxConfig.get().fov);
                fovApplied = true;
            }

            // Hold C to zoom in, release to go back.
            boolean wantZoom = zoomKey.isDown() && mc.gui.screen() == null;
            if (wantZoom && !zooming) {
                savedFov = fov.get();
                fov.set(30);
                zooming = true;
            } else if (!wantZoom && zooming) {
                fov.set(savedFov);
                zooming = false;
            }
        });
    }
}
