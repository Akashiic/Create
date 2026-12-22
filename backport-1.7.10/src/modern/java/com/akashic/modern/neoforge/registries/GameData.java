package com.akashic.modern.neoforge.registries;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import net.minecraft.block.Block;

import com.akashic.modern.core.IdMap;
import com.akashic.modern.world.level.block.ModernBlock;
import com.akashic.modern.world.level.block.state.BlockState;

public final class GameData {

    /**
     * Todos os estados de todos os blocos, na ordem dos números dos blocos neste mundo. A lista só é montada quando alguém
     * pede um número, porque o próprio Create só repassa este objeto.
     */
    private static final IdMap<BlockState> BLOCK_STATES = new IdMap<>() {

        private List<BlockState> states;
        private Map<BlockState, Integer> ids;

        private synchronized List<BlockState> states() {
            if (states != null) return states;
            List<BlockState> all = new ArrayList<>();
            ids = new HashMap<>();
            for (Object each : Block.blockRegistry) {
                Block block = (Block) each;
                if (block instanceof ModernBlock modern) for (BlockState state : modern.getStateDefinition()
                    .getPossibleStates()) add(all, state);
                else for (int meta = 0; meta < 16; meta++) add(all, BlockState.of(block, meta));
            }
            return states = all;
        }

        private void add(List<BlockState> all, BlockState state) {
            if (ids.putIfAbsent(state, all.size()) == null) all.add(state);
        }

        @Override
        public int getId(BlockState state) {
            states();
            return ids.getOrDefault(state, DEFAULT);
        }

        @Override
        public BlockState byId(int id) {
            return id >= 0 && id < size() ? states().get(id) : null;
        }

        @Override
        public int size() {
            return states().size();
        }

        @Override
        public Iterator<BlockState> iterator() {
            return states().iterator();
        }
    };

    private GameData() {}

    public static IdMap<BlockState> getBlockStateIDMap() {
        return BLOCK_STATES;
    }
}
