package com.akashic.modern.ext;

import net.minecraft.block.Block;
import net.minecraft.item.Item;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Holder;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.network.chat.MutableComponent;
import com.akashic.modern.resources.ResourceKey;
import com.akashic.modern.world.item.Items;
import com.akashic.modern.world.item.BlockItems;
import com.akashic.modern.world.level.ItemLike;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.VanillaStates;
import net.minecraft.block.material.MapColor;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.item.ItemStacks;
import com.akashic.modern.world.item.context.BlockPlaceContext;
import com.akashic.modern.world.level.block.SoundType;
import com.akashic.modern.world.phys.HitResult;
import com.akashic.modern.world.phys.Vec3;

/** Métodos do jogo moderno acrescentados a {@link Block}. */
public interface BlockExt extends ItemLike {

    default BlockState defaultBlockState() {
        return VanillaStates.defaultState((Block) this);
    }

    @Override
    /** O item do bloco, ou {@link Items#AIR} se ele não tem um. */
    default Item asItem() {
        Item item = BlockItems.get((Block) this);
        return item == null ? Items.AIR : item;
    }

    default String getDescriptionId() {
        return ((Block) this).getUnlocalizedName() + ".name";
    }

    default MutableComponent getName() {
        return Component.translatable(getDescriptionId());
    }

    default Holder<Block> builtInRegistryHolder() {
        return BuiltInRegistries.BLOCK.wrapAsHolder((Block) this);
    }

    default float getExplosionResistance() {
        return ((Block) this).getExplosionResistance(null);
    }

    default float defaultDestroyTime() {
        return ((Block) this).getBlockHardness(null, 0, 0, 0);
    }

    default float getFriction() {
        return ((Block) this).slipperiness;
    }

    default MapColor defaultMapColor() {
        return ((Block) this).getMapColor(0);
    }

    default SoundType getSoundType(BlockState state, World level, BlockPos pos, Entity entity) {
        return SoundType.of(((Block) this).stepSound);
    }

    default ItemStack getCloneItemStack(World level, BlockPos pos, BlockState state) {
        return state.getCloneItemStack(null, level, pos, null);
    }

    default ItemStack getCloneItemStack(BlockState state, HitResult target, World level, BlockPos pos,
        EntityPlayer player) {
        return state.getCloneItemStack(target, level, pos, player);
    }

    /** O estado com que o bloco é colocado. O 1.7.10 pede ao bloco só o número. */
    default BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        Vec3 at = context.getClickLocation();
        int meta = context.getItemInHand()
            .getItem()
            .getMetadata(
                context.getItemInHand()
                    .getItemDamage());
        return BlockState.of(
            (Block) this,
            ((Block) this).onBlockPlaced(
                context.getLevel(),
                pos.getX(),
                pos.getY(),
                pos.getZ(),
                context.getClickedFace()
                    .get3DDataValue(),
                (float) (at.x - pos.getX()),
                (float) (at.y - pos.getY()),
                (float) (at.z - pos.getZ()),
                meta));
    }

    default void setPlacedBy(World level, BlockPos pos, BlockState state, EntityLivingBase placer, ItemStack stack) {
        if (placer != null) ((Block) this)
            .onBlockPlacedBy(level, pos.getX(), pos.getY(), pos.getZ(), placer, ItemStacks.unwrap(stack));
    }

    default void fallOn(World level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
        ((Block) this).onFallenUpon(level, pos.getX(), pos.getY(), pos.getZ(), entity, fallDistance);
        entity.causeFallDamage(fallDistance, 1, DamageSource.fall);
    }

    /** Depois que o bloco saiu do mundo pelas mãos de um jogador. */
    default void destroy(World level, BlockPos pos, BlockState state) {
        ((Block) this).onBlockDestroyedByPlayer(level, pos.getX(), pos.getY(), pos.getZ(), state.getMeta());
    }

    /** Solta experiência em {@code pos}, se o mundo deixa blocos soltarem coisas. */
    default void popExperience(WorldServer level, BlockPos pos, int amount) {
        if (level.getGameRules().getGameRuleBooleanValue("doTileDrops"))
            ((Block) this).dropXpOnBlockBreak(level, pos.getX(), pos.getY(), pos.getZ(), amount);
    }
}
