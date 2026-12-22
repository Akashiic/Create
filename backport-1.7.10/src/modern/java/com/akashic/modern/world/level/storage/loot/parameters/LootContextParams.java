package com.akashic.modern.world.level.storage.loot.parameters;

import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;

import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.phys.Vec3;

public final class LootContextParams {

    public static final LootContextParam<Entity> THIS_ENTITY = new LootContextParam<>("this_entity");
    public static final LootContextParam<Vec3> ORIGIN = new LootContextParam<>("origin");
    public static final LootContextParam<BlockState> BLOCK_STATE = new LootContextParam<>("block_state");
    public static final LootContextParam<TileEntity> BLOCK_ENTITY = new LootContextParam<>("block_entity");
    public static final LootContextParam<ItemStack> TOOL = new LootContextParam<>("tool");
    public static final LootContextParam<Float> EXPLOSION_RADIUS = new LootContextParam<>("explosion_radius");

    private LootContextParams() {}
}
