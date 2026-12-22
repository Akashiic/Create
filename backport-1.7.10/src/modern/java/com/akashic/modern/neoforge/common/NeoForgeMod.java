package com.akashic.modern.neoforge.common;

import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidRegistry;

import com.akashic.modern.core.Holder;
import com.akashic.modern.neoforge.fluids.FluidType;
import com.akashic.modern.sounds.SoundEvents;
import com.akashic.modern.world.level.material.FlowingTwin;
import com.akashic.modern.world.level.material.Fluids;

/** O que o próprio NeoForge registra e o Create usa. */
public final class NeoForgeMod {

    public static final Holder<FluidType> EMPTY_TYPE = Holder.direct(Fluids.EMPTY.getFluidType());
    public static final Holder<FluidType> WATER_TYPE = Holder.direct(Fluids.WATER.getFluidType());
    public static final Holder<FluidType> LAVA_TYPE = Holder.direct(Fluids.LAVA.getFluidType());

    public static final MilkHolder MILK = new MilkHolder(false);
    public static final MilkHolder FLOWING_MILK = new MilkHolder(true);

    private NeoForgeMod() {}

    /**
     * Garante que exista leite como fluido. Vários mods do 1.7.10 registram um com este nome; o primeiro a chegar fica, e o
     * port usa esse, para que o leite de todos seja o mesmo.
     */
    public static void enableMilkFluid() {
        if (FluidRegistry.isFluidRegistered("milk")) return;
        Fluid milk = new Milk();
        FluidRegistry.registerFluid(milk);
        FluidContainerRegistry.registerFluidContainer(
            new net.minecraftforge.fluids.FluidStack(milk, FluidType.BUCKET_VOLUME),
            new ItemStack(Items.milk_bucket),
            FluidContainerRegistry.EMPTY_BUCKET);
    }

    private static final class Milk extends Fluid {

        private final FluidType type = new FluidType(
            FluidType.Properties.create()
                .descriptionId("block.minecraft.milk")
                .density(1024)
                .viscosity(1024)
                .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY));

        Milk() {
            super("milk");
            setDensity(1024);
            setViscosity(1024);
        }

        @Override
        public FluidType getFluidType() {
            return type;
        }

        @Override
        public Item getBucket() {
            return Items.milk_bucket;
        }
    }

    /** Só existe depois de {@link #enableMilkFluid}. */
    public static final class MilkHolder implements java.util.function.Supplier<Fluid> {

        private final boolean flowing;

        private MilkHolder(boolean flowing) {
            this.flowing = flowing;
        }

        @Override
        public Fluid get() {
            Fluid milk = FluidRegistry.getFluid("milk");
            return flowing ? milk.getFlowing() : milk;
        }

        public Fluid value() {
            return get();
        }

        public ResourceLocation getId() {
            return new ResourceLocation(flowing ? FlowingTwin.nameFor("milk") : "milk");
        }
    }
}
