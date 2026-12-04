package com.axiomstudio.navidad.mixin;

import com.axiomstudio.navidad.client.AxiomNavidadClient;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BackgroundRenderer.class)
public class BackgroundRendererMixin {

    // Cielo gris-azulado y frío durante el evento navideño
    @Inject(method = "applyFog", at = @At("HEAD"))
    private static void axiomnavidad$colorCielo(Camera camera, BackgroundRenderer.FogType fogType,
                                                Vector4f color, float viewDistance, boolean thickFog,
                                                float tickDelta, CallbackInfo ci) {
        if (!AxiomNavidadClient.eventoNavidadActivo()) return;
        if (fogType != BackgroundRenderer.FogType.FOG_TERRAIN) return;
        color.set(0.75f, 0.80f, 0.88f, 1.0f);
    }

    // Neblina pequeña: empieza a verse a ~60% de la distancia de render
    @Inject(method = "applyFog", at = @At("TAIL"))
    private static void axiomnavidad$neblina(Camera camera, BackgroundRenderer.FogType fogType,
                                             Vector4f color, float viewDistance, boolean thickFog,
                                             float tickDelta, CallbackInfo ci) {
        if (!AxiomNavidadClient.eventoNavidadActivo()) return;
        if (fogType != BackgroundRenderer.FogType.FOG_TERRAIN) return;
        RenderSystem.setShaderFogStart(viewDistance * 0.6f);
        RenderSystem.setShaderFogEnd(viewDistance * 0.95f);
    }
}
