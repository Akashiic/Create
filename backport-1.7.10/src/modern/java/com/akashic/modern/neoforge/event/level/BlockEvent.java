package com.akashic.modern.neoforge.event.level;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import org.jetbrains.annotations.Nullable;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.neoforge.common.util.BlockSnapshot;
import com.akashic.modern.neoforged.bus.api.Event;
import com.akashic.modern.neoforged.bus.api.ICancellableEvent;
import com.akashic.modern.world.level.block.state.BlockState;

/** Acontecimento de um bloco. */
public abstract class BlockEvent extends Event {

    private final World level;
    private final BlockPos pos;
    private final BlockState state;

    public BlockEvent(World level, BlockPos pos, BlockState state) {
        this.level = level;
        this.pos = pos;
        this.state = state;
    }

    public World getLevel() {
        return level;
    }

    public BlockPos getPos() {
        return pos;
    }

    public BlockState getState() {
        return state;
    }

    /** Um jogador vai quebrar um bloco. Só no servidor. */
    public static class BreakEvent extends BlockEvent implements ICancellableEvent {

        private final EntityPlayer player;

        public BreakEvent(World level, BlockPos pos, BlockState state, EntityPlayer player) {
            super(level, pos, state);
            this.player = player;
        }

        public EntityPlayer getPlayer() {
            return player;
        }
    }

    /** Alguém colocou um bloco, que já está no mundo. Cancelar o desfaz. Só no servidor. */
    public static class EntityPlaceEvent extends BlockEvent implements ICancellableEvent {

        @Nullable
        private final Entity entity;
        private final BlockSnapshot blockSnapshot;
        private final BlockState placedBlock;
        private final BlockState placedAgainst;

        public EntityPlaceEvent(BlockSnapshot blockSnapshot, BlockState placedAgainst, @Nullable Entity entity) {
            super(blockSnapshot.getLevel(), blockSnapshot.getPos(), placed(blockSnapshot, entity));
            this.entity = entity;
            this.blockSnapshot = blockSnapshot;
            this.placedBlock = getState();
            this.placedAgainst = placedAgainst;
        }

        /** Quem não é jogador registra o bloco novo; o jogador registra o antigo. */
        private static BlockState placed(BlockSnapshot snapshot, @Nullable Entity entity) {
            return entity instanceof EntityPlayer ? snapshot.getCurrentState() : snapshot.getState();
        }

        /** @return {@code null} se foi uma máquina */
        @Nullable
        public Entity getEntity() {
            return entity;
        }

        public BlockSnapshot getBlockSnapshot() {
            return blockSnapshot;
        }

        public BlockState getPlacedBlock() {
            return placedBlock;
        }

        public BlockState getPlacedAgainst() {
            return placedAgainst;
        }
    }

    /** Uma só ação colocou vários blocos, como uma porta. A posição do evento é a do primeiro. */
    public static class EntityMultiPlaceEvent extends EntityPlaceEvent {

        private final List<BlockSnapshot> blockSnapshots;

        public EntityMultiPlaceEvent(List<BlockSnapshot> blockSnapshots, BlockState placedAgainst,
            @Nullable Entity entity) {
            super(blockSnapshots.get(0), placedAgainst, entity);
            this.blockSnapshots = List.copyOf(blockSnapshots);
        }

        public List<BlockSnapshot> getReplacedBlockSnapshots() {
            return blockSnapshots;
        }
    }
}
