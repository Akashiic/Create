package net.createmod.catnip.levelWrappers;

import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.levelgen.structure.BoundingBox;

/** No original também é um mundo, mas no 1.7.10 mundo é uma classe, que uma interface não pode estender. */
public interface SchematicLevelAccessor {

    Set<BlockPos> getAllPositions();

    List<Entity> getEntityList();

    Map<BlockPos, BlockState> getBlockMap();

    BoundingBox getBounds();

    void setBounds(BoundingBox bounds);

    Iterable<TileEntity> getBlockEntities();

    Iterable<TileEntity> getRenderedBlockEntities();
}
