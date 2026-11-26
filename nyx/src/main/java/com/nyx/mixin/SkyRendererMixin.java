package com.nyx.mixin;

import com.nyx.SkyTint;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Tints the sky disc colour. The target is given as a string and require = 0 / defaultRequire = 0,
 * so if a Minecraft version has no matching method the mixin simply does nothing instead of crashing.
 */
@Mixin(targets = "net.minecraft.client.renderer.SkyRenderer")
public abstract class SkyRendererMixin {

    @ModifyVariable(method = "renderSkyDisc", at = @At("HEAD"), argsOnly = true, require = 0)
    private Vector3fc nyx$tintSky(Vector3fc skyColor) {
        return SkyTint.apply(skyColor);
    }
}
