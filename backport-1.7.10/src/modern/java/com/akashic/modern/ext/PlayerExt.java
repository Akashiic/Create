package com.akashic.modern.ext;

import net.minecraft.stats.StatBase;
import net.minecraft.world.World;
import com.akashic.modern.world.level.GameType;
import java.util.OptionalInt;
import java.util.function.Consumer;

import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.entity.player.PlayerCapabilities;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.play.server.S0BPacketAnimation;
import net.minecraft.stats.StatBase;
import net.minecraft.util.FoodStats;
import net.minecraft.world.WorldServer;

import com.akashic.modern.world.CommandPermissions;
import com.akashic.modern.server.level.ServerPlayerGameMode;
import com.akashic.modern.server.level.PlayerTeleporter;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.server.level.PlayerTeleporter;
import com.akashic.modern.server.level.ServerPlayerGameMode;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.InteractionResult;
import com.akashic.modern.world.MenuProvider;
import com.akashic.modern.world.PlayerActions;
import com.akashic.modern.world.entity.HumanoidArm;
import com.akashic.modern.world.item.Hands;
import com.akashic.modern.world.item.ItemCooldowns;
import com.akashic.modern.world.item.ItemStacks;
import com.akashic.modern.world.item.ProjectileWeapon;
import com.akashic.modern.world.phys.AABB;

/** Métodos do jogo moderno acrescentados a {@link EntityPlayer}. Pilhas vazias são {@link ItemStacks#EMPTY}. */
public interface PlayerExt extends LivingEntityExt {

    private EntityPlayer player() {
        return (EntityPlayer) this;
    }

    /** Se é o jogador desta instalação. No servidor a classe do cliente nem chega a ser procurada. */
    default boolean isLocalPlayer() {
        return player().worldObj.isRemote && player() instanceof EntityPlayerSP;
    }

    default ItemStack getItemInHand(InteractionHand hand) {
        return hand == InteractionHand.MAIN_HAND ? getMainHandItem() : getOffhandItem();
    }

    default ItemStack getMainHandItem() {
        return ItemStacks.wrap(Hands.get().getMainHand(player()));
    }

    default ItemStack getOffhandItem() {
        return ItemStacks.wrap(Hands.get().getOffhand(player()));
    }

    default void setItemInHand(InteractionHand hand, ItemStack stack) {
        ItemStack raw = ItemStacks.unwrap(stack);
        if (hand == InteractionHand.MAIN_HAND) player().setCurrentItemOrArmor(0, raw);
        else Hands.get().setOffhand(player(), raw);
    }

    default boolean isCreative() {
        return player().capabilities.isCreativeMode;
    }

    default boolean mayBuild() {
        return player().capabilities.allowEdit;
    }

    default boolean canInteractWithBlock(BlockPos pos, double extra) {
        double reach = blockInteractionRange() + extra;
        double x = Math.max(Math.max(pos.getX() - player().posX, player().posX - pos.getX() - 1), 0);
        double eye = player().boundingBox.minY + player().getEyeHeight();
        double y = Math.max(Math.max(pos.getY() - eye, eye - pos.getY() - 1), 0);
        double z = Math.max(Math.max(pos.getZ() - player().posZ, player().posZ - pos.getZ() - 1), 0);
        return x * x + y * y + z * z < reach * reach;
    }

    default InventoryPlayer getInventory() {
        return player().inventory;
    }

    default PlayerCapabilities getAbilities() {
        return player().capabilities;
    }

    default void onUpdateAbilities() {
        player().sendPlayerAbilities();
    }

    default Container containerMenu() {
        return player().openContainer;
    }

    default void closeContainer() {
        player().closeScreen();
    }

    /** Mensagem no chat ou, com {@code actionBar}, acima da barra de itens. */
    default void displayClientMessage(Component message, boolean actionBar) {
        PlayerActions.get().displayClientMessage(player(), message, actionBar);
    }

    default void sendSystemMessage(Component message) {
        displayClientMessage(message, false);
    }

    default OptionalInt openMenu(MenuProvider provider) {
        return openMenu(provider, buf -> {});
    }

    default OptionalInt openMenu(MenuProvider provider, BlockPos pos) {
        return openMenu(provider, buf -> buf.writeBlockPos(pos));
    }

    default OptionalInt openMenu(MenuProvider provider, Consumer<RegistryFriendlyByteBuf> extra) {
        if (!(player() instanceof EntityPlayerMP server)) return OptionalInt.empty();
        return PlayerActions.get()
            .openMenu(server, provider, extra);
    }

    /** @param stat {@code null} para o que o 1.7.10 não conta */
    default void awardStat(StatBase stat) {
        if (stat != null) ((EntityPlayer) this).addStat(stat, 1);
    }

    default ItemCooldowns getCooldowns() {
        return ItemCooldowns.of(player());
    }

    default HumanoidArm getMainArm() {
        return HumanoidArm.RIGHT;
    }

    default void swing(InteractionHand hand) {
        swing(hand, false);
    }

    default void swing(InteractionHand hand, boolean includeSelf) {
        if (hand == InteractionHand.MAIN_HAND) {
            player().swingItem();
            if (includeSelf && player() instanceof EntityPlayerMP server)
                server.playerNetServerHandler.sendPacket(new S0BPacketAnimation(server, 0));
        } else Hands.get().swingOffhand(player());
    }

    default void startUsingItem(InteractionHand hand) {
        ItemStack stack = getItemInHand(hand);
        if (!stack.isEmpty()) player().setItemInUse(stack, stack.getMaxItemUseDuration());
    }

    default void stopUsingItem() {
        player().clearItemInUse();
    }

    default ItemStack getUseItem() {
        return ItemStacks.wrap(player().getItemInUse());
    }

    default int getUseItemRemainingTicks() {
        return player().getItemInUseCount();
    }

    default EntityItem drop(ItemStack stack, boolean includeName) {
        return stack.isEmpty() ? null : player().dropPlayerItemWithRandomChoice(stack, includeName);
    }

    default EntityItem drop(ItemStack stack, boolean scatter, boolean includeName) {
        return stack.isEmpty() ? null : player().func_146097_a(stack, scatter, includeName);
    }

    default void causeFoodExhaustion(float amount) {
        player().addExhaustion(amount);
    }

    default void giveExperiencePoints(int amount) {
        player().addExperience(amount);
    }

    default boolean addItem(ItemStack stack) {
        return player().inventory.addItemStackToInventory(stack);
    }

    /** Até onde a mão alcança um bloco. */
    default double blockInteractionRange() {
        return PlayerActions.get().blockReach(player());
    }

    default boolean mayUseItemAt(BlockPos pos, com.akashic.modern.core.Direction side, ItemStack stack) {
        return player().canPlayerEdit(pos.getX(), pos.getY(), pos.getZ(), side.get3DDataValue(), ItemStacks.unwrap(stack));
    }

    default boolean isWithinBlockInteractionRange(BlockPos pos, double extra) {
        return canInteractWithBlock(pos, extra);
    }

    default WorldServer serverLevel() {
        return (WorldServer) player().worldObj;
    }

    /** Só no servidor. Muda de mundo se for preciso. */
    default void moveAndSync(WorldServer level, double x, double y, double z, float yaw, float pitch) {
        PlayerTeleporter.teleport((EntityPlayerMP) player(), level, x, y, z, yaw, pitch);
    }

    /** Só no servidor. */
    default ServerPlayerGameMode gameMode() {
        return new ServerPlayerGameMode((EntityPlayerMP) player());
    }

    /** O método do 1.7.10 que muda isto só existe no cliente, então a mudança passa pelos dados salvos. */
    default void setFlyingSpeed(float speed) {
        NBTTagCompound tag = new NBTTagCompound();
        player().capabilities.writeCapabilitiesToNBT(tag);
        tag.getCompoundTag("abilities")
            .setFloat("flySpeed", speed);
        player().capabilities.readCapabilitiesFromNBT(tag);
    }

    /** Munição que a arma usaria agora. No criativo, sem munição nenhuma, é uma flecha. */
    default ItemStack getProjectile(ItemStack weapon) {
        if (!(weapon.getItem() instanceof ProjectileWeapon w)) return ItemStacks.EMPTY;
        for (InteractionHand hand : new InteractionHand[] { InteractionHand.OFF_HAND, InteractionHand.MAIN_HAND }) {
            ItemStack held = getItemInHand(hand);
            if (w.getSupportedHeldProjectiles()
                .test(held)) return held;
        }
        for (ItemStack stack : player().inventory.mainInventory) if (stack != null && w.getAllSupportedProjectiles()
            .test(stack)) return stack;
        return isCreative() ? new ItemStack(net.minecraft.init.Items.arrow) : ItemStacks.EMPTY;
    }

    default boolean hasPermissions(int level) {
        return CommandPermissions.has((EntityPlayer) this, level);
    }

    /** Operador no criativo, o único que pode mexer em blocos de comando. */
    default boolean canUseGameMasterBlocks() {
        return isCreative() && hasPermissions(2);
    }

    default boolean canInteractWithEntity(Entity entity, double extra) {
        return entity.isEntityAlive() && canInteractWithEntity(AABB.of(entity.boundingBox), extra);
    }

    default boolean canInteractWithEntity(AABB box, double extra) {
        double reach = entityInteractionRange() + extra;
        return box.distanceToSqr(((EntityPlayer) this).getEyePosition()) < reach * reach;
    }

    /** Alcance para bater e interagir com criaturas: 3 blocos, e 5 no criativo. */
    default double entityInteractionRange() {
        return isCreative() ? 5 : 3;
    }

    default FoodStats getFoodData() {
        return ((EntityPlayer) this).getFoodStats();
    }

    default void attack(Entity target) {
        ((EntityPlayer) this).attackTargetEntityWithCurrentItem(target);
    }

    default InteractionResult interactOn(Entity target, InteractionHand hand) {
        return ((EntityPlayer) this).interactWith(target) ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }

    /** O 1.7.10 não tem espera entre ataques: todo golpe sai com a força inteira. */
    default float getAttackStrengthScale(float partialTicks) {
        return 1;
    }

    default float getCurrentItemAttackStrengthDelay() {
        return 1;
    }

    default void resetAttackStrengthTicker() {}

    /** Se o modo de jogo proíbe este jogador de quebrar o bloco. */
    default boolean blockActionRestricted(World level, BlockPos pos, GameType mode) {
        return switch (mode) {
            case SPECTATOR -> true;
            case ADVENTURE -> !mayBuild()
                && !((EntityPlayer) this).isCurrentToolAdventureModeExempt(pos.getX(), pos.getY(), pos.getZ());
            default -> false;
        };
    }

    /** Soma um à estatística, se o 1.7.10 tiver uma igual. */
    default void awardStat(StatBase stat) {
        if (stat != null) ((EntityPlayer) this).addStat(stat, 1);
    }
}
