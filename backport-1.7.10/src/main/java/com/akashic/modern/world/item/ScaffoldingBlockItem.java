package com.akashic.modern.world.item;

import net.minecraft.block.Block;

/** Item de andaime. Pode ser posto onde não se sustenta, e cai em seguida. */
public class ScaffoldingBlockItem extends BlockItem {

    public ScaffoldingBlockItem(Block block, ItemProperties properties) {
        super(block, properties);
    }

    @Override
    protected boolean mustSurvive() {
        return false;
    }
}
