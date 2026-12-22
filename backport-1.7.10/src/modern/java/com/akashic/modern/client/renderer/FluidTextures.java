package com.akashic.modern.client.renderer;

import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;

import com.akashic.modern.client.model.ModelIds;
import com.akashic.modern.client.model.ModelManager;
import com.akashic.modern.neoforge.client.extensions.common.IClientFluidTypeExtensions;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * Põe no atlas as texturas dos fluidos do port, que nenhum modelo cita, e as entrega também como ícones do Forge, que é
 * onde os tanques dos outros mods e o NEI procuram.
 */
public final class FluidTextures {

    @SubscribeEvent
    public void beforeStitch(TextureStitchEvent.Pre event) {
        if (event.map.getTextureType() != 0) return;
        for (Fluid fluid : FluidRegistry.getRegisteredFluids()
            .values()) {
            IClientFluidTypeExtensions look = IClientFluidTypeExtensions.of(fluid.getFluidType());
            if (look == IClientFluidTypeExtensions.DEFAULT) continue;
            ask(event.map, look.getStillTexture());
            ask(event.map, look.getFlowingTexture());
            ask(event.map, look.getOverlayTexture());
        }
    }

    private static void ask(TextureMap map, ResourceLocation texture) {
        if (texture != null) map.registerIcon(ModelIds.sprite(texture.toString()));
    }

    @SubscribeEvent
    public void afterStitch(TextureStitchEvent.Post event) {
        if (event.map.getTextureType() != 0) return;
        for (Fluid fluid : FluidRegistry.getRegisteredFluids()
            .values()) {
            IClientFluidTypeExtensions look = IClientFluidTypeExtensions.of(fluid.getFluidType());
            if (look.getStillTexture() == null) continue;
            ResourceLocation flowing = look.getFlowingTexture();
            fluid.setIcons(
                ModelManager.INSTANCE.getSprite(look.getStillTexture()
                    .toString()),
                ModelManager.INSTANCE.getSprite((flowing == null ? look.getStillTexture() : flowing).toString()));
        }
    }
}
