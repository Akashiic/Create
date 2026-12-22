package com.akashic.modern.mixin.accessor;

import net.minecraftforge.client.ForgeHooksClient;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = ForgeHooksClient.class, remap = false)
public interface WorldPassAccessor {

    @Accessor("worldRenderPass")
    static void modern$setPass(int pass) {
        throw new AssertionError();
    }
}
