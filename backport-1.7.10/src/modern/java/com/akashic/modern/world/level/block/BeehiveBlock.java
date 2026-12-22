package com.akashic.modern.world.level.block;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.block.entity.BeehiveBlockEntity;
import com.akashic.modern.world.level.block.entity.BeehiveBlockEntity.BeeReleaseStatus;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.IntegerProperty;

/**
 * Colmeia e ninho de abelha do Et Futurum. O metadata deles só diz se o mel transbordou, então {@link #HONEY_LEVEL} lê 5
 * ou 0; o nível exato está no bloco de entidade.
 */
public interface BeehiveBlock {

    IntegerProperty HONEY_LEVEL = BlockStateProperties.LEVEL_HONEY;

    /** Metadatas a partir deste têm o desenho com mel; os de antes são os mesmos sem ele. */
    int WITH_HONEY = 6;

    /**
     * Acerta o mel do bloco de entidade com o estado que vai entrar no lugar. Sem isso ele ainda diria que há mel, e o Et
     * Futurum encheria a colmeia de volta.
     */
    static void beforePlacing(World level, BlockPos pos, BlockState state) {
        if (!(state.getBlock() instanceof BeehiveBlock)) return;
        BlockState now = level.getBlockState(pos);
        if (now.getBlock() != state.getBlock() || now.getValue(HONEY_LEVEL)
            .equals(state.getValue(HONEY_LEVEL))) return;
        if (level.getBlockEntity(pos) instanceof BeehiveBlockEntity bees) bees.setHoneyLevel(state.getValue(HONEY_LEVEL));
    }

    default void releaseBeesAndResetHoneyLevel(World level, BlockState state, BlockPos pos, EntityPlayer player,
        BeeReleaseStatus status) {
        TileEntity hive = level.getBlockEntity(pos);
        if (!(hive instanceof BeehiveBlockEntity bees)) return;
        bees.setHoneyLevel(0);
        hive.markDirty();
        if (state.getMeta() >= WITH_HONEY)
            level.setBlockMetadataWithNotify(pos.getX(), pos.getY(), pos.getZ(), state.getMeta() - WITH_HONEY, 2);
        release(hive, player, status);
    }

    /** Solta as abelhas pelo método do Et Futurum, que também decide de quem elas ficam com raiva. */
    private static void release(TileEntity hive, EntityPlayer player, BeeReleaseStatus status) {
        for (Method method : hive.getClass()
            .getMethods()) {
            if (!method.getName()
                .equals("angerBees")) continue;
            try {
                Object[] values = method.getParameterTypes()[1].getEnumConstants();
                method.invoke(hive, player, values[status.ordinal()]);
            } catch (IllegalAccessException | InvocationTargetException e) {
                throw new IllegalStateException("A colmeia do Et Futurum não soltou as abelhas", e);
            }
            return;
        }
    }
}
