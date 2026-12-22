package com.akashic.modern.mixin.compat;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

import com.akashic.modern.neoforge.capabilities.LegacyTankAccess;

/** Faz as entidades do Create com capacidade de fluidos serem tanques do 1.7.10. As subclasses herdam. */
@Pseudo
@Mixin(
    remap = false,
    targets = {
        "com.simibubi.create.content.contraptions.actors.psi.PortableFluidInterfaceBlockEntity",
        "com.simibubi.create.content.fluids.drain.ItemDrainBlockEntity",
        "com.simibubi.create.content.fluids.hosePulley.HosePulleyBlockEntity",
        "com.simibubi.create.content.fluids.spout.SpoutBlockEntity",
        "com.simibubi.create.content.fluids.tank.FluidTankBlockEntity",
        "com.simibubi.create.content.processing.basin.BasinBlockEntity" })
public abstract class FluidProviderMixin implements LegacyTankAccess {}
