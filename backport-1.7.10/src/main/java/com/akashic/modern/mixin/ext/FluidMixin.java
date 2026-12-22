package com.akashic.modern.mixin.ext;

import net.minecraftforge.fluids.Fluid;

import org.spongepowered.asm.mixin.Mixin;

import com.akashic.modern.ext.FluidExt;

/** Acrescenta {@link FluidExt} à classe do Forge. */
@Mixin(value = Fluid.class, remap = false)
public abstract class FluidMixin implements FluidExt {}
