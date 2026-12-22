package com.akashic.modern.neoforge.fluids;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.block.Block;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidContainerRegistry;

import com.akashic.modern.neoforge.common.SoundActions;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.sounds.SoundEvents;
import com.akashic.modern.world.level.material.Fluids;

/** Respostas do jogo moderno para fluidos que o port não registrou: água, lava e os de outros mods. */
public final class LegacyFluids {

    private static final Map<Fluid, FluidType> TYPES = new ConcurrentHashMap<>();

    private LegacyFluids() {}

    public static FluidType type(Fluid fluid) {
        return TYPES.computeIfAbsent(fluid.getSource(), LegacyFluids::create);
    }

    private static FluidType create(Fluid fluid) {
        FluidType.Properties properties = FluidType.Properties.create()
            .density(fluid.getDensity())
            .viscosity(fluid.getViscosity())
            .temperature(fluid.getTemperature())
            .lightLevel(fluid.getLuminosity());
        if (fluid == Fluids.EMPTY) return new FluidType(
            properties.descriptionId("block.minecraft.air")
                .motionScale(1)
                .canPushEntity(false)
                .canSwim(false)
                .canDrown(false)
                .fallDistanceModifier(1)
                .density(0)
                .temperature(0)
                .viscosity(0));
        if (fluid == Fluids.WATER) properties.fallDistanceModifier(0)
            .canExtinguish(true)
            .canConvertToSource(true)
            .supportsBoating(true)
            .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
            .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)
            .sound(SoundActions.FLUID_VAPORIZE, SoundEvents.FIRE_EXTINGUISH)
            .canHydrate(true);
        if (fluid == Fluids.LAVA) properties.canSwim(false)
            .canDrown(false)
            .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL_LAVA)
            .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY_LAVA);
        return new LegacyType(fluid, properties);
    }

    public static boolean isLava(Fluid fluid) {
        return fluid.getSource() == Fluids.LAVA;
    }

    public static int tickDelay(Fluid source, World level) {
        if (source == Fluids.WATER) return 5;
        if (source == Fluids.LAVA) return level.dimensionType()
            .ultraWarm() ? 10 : 30;
        Block block = source.getBlock();
        return block == null ? 5 : block.tickRate(level);
    }

    public static Item bucket(Fluid source) {
        if (source == Fluids.WATER) return Items.water_bucket;
        if (source == Fluids.LAVA) return Items.lava_bucket;
        ItemStack filled = source == Fluids.EMPTY ? null
            : FluidContainerRegistry.fillFluidContainer(
                new net.minecraftforge.fluids.FluidStack(source, FluidType.BUCKET_VOLUME),
                new ItemStack(Items.bucket));
        return filled == null || filled.getItem() == null ? com.akashic.modern.world.item.Items.AIR : filled.getItem();
    }

    /** O nome vem de quem registrou o fluido, e pode depender dos dados da pilha. */
    private static final class LegacyType extends FluidType {

        private final Fluid fluid;

        LegacyType(Fluid fluid, Properties properties) {
            super(properties.descriptionId(fluid.getUnlocalizedName()));
            this.fluid = fluid;
        }

        @Override
        public Component getDescription() {
            return Component.literal(
                fluid.getLocalizedName(new net.minecraftforge.fluids.FluidStack(fluid, BUCKET_VOLUME)));
        }

        @Override
        public Component getDescription(FluidStack stack) {
            return Component.literal(fluid.getLocalizedName(stack.toLegacy()));
        }

        @Override
        public String getDescriptionId(FluidStack stack) {
            return fluid.getUnlocalizedName(stack.toLegacy());
        }

        /** No 1.7.10 um gás é marcado à parte, e nem sempre com densidade negativa. */
        @Override
        public boolean isLighterThanAir() {
            return fluid.isGaseous() || super.isLighterThanAir();
        }
    }
}
