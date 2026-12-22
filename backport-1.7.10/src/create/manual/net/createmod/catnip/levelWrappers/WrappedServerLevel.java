package net.createmod.catnip.levelWrappers;

import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fluids.Fluid;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.ticks.TickPriority;

/**
 * Cópia passiva de um mundo do servidor. Não é um {@link WorldServer} porque no 1.7.10 criar um deles toma o lugar da
 * dimensão verdadeira.
 */
public class WrappedServerLevel extends WrappedLevel {

    protected WorldServer level;

    public WrappedServerLevel(World level) {
        super(level);
        this.level = (WorldServer) level;
    }

    @Override
    public WorldServer getLevel() {
        return level;
    }

    @Override
    public float getCelestialAngleRadians(float partialTicks) {
        return 0;
    }

    @Override
    public void scheduleTick(BlockPos pos, Block block, int delay) {}

    @Override
    public void scheduleTick(BlockPos pos, Fluid fluid, int delay) {}

    @Override
    public void scheduleTick(BlockPos pos, Block block, int delay, TickPriority priority) {}

    @Override
    public void scheduleTick(BlockPos pos, Fluid fluid, int delay, TickPriority priority) {}

    @Override
    public int getUniqueDataId(String key) {
        return 0;
    }
}
