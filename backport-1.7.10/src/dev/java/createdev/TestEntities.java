package createdev;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;

import com.akashic.modern.core.Registry;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.network.syncher.EntityDataAccessor;
import com.akashic.modern.network.syncher.EntityDataSerializers;
import com.akashic.modern.network.syncher.SynchedEntityData;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.InteractionResult;
import com.akashic.modern.world.entity.EntityType;
import com.akashic.modern.world.entity.EquipmentSlot;
import com.akashic.modern.world.entity.MobCategory;
import com.akashic.modern.world.entity.ModernEntity;
import com.akashic.modern.world.entity.ModernLivingEntity;
import com.akashic.modern.world.entity.HumanoidArm;
import com.akashic.modern.world.level.material.PushReaction;
import com.akashic.modern.world.phys.Vec3;

/** Entidades de prova escritas como as do Create, só com o construtor moderno. */
final class TestEntities {

    static final EntityType<Bench> BENCH = EntityType.Builder.<Bench>of(Bench::new, MobCategory.MISC)
        .sized(3, 0.5F)
        .passengerAttachments(new Vec3(-1, 0.5, 0), new Vec3(0, 0.5, 0), new Vec3(1, 0.5, 0))
        .clientTrackingRange(10)
        .updateInterval(1)
        .build("bench");

    static final EntityType<Beast> BEAST = EntityType.Builder.<Beast>of(Beast::new, MobCategory.MISC)
        .sized(0.9F, 0.9F)
        .clientTrackingRange(10)
        .build("beast");

    private TestEntities() {}

    static void register() {
        Registry.register(BuiltInRegistries.ENTITY_TYPE, new ResourceLocation("createdev", "bench"), BENCH);
        Registry.register(BuiltInRegistries.ENTITY_TYPE, new ResourceLocation("createdev", "beast"), BEAST);
        BEAST.setDefaultAttributes(
            com.akashic.modern.ext.LivingEntityExt.createLivingAttributes()
                .build());
    }

    /** Banco de três lugares que anda sozinho quando alguém muda a velocidade dele. */
    static final class Bench extends ModernEntity {

        static final EntityDataAccessor<Integer> COLOR = SynchedEntityData
            .defineId(Bench.class, EntityDataSerializers.INT);

        final List<String> calls = new ArrayList<>();

        Bench(EntityType<?> type, World level) {
            super(type, level);
        }

        @Override
        protected void defineSynchedData(SynchedEntityData.Builder builder) {
            builder.define(COLOR, 7);
        }

        @Override
        public void tick() {
            super.tick();
            if (!worldObj.isRemote) setPos(position().add(getDeltaMovement()));
        }

        @Override
        protected boolean canAddPassenger(Entity rider) {
            return getPassengers().size() < 3;
        }

        @Override
        public boolean isPickable() {
            return true;
        }

        @Override
        public InteractionResult interact(EntityPlayer player, InteractionHand hand) {
            // Como os veículos do jogo, espera o servidor.
            if (worldObj.isRemote) return InteractionResult.SUCCESS;
            return player.startRiding(this) ? InteractionResult.SUCCESS : InteractionResult.PASS;
        }

        @Override
        public boolean isSolidForOthers() {
            return true;
        }

        @Override
        public PushReaction getPistonPushReaction() {
            return PushReaction.IGNORE;
        }

        @Override
        public boolean ignoreExplosion(Explosion explosion) {
            return true;
        }

        @Override
        public void onAddedToLevel() {
            calls.add("entrou");
        }

        @Override
        public void onRemovedFromLevel() {
            calls.add("saiu");
        }

        @Override
        public void onClientRemoval() {
            calls.add("servidor tirou");
        }

        @Override
        protected void addAdditionalSaveData(NBTTagCompound tag) {
            tag.setInteger("Color", entityData.get(COLOR));
        }

        @Override
        protected void readAdditionalSaveData(NBTTagCompound tag) {
            entityData.set(COLOR, tag.getInteger("Color"));
        }
    }

    static final class Beast extends ModernLivingEntity {

        Beast(EntityType<? extends ModernLivingEntity> type, World level) {
            super(type, level);
        }

        @Override
        public ItemStack getItemBySlot(EquipmentSlot slot) {
            return com.akashic.modern.world.item.ItemStacks.EMPTY;
        }

        @Override
        public void setItemSlot(EquipmentSlot slot, ItemStack stack) {}

        @Override
        public HumanoidArm getMainArm() {
            return HumanoidArm.RIGHT;
        }
    }
}
