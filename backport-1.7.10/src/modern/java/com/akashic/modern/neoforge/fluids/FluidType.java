package com.akashic.modern.neoforge.fluids;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import com.akashic.modern.neoforge.common.SoundAction;
import com.akashic.modern.neoforge.common.SoundActions;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.sounds.SoundEvent;
import com.akashic.modern.sounds.SoundEvents;
import com.akashic.modern.sounds.SoundSource;
import com.akashic.modern.tags.FluidTags;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.material.FluidState;
import com.akashic.modern.world.level.material.Fluids;

/** Como um fluido se comporta fora do escoamento: nome, som, peso, luz e o efeito em quem está dentro dele. */
public class FluidType {

    /** Milibaldes num balde. */
    public static final int BUCKET_VOLUME = 1000;

    private final Properties properties;
    /** Aparência; só existe no cliente. */
    private Object renderProperties;

    public FluidType(Properties properties) {
        this.properties = properties;
    }

    public String getDescriptionId() {
        return properties.descriptionId == null ? "" : properties.descriptionId;
    }

    public String getDescriptionId(FluidStack stack) {
        return getDescriptionId();
    }

    public Component getDescription() {
        return Component.translatable(getDescriptionId());
    }

    public Component getDescription(FluidStack stack) {
        return Component.translatable(getDescriptionId(stack));
    }

    public int getLightLevel() {
        return properties.lightLevel;
    }

    public int getLightLevel(FluidStack stack) {
        return getLightLevel();
    }

    public int getLightLevel(FluidState state, IBlockAccess level, BlockPos pos) {
        return getLightLevel();
    }

    public int getDensity() {
        return properties.density;
    }

    public int getDensity(FluidStack stack) {
        return getDensity();
    }

    public int getTemperature() {
        return properties.temperature;
    }

    public int getTemperature(FluidStack stack) {
        return getTemperature();
    }

    public int getViscosity() {
        return properties.viscosity;
    }

    public int getViscosity(FluidStack stack) {
        return getViscosity();
    }

    /** @return {@code null} se este fluido não tem som próprio para a ocasião */
    public SoundEvent getSound(SoundAction action) {
        return properties.sounds.get(action);
    }

    public SoundEvent getSound(FluidStack stack, SoundAction action) {
        return getSound(action);
    }

    public SoundEvent getSound(Entity entity, SoundAction action) {
        return getSound(action);
    }

    public SoundEvent getSound(EntityPlayer player, IBlockAccess level, BlockPos pos, SoundAction action) {
        return getSound(action);
    }

    // Efeito em quem está dentro

    /** Força da correnteza sobre a entidade. */
    public double motionScale(Entity entity) {
        return properties.motionScale;
    }

    public boolean canPushEntity(Entity entity) {
        return properties.canPushEntity;
    }

    public boolean canSwim(Entity entity) {
        return properties.canSwim;
    }

    public boolean canDrownIn(Entity entity) {
        return properties.canDrown;
    }

    /** Por quanto a distância de queda é multiplicada a cada tick. */
    public float getFallDistanceModifier(Entity entity) {
        return properties.fallDistanceModifier;
    }

    public boolean canExtinguish(Entity entity) {
        return properties.canExtinguish;
    }

    public boolean canExtinguish(FluidState state, IBlockAccess level, BlockPos pos) {
        return properties.canExtinguish;
    }

    public boolean supportsBoating() {
        return properties.supportsBoating;
    }

    // No mundo

    public boolean canConvertToSource(FluidState state, World level, BlockPos pos) {
        return properties.canConvertToSource;
    }

    public boolean canConvertToSource(FluidStack stack) {
        return properties.canConvertToSource;
    }

    /** Diz se molha a terra arada. */
    public boolean canHydrate(FluidState state, IBlockAccess level, BlockPos pos, BlockState source,
        BlockPos sourcePos) {
        return properties.canHydrate;
    }

    public ItemStack getBucket(FluidStack stack) {
        return new ItemStack(
            stack.getFluid()
                .getBucket());
    }

    public FluidState getStateForPlacement(World level, BlockPos pos, FluidStack stack) {
        return stack.getFluid()
            .defaultFluidState();
    }

    public BlockState getBlockForFluidState(World level, BlockPos pos, FluidState state) {
        return state.createLegacyBlock();
    }

    public final boolean canBePlacedInLevel(World level, BlockPos pos, FluidState state) {
        return !getBlockForFluidState(level, pos, state).isAir();
    }

    public final boolean canBePlacedInLevel(World level, BlockPos pos, FluidStack stack) {
        return canBePlacedInLevel(level, pos, getStateForPlacement(level, pos, stack));
    }

    /** Diz se evapora ao ser posto, como a água no Nether. */
    public boolean isVaporizedOnPlacement(World level, BlockPos pos, FluidStack stack) {
        return level.dimensionType()
            .ultraWarm() && getStateForPlacement(level, pos, stack).is(FluidTags.WATER);
    }

    /** Chamado no lugar de pôr o fluido quando {@link #isVaporizedOnPlacement} diz que ele evapora. */
    public void onVaporize(EntityPlayer player, World level, BlockPos pos, FluidStack stack) {
        SoundEvent sound = getSound(player, level, pos, SoundActions.FLUID_VAPORIZE);
        float pitch = 2.6F + (level.rand.nextFloat() - level.rand.nextFloat()) * 0.8F;
        level.playSound(
            player,
            pos,
            sound == null ? SoundEvents.FIRE_EXTINGUISH : sound,
            SoundSource.BLOCKS,
            0.5F,
            pitch);
        for (int i = 0; i < 8; i++) level.spawnParticle(
            "largesmoke",
            pos.getX() + level.rand.nextDouble(),
            pos.getY() + level.rand.nextDouble(),
            pos.getZ() + level.rand.nextDouble(),
            0,
            0,
            0);
    }

    public final boolean isAir() {
        return this == Fluids.EMPTY.getFluidType();
    }

    public final boolean isVanilla() {
        return this == Fluids.WATER.getFluidType() || this == Fluids.LAVA.getFluidType();
    }

    public boolean isLighterThanAir() {
        return getDensity() <= 0;
    }

    /** Entrega a aparência. Só é chamado no cliente. */
    public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {}

    /** Use {@link IClientFluidTypeExtensions#of}. */
    public final Object renderProperties() {
        return renderProperties;
    }

    public final void setRenderProperties(Object value) {
        renderProperties = value;
    }

    @Override
    public String toString() {
        return "FluidType[" + getDescriptionId() + "]";
    }

    public static final class Properties {

        private final Map<SoundAction, SoundEvent> sounds = new HashMap<>();
        private String descriptionId;
        private double motionScale = 0.014;
        private boolean canPushEntity = true;
        private boolean canSwim = true;
        private boolean canDrown = true;
        private float fallDistanceModifier = 0.5F;
        private boolean canExtinguish;
        private boolean canConvertToSource;
        private boolean supportsBoating;
        private boolean canHydrate;
        private int lightLevel;
        private int density = 1000;
        private int temperature = 300;
        private int viscosity = 1000;

        private Properties() {}

        public static Properties create() {
            return new Properties();
        }

        public Properties descriptionId(String v) {
            descriptionId = v;
            return this;
        }

        public Properties motionScale(double v) {
            motionScale = v;
            return this;
        }

        public Properties canPushEntity(boolean v) {
            canPushEntity = v;
            return this;
        }

        public Properties canSwim(boolean v) {
            canSwim = v;
            return this;
        }

        public Properties canDrown(boolean v) {
            canDrown = v;
            return this;
        }

        public Properties fallDistanceModifier(float v) {
            fallDistanceModifier = v;
            return this;
        }

        public Properties canExtinguish(boolean v) {
            canExtinguish = v;
            return this;
        }

        public Properties canConvertToSource(boolean v) {
            canConvertToSource = v;
            return this;
        }

        public Properties supportsBoating(boolean v) {
            supportsBoating = v;
            return this;
        }

        public Properties canHydrate(boolean v) {
            canHydrate = v;
            return this;
        }

        public Properties sound(SoundAction action, SoundEvent sound) {
            sounds.put(action, sound);
            return this;
        }

        public Properties lightLevel(int v) {
            lightLevel = v;
            return this;
        }

        public Properties density(int v) {
            density = v;
            return this;
        }

        public Properties temperature(int v) {
            temperature = v;
            return this;
        }

        public Properties viscosity(int v) {
            viscosity = v;
            return this;
        }
    }
}
