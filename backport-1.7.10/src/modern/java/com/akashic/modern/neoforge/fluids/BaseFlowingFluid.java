package com.akashic.modern.neoforge.fluids;

import java.util.function.Supplier;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidContainerRegistry;

import com.akashic.modern.world.item.Items;
import com.akashic.modern.world.level.block.LiquidBlock;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.material.FluidState;

/**
 * Fluido do port. A fonte e o fluido correndo são dois objetos, como no jogo moderno; só a fonte entra no FluidRegistry.
 */
public abstract class BaseFlowingFluid extends Fluid {

    private final Properties properties;

    protected BaseFlowingFluid(Properties properties) {
        super(properties.takeName());
        this.properties = properties;
        FluidType type = properties.fluidType.get();
        setDensity(type.getDensity());
        setViscosity(type.getViscosity());
        setTemperature(type.getTemperature());
        setLuminosity(type.getLightLevel());
        setGaseous(type.isLighterThanAir());
    }

    /**
     * Conta ao Forge qual é o bloco e qual é o balde deste fluido. Chame na fonte, depois que o fluido, o bloco e o balde
     * foram registrados.
     */
    public final void linkToForge() {
        if (properties.block != null) setBlock((Block) properties.block.get());
        Item bucket = getBucket();
        if (bucket != null && bucket != Items.AIR) FluidContainerRegistry.registerFluidContainer(
            new net.minecraftforge.fluids.FluidStack(this, FluidType.BUCKET_VOLUME),
            new ItemStack(bucket),
            FluidContainerRegistry.EMPTY_BUCKET);
    }

    @Override
    public FluidType getFluidType() {
        return properties.fluidType.get();
    }

    @Override
    public Fluid getSource() {
        return properties.still.get();
    }

    @Override
    public Fluid getFlowing() {
        return properties.flowing.get();
    }

    @Override
    public Item getBucket() {
        return properties.bucket == null ? Items.AIR : properties.bucket.get();
    }

    protected BlockState createLegacyBlock(FluidState state) {
        if (properties.block == null) return BlockState.of(Blocks.air);
        return ((Block) properties.block.get()).defaultBlockState()
            .setValue(LiquidBlock.LEVEL, state.toBlockLevel());
    }

    @Override
    public final BlockState legacyBlockOf(FluidState state) {
        return createLegacyBlock(state);
    }

    @Override
    public int getTickDelay(World level) {
        return properties.tickRate;
    }

    @Override
    public int getSlopeFindDistance(World level) {
        return properties.slopeFindDistance;
    }

    @Override
    public int getDropOff(World level) {
        return properties.levelDecreasePerBlock;
    }

    @Override
    public boolean canConvertToSource(World level) {
        return false;
    }

    @Override
    public float getExplosionResistance() {
        return properties.explosionResistance;
    }

    // Nome no 1.7.10

    @Override
    public String getLocalizedName(net.minecraftforge.fluids.FluidStack stack) {
        FluidStack modern = FluidStack.of(stack);
        return (modern.isEmpty() ? getFluidType().getDescription() : getFluidType().getDescription(modern)).getString();
    }

    @Override
    public String getUnlocalizedName(net.minecraftforge.fluids.FluidStack stack) {
        FluidStack modern = FluidStack.of(stack);
        return modern.isEmpty() ? getUnlocalizedName() : getFluidType().getDescriptionId(modern);
    }

    @Override
    public String getUnlocalizedName() {
        return getFluidType().getDescriptionId();
    }

    public static class Flowing extends BaseFlowingFluid {

        public Flowing(Properties properties) {
            super(properties);
        }

        @Override
        public boolean isSource(FluidState state) {
            return false;
        }
    }

    public static class Source extends BaseFlowingFluid {

        public Source(Properties properties) {
            super(properties);
        }

        @Override
        public int getAmount(FluidState state) {
            return 8;
        }

        @Override
        public boolean isSource(FluidState state) {
            return true;
        }
    }

    public static class Properties {

        private final Supplier<? extends FluidType> fluidType;
        private final Supplier<? extends Fluid> still;
        private final Supplier<? extends Fluid> flowing;
        private Supplier<? extends Item> bucket;
        private Supplier<? extends LiquidBlock> block;
        private int slopeFindDistance = 4;
        private int levelDecreasePerBlock = 1;
        private float explosionResistance = 1;
        private int tickRate = 5;
        private String name;

        public Properties(Supplier<? extends FluidType> fluidType, Supplier<? extends Fluid> still,
            Supplier<? extends Fluid> flowing) {
            this.fluidType = fluidType;
            this.still = still;
            this.flowing = flowing;
        }

        /**
         * Nome do próximo fluido criado com estas propriedades. O 1.7.10 grava o nome dentro do fluido, no construtor;
         * por isso quem registra chama isto antes de criar a fonte e de novo antes de criar o fluido correndo.
         */
        public Properties registryName(ResourceLocation name) {
            this.name = name.toString();
            return this;
        }

        private String takeName() {
            if (name == null) throw new IllegalStateException("Chame registryName antes de criar cada fluido");
            String taken = name;
            name = null;
            return taken;
        }

        public Properties bucket(Supplier<? extends Item> v) {
            bucket = v;
            return this;
        }

        public Properties block(Supplier<? extends LiquidBlock> v) {
            block = v;
            return this;
        }

        public Properties slopeFindDistance(int v) {
            slopeFindDistance = v;
            return this;
        }

        public Properties levelDecreasePerBlock(int v) {
            levelDecreasePerBlock = v;
            return this;
        }

        public Properties explosionResistance(float v) {
            explosionResistance = v;
            return this;
        }

        public Properties tickRate(int v) {
            tickRate = v;
            return this;
        }
    }
}
