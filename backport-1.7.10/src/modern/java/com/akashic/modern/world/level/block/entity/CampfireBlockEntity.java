package com.akashic.modern.world.level.block.entity;

import java.util.Arrays;
import java.util.Optional;
import java.util.Random;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.core.NonNullList;
import com.akashic.modern.core.particles.ParticleTypes;
import com.akashic.modern.world.ContainerHelper;
import com.akashic.modern.world.Containers;
import com.akashic.modern.world.item.ItemStacks;
import com.akashic.modern.world.item.crafting.CampfireCookingRecipe;
import com.akashic.modern.world.item.crafting.RecipeHolder;
import com.akashic.modern.world.item.crafting.RecipeType;
import com.akashic.modern.world.item.crafting.SingleRecipeInput;
import com.akashic.modern.world.level.block.CampfireBlock;
import com.akashic.modern.world.level.block.state.BlockState;

/** O que assa na fogueira: até quatro comidas, cada uma no seu tempo. Pronta, a comida pula para fora. */
public class CampfireBlockEntity extends ModernBlockEntity {

    private static final int PLACES = 4;
    /** Apagada, a comida perde o que assou, a dois tiques por tique. */
    private static final int COOLING = 2;

    private final NonNullList<ItemStack> items = NonNullList.withSize(PLACES, ItemStacks.EMPTY);
    private final int[] progress = new int[PLACES];
    private final int[] needed = new int[PLACES];

    public CampfireBlockEntity(BlockPos pos, BlockState state) {
        super(BlockEntityType.CAMPFIRE, pos, state);
    }

    public static void serverTick(World level, BlockPos pos, BlockState state, CampfireBlockEntity be) {
        if (state.getValue(CampfireBlock.LIT)) be.cook(level, pos);
        else be.cool();
    }

    private void cook(World level, BlockPos pos) {
        boolean cooked = false;
        for (int i = 0; i < PLACES; i++) {
            ItemStack stack = items.get(i);
            if (stack.isEmpty()) continue;
            cooked = true;
            if (++progress[i] < needed[i]) continue;
            // Se a receita sumiu enquanto assava, volta a própria comida.
            ItemStack result = recipe(stack).map(
                r -> r.value()
                    .assemble(new SingleRecipeInput(stack)))
                .orElse(stack);
            items.set(i, ItemStacks.EMPTY);
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), result);
            level.sendBlockUpdated(pos, getBlockState(), getBlockState(), 3);
        }
        if (cooked) setChanged();
    }

    private void cool() {
        boolean cooled = false;
        for (int i = 0; i < PLACES; i++) {
            if (progress[i] <= 0) continue;
            cooled = true;
            progress[i] = Math.max(0, Math.min(progress[i] - COOLING, needed[i]));
        }
        if (cooled) setChanged();
    }

    public static void particleTick(World level, BlockPos pos, BlockState state, CampfireBlockEntity be) {
        if (!state.getValue(CampfireBlock.LIT)) return;
        Random random = level.rand;
        if (random.nextFloat() < 0.11F) for (int i = random.nextInt(2) + 2; i > 0; i--)
            CampfireBlock.makeParticles(level, pos, state.getValue(CampfireBlock.SIGNAL_FIRE), false);
        int facing = state.getValue(CampfireBlock.FACING)
            .get2DDataValue();
        for (int i = 0; i < PLACES; i++) {
            if (be.items.get(i)
                .isEmpty() || random.nextFloat() >= 0.2F) continue;
            Direction toward = Direction.from2DDataValue(Math.floorMod(i + facing, 4));
            Direction side = toward.getClockWise();
            double x = pos.getX() + 0.5 - 0.3125 * (toward.getStepX() - side.getStepX());
            double z = pos.getZ() + 0.5 - 0.3125 * (toward.getStepZ() - side.getStepZ());
            for (int n = 0; n < 4; n++) level.addParticle(ParticleTypes.SMOKE, x, pos.getY() + 0.5, z, 0, 5.0E-4, 0);
        }
    }

    public NonNullList<ItemStack> getItems() {
        return items;
    }

    private Optional<RecipeHolder<CampfireCookingRecipe>> recipe(ItemStack stack) {
        return level.getRecipeManager()
            .getRecipeFor(RecipeType.CAMPFIRE_COOKING, new SingleRecipeInput(stack), level);
    }

    /** A receita de {@code stack}, se houver uma e couber mais comida. */
    public Optional<RecipeHolder<CampfireCookingRecipe>> getCookableRecipe(ItemStack stack) {
        return items.stream()
            .noneMatch(ItemStack::isEmpty) ? Optional.empty() : recipe(stack);
    }

    /**
     * Tira uma comida de {@code stack} e a põe no fogo.
     *
     * @param entity quem a pôs, ou {@code null}
     * @param time   quantos tiques ela leva para assar
     */
    public boolean placeFood(EntityLivingBase entity, ItemStack stack, int time) {
        for (int i = 0; i < PLACES; i++) {
            if (!items.get(i)
                .isEmpty()) continue;
            needed[i] = time;
            progress[i] = 0;
            items.set(i, stack.copyWithCount(1));
            stack.consume(1, entity);
            markUpdated();
            return true;
        }
        return false;
    }

    public void clearContent() {
        items.replaceAll(stack -> ItemStacks.EMPTY);
    }

    /** O fogo apagou. */
    public void dowse() {
        if (level != null) markUpdated();
    }

    private void markUpdated() {
        setChanged();
        level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
    }

    @Override
    protected void loadAdditional(NBTTagCompound tag) {
        super.loadAdditional(tag);
        clearContent();
        ContainerHelper.loadAllItems(tag, items);
        read(tag, "CookingTimes", progress);
        read(tag, "CookingTotalTimes", needed);
    }

    private static void read(NBTTagCompound tag, String key, int[] times) {
        int[] saved = tag.getIntArray(key);
        Arrays.fill(times, 0);
        System.arraycopy(saved, 0, times, 0, Math.min(saved.length, times.length));
    }

    @Override
    protected void saveAdditional(NBTTagCompound tag) {
        super.saveAdditional(tag);
        ContainerHelper.saveAllItems(tag, items, true);
        tag.setIntArray("CookingTimes", progress.clone());
        tag.setIntArray("CookingTotalTimes", needed.clone());
    }

    @Override
    public NBTTagCompound getUpdateTag() {
        NBTTagCompound tag = new NBTTagCompound();
        ContainerHelper.saveAllItems(tag, items, true);
        return tag;
    }

    @Override
    protected boolean sendsUpdates() {
        return true;
    }
}
