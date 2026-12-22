package com.akashic.modern.world.entity;

import java.io.Serializable;
import java.lang.invoke.SerializedLambda;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityBlaze;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntitySnowman;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import com.akashic.modern.world.item.component.CustomData;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Holder;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.tags.TagKey;
import com.akashic.modern.tags.TagManager;
import com.akashic.modern.util.Mth;
import com.akashic.modern.world.entity.ai.attributes.AttributeSupplier;
import com.akashic.modern.world.item.component.CustomData;
import com.akashic.modern.world.level.entity.EntityTypeTest;
import com.akashic.modern.ext.LivingEntityExt;
import com.akashic.modern.world.entity.ai.attributes.Attributes;
import com.akashic.modern.world.entity.animal.Parrot;
import com.akashic.modern.world.phys.AABB;
import com.akashic.modern.world.phys.Vec3;

/**
 * Tipo de entidade. Os do port são montados pelo {@link Builder} e registrados no FML quando ganham nome; os do 1.7.10
 * vêm de {@link LegacyEntityTypes}. Dá para perguntar o de qualquer entidade com {@link #of}.
 */
public final class EntityType<T extends Entity> implements EntityTypeTest<Entity, T> {

    public static final EntityType<EntityPlayer> PLAYER = LegacyEntityTypes.get("player");
    public static final EntityType<EntityBlaze> BLAZE = LegacyEntityTypes.get("blaze");
    public static final EntityType<EntityZombie> ZOMBIE = LegacyEntityTypes.get("zombie");
    public static final EntityType<EntitySkeleton> SKELETON = LegacyEntityTypes.get("skeleton");
    public static final EntityType<EntityEnderman> ENDERMAN = LegacyEntityTypes.get("enderman");
    public static final EntityType<EntitySnowman> SNOW_GOLEM = LegacyEntityTypes.get("snow_golem");
    public static final EntityType<EntityHorse> SKELETON_HORSE = LegacyEntityTypes.get("skeleton_horse");
    /** O shulker do Et Futurum; sem ele ninguém é deste tipo. */
    public static final EntityType<EntityLivingBase> SHULKER = LegacyEntityTypes.get("shulker");
    public static final EntityType<EntitySheep> SHEEP = LegacyEntityTypes.get("sheep");
    public static final EntityType<EntityCow> COW = LegacyEntityTypes.get("cow");
    public static final EntityType<EntityArrow> ARROW = LegacyEntityTypes.get("arrow");
    /** Só cria algo com o Et Futurum. */
    public static final EntityType<EntityLivingBase> ARMOR_STAND = LegacyEntityTypes.get("armor_stand");
    /** Só existe nas cenas do Ponder, e por isso não é registrado. */
    public static final EntityType<Parrot> PARROT = Builder.<Parrot>of(Parrot::new, MobCategory.CREATURE)
        .sized(0.5F, 0.9F)
        .eyeHeight(0.54F)
        .noSummon()
        .noSave()
        .build("parrot");

    static {
        PARROT.setDefaultAttributes(
            LivingEntityExt.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, 6)
                .add(Attributes.MOVEMENT_SPEED, 0.2)
                .build());
    }

    /** Constrói uma entidade. É serializável para dar para descobrir a classe sem construir nenhuma. */
    @FunctionalInterface
    public interface EntityFactory<T extends Entity> extends Serializable {

        T create(EntityType<T> type, World level);
    }

    private final EntityFactory<T> factory;
    private final Class<? extends Entity> entityClass;
    private final MobCategory category;
    private final boolean serialize;
    private final boolean summon;
    private final boolean fireImmune;
    private final boolean canSpawnFarFromPlayer;
    private final int clientTrackingRange;
    private final int updateInterval;
    private final boolean trackDeltas;
    private EntityDimensions dimensions;
    private AttributeSupplier defaultAttributes;

    EntityType(Class<? extends Entity> entityClass, Builder<T> from, EntityDimensions dimensions) {
        this.entityClass = entityClass;
        this.factory = from.factory;
        this.category = from.category;
        this.serialize = from.serialize;
        this.summon = from.summon;
        this.fireImmune = from.fireImmune;
        this.canSpawnFarFromPlayer = from.canSpawnFarFromPlayer;
        this.clientTrackingRange = from.clientTrackingRange;
        this.updateInterval = from.updateInterval;
        this.trackDeltas = from.trackDeltas;
        this.dimensions = dimensions;
    }

    /**
     * Só carrega esta classe. A tabela do 1.7.10 cria tipos e as constantes daqui saem dela, então esta classe tem de
     * começar a carregar primeiro.
     */
    static void bootstrap() {}

    /** Tipo de uma entidade qualquer, também as do jogo e as de outros mods. */
    @SuppressWarnings("unchecked")
    public static <T extends Entity> EntityType<T> of(T entity) {
        if (entity instanceof TypedEntity typed && typed.modernType() != null)
            return (EntityType<T>) typed.modernType();
        return (EntityType<T>) LegacyEntityTypes.of(entity);
    }

    public static ResourceLocation getKey(EntityType<?> type) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(type);
    }

    /** Aceita o nome moderno e o que o 1.7.10 grava. */
    public static Optional<EntityType<?>> byString(String name) {
        EntityType<?> legacy = LegacyEntityTypes.byLegacyName(name, null);
        return legacy != null ? Optional.of(legacy)
            : BuiltInRegistries.ENTITY_TYPE.getOptional(new ResourceLocation(name));
    }

    /** Tipo da entidade gravada em um NBT. */
    public static Optional<EntityType<?>> by(NBTTagCompound tag) {
        String name = tag.getString("id");
        if (name.isEmpty()) return Optional.empty();
        EntityType<?> legacy = LegacyEntityTypes.byLegacyName(name, tag);
        return legacy != null ? Optional.of(legacy) : byString(name);
    }

    /** Recria a entidade gravada em um NBT, sem quem montava nela e sem pôr no mundo. */
    public static Optional<Entity> create(NBTTagCompound tag, World level) {
        return by(tag).map(type -> {
            Entity entity = type.create(level);
            if (entity != null) entity.load(tag);
            return entity;
        });
    }

    /**
     * Como {@link #create(NBTTagCompound, World)}, com quem montava nela.
     *
     * @param each recebe cada entidade recriada e devolve a que vale, ou {@code null} para desistir dela
     */
    public static Entity loadEntityRecursive(NBTTagCompound tag, World level, Function<Entity, Entity> each) {
        Entity entity = create(tag, level).map(each)
            .orElse(null);
        if (entity == null) return null;
        NBTTagList riders = tag.getTagList("Passengers", 10);
        for (int i = 0; i < riders.tagCount(); i++) {
            Entity rider = loadEntityRecursive(riders.getCompoundTagAt(i), level, each);
            if (rider != null) rider.startRiding(entity, true);
        }
        return entity;
    }

    public static Stream<Entity> loadEntitiesRecursive(List<? extends NBTBase> tags, World level) {
        return tags.stream()
            .map(t -> loadEntityRecursive((NBTTagCompound) t, level, Function.identity()))
            .filter(Objects::nonNull);
    }

    public static void updateCustomEntityTag(World level, EntityPlayer player, Entity entity, CustomData data) {
        updateCustomEntityTag(level, player, entity, data.getUnsafe());
    }

    /** Aplica os dados extras de um item que cria entidade. */
    public static void updateCustomEntityTag(World level, EntityPlayer player, Entity entity, CustomData data) {
        updateCustomEntityTag(level, player, entity, data.copyTag());
    }

    public static void updateCustomEntityTag(World level, EntityPlayer player, Entity entity, NBTTagCompound data) {
        if (level.isRemote || entity == null || data == null || data.hasNoTags()) return;
        if (data.hasKey("id") && by(data).orElse(null) != of(entity)) return;
        NBTTagCompound tag = entity.saveWithoutId(new NBTTagCompound());
        for (Object key : data.func_150296_c()) tag.setTag(
            (String) key,
            data.getTag((String) key)
                .copy());
        java.util.UUID id = entity.getUniqueID();
        tag.setLong("UUIDMost", id.getMostSignificantBits());
        tag.setLong("UUIDLeast", id.getLeastSignificantBits());
        entity.load(tag);
    }

    /** @return uma entidade nova fora do mundo, ou {@code null} se este tipo não puder ser criado aqui */
    public T create(World level) {
        return factory == null ? null : factory.create(this, level);
    }

    /** Cria no meio de um bloco e põe no mundo. */
    public T spawn(World level, BlockPos pos, MobSpawnType reason) {
        return spawn(level, null, null, pos, reason, false, false);
    }

    /**
     * Cria e põe no mundo.
     *
     * @param shouldOffsetY     se deve ficar em cima do que houver no bloco, em vez de na altura da base dele
     * @param shouldOffsetYMore se o bloco de baixo também conta, para o caso de ser mais alto que o normal
     */
    public T spawn(World level, ItemStack stack, EntityPlayer player, BlockPos pos, MobSpawnType reason,
        boolean shouldOffsetY, boolean shouldOffsetYMore) {
        Consumer<T> config = e -> {
            if (stack == null) return;
            if (stack.hasDisplayName() && e instanceof EntityLiving mob) mob.setCustomNameTag(stack.getDisplayName());
            if (stack.hasTagCompound()) updateCustomEntityTag(
                level,
                player,
                e,
                stack.getTagCompound()
                    .getCompoundTag("EntityTag"));
        };
        return spawn(level, config, pos, reason, shouldOffsetY, shouldOffsetYMore);
    }

    public T spawn(World level, Consumer<T> config, BlockPos pos, MobSpawnType reason, boolean shouldOffsetY,
        boolean shouldOffsetYMore) {
        T entity = create(level, config, pos, reason, shouldOffsetY, shouldOffsetYMore);
        if (entity != null) level.addFreshEntity(entity);
        return entity;
    }

    public T create(World level, Consumer<T> config, BlockPos pos, MobSpawnType reason, boolean shouldOffsetY,
        boolean shouldOffsetYMore) {
        T entity = create(level);
        if (entity == null) return null;
        double x = pos.getX() + 0.5;
        double z = pos.getZ() + 0.5;
        double y = pos.getY();
        if (shouldOffsetY) {
            entity.setPos(x, y + 1, z);
            y += 1 + drop(level, pos, shouldOffsetYMore, entity.getBoundingBoxAABB());
        }
        entity.moveTo(
            x,
            y,
            z,
            Mth.wrapDegrees(level.rand.nextFloat() * 360),
            0);
        if (entity instanceof EntityLiving mob) {
            mob.rotationYawHead = mob.rotationYaw;
            mob.renderYawOffset = mob.rotationYaw;
            mob.onSpawnWithEgg(null);
            mob.playLivingSound();
        }
        if (config != null) config.accept(entity);
        return entity;
    }

    /** Quanto uma entidade um bloco acima de {@code pos} desce até encostar em algo; nunca é positivo. */
    private static double drop(World level, BlockPos pos, boolean alsoBelow, AABB entity) {
        AxisAlignedBB column = AxisAlignedBB.getBoundingBox(
            pos.getX(),
            pos.getY() - (alsoBelow ? 1 : 0),
            pos.getZ(),
            pos.getX() + 1,
            pos.getY() + 1,
            pos.getZ() + 1);
        AxisAlignedBB own = entity.toLegacy();
        double fall = alsoBelow ? -2 : -1;
        for (Object solid : level.func_147461_a(column)) fall = ((AxisAlignedBB) solid).calculateYOffset(own, fall);
        return fall;
    }

    public boolean canSerialize() {
        return serialize;
    }

    public boolean canSummon() {
        return summon;
    }

    public boolean fireImmune() {
        return fireImmune;
    }

    public boolean canSpawnFarFromPlayer() {
        return canSpawnFarFromPlayer;
    }

    public MobCategory getCategory() {
        return category;
    }

    public String getDescriptionId() {
        ResourceLocation name = getKey(this);
        return LegacyEntityTypes.translationKey(this)
            .orElseGet(() -> "entity." + name.getResourceDomain() + "." + name.getResourcePath());
    }

    public Component getDescription() {
        return Component.translatable(getDescriptionId());
    }

    /** Nome traduzido, para telas do 1.7.10. */
    public String getLocalizedName() {
        return StatCollector.translateToLocal(getDescriptionId());
    }

    public String toShortString() {
        return getKey(this).getResourcePath();
    }

    public float getWidth() {
        return dimensions.width();
    }

    public float getHeight() {
        return dimensions.height();
    }

    public EntityDimensions getDimensions() {
        return dimensions;
    }

    /** O tamanho das entidades de outros mods só se descobre vendo uma. */
    void learnDimensions(EntityDimensions seen) {
        dimensions = seen;
    }

    public AABB getSpawnAABB(double x, double y, double z) {
        return dimensions.makeBoundingBox(new Vec3(x, y, z));
    }

    /** Distância em chunks até onde os jogadores recebem a entidade. */
    public int clientTrackingRange() {
        return clientTrackingRange;
    }

    /** De quantos em quantos ticks a posição é mandada para os jogadores. */
    public int updateInterval() {
        return updateInterval;
    }

    public boolean trackDeltas() {
        return trackDeltas;
    }

    public boolean is(TagKey<EntityType<?>> tag) {
        return TagManager.contains(tag, this);
    }

    public Holder.Reference<EntityType<?>> builtInRegistryHolder() {
        return (Holder.Reference<EntityType<?>>) BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(this);
    }

    /** Atributos com que cada entidade deste tipo nasce, ou {@code null} se o tipo não declarou. */
    public AttributeSupplier defaultAttributes() {
        return defaultAttributes;
    }

    public void setDefaultAttributes(AttributeSupplier attributes) {
        defaultAttributes = attributes;
    }

    @Override
    @SuppressWarnings("unchecked")
    public T tryCast(Entity entity) {
        return of(entity) == this ? (T) entity : null;
    }

    @Override
    public Class<? extends Entity> getBaseClass() {
        return entityClass;
    }

    boolean isFromPort() {
        return TypedEntity.class.isAssignableFrom(entityClass);
    }

    @Override
    public String toString() {
        return getDescriptionId();
    }

    public static final class Builder<T extends Entity> {

        private final EntityFactory<T> factory;
        private final MobCategory category;
        private final EntityAttachments.Builder attachments = EntityAttachments.builder();
        private boolean serialize = true;
        private boolean summon = true;
        private boolean fireImmune;
        private boolean canSpawnFarFromPlayer;
        private int clientTrackingRange = 5;
        private int updateInterval = 3;
        private boolean trackDeltas = true;
        private EntityDimensions dimensions = EntityDimensions.scalable(0.6F, 1.8F);

        private Builder(EntityFactory<T> factory, MobCategory category) {
            this.factory = factory;
            this.category = category;
            canSpawnFarFromPlayer = category == MobCategory.CREATURE || category == MobCategory.MISC;
        }

        public static <T extends Entity> Builder<T> of(EntityFactory<T> factory, MobCategory category) {
            return new Builder<>(factory, category);
        }

        public static <T extends Entity> Builder<T> createNothing(MobCategory category) {
            return new Builder<>(null, category);
        }

        public Builder<T> sized(float width, float height) {
            dimensions = EntityDimensions.scalable(width, height);
            return this;
        }

        public Builder<T> eyeHeight(float height) {
            dimensions = dimensions.withEyeHeight(height);
            return this;
        }

        public Builder<T> passengerAttachments(float... heights) {
            for (float h : heights) attach(EntityAttachment.PASSENGER, 0, h, 0);
            return this;
        }

        public Builder<T> passengerAttachments(Vec3... points) {
            for (Vec3 p : points) attach(EntityAttachment.PASSENGER, p);
            return this;
        }

        public Builder<T> vehicleAttachment(Vec3 point) {
            return attach(EntityAttachment.VEHICLE, point);
        }

        /** Quanto a entidade sobe em relação ao assento quando monta em algo. */
        public Builder<T> ridingOffset(float offset) {
            return attach(EntityAttachment.VEHICLE, 0, -offset, 0);
        }

        public Builder<T> nameTagOffset(float height) {
            return attach(EntityAttachment.NAME_TAG, 0, height, 0);
        }

        public Builder<T> attach(EntityAttachment kind, float x, float y, float z) {
            return attach(kind, new Vec3(x, y, z));
        }

        public Builder<T> attach(EntityAttachment kind, Vec3 point) {
            attachments.attach(kind, point);
            return this;
        }

        public Builder<T> noSummon() {
            summon = false;
            return this;
        }

        public Builder<T> noSave() {
            serialize = false;
            return this;
        }

        public Builder<T> fireImmune() {
            fireImmune = true;
            return this;
        }

        public Builder<T> canSpawnFarFromPlayer() {
            canSpawnFarFromPlayer = true;
            return this;
        }

        public Builder<T> clientTrackingRange(int chunks) {
            clientTrackingRange = chunks;
            return this;
        }

        public Builder<T> updateInterval(int ticks) {
            updateInterval = ticks;
            return this;
        }

        public Builder<T> setTrackingRange(int chunks) {
            return clientTrackingRange(chunks);
        }

        public Builder<T> setUpdateInterval(int ticks) {
            return updateInterval(ticks);
        }

        public Builder<T> setShouldReceiveVelocityUpdates(boolean value) {
            trackDeltas = value;
            return this;
        }

        public EntityType<T> build(String name) {
            return new EntityType<>(entityClass(factory), this, dimensions.withAttachments(attachments));
        }

        EntityType<T> build(Class<? extends Entity> entityClass) {
            return new EntityType<>(entityClass, this, dimensions.withAttachments(attachments));
        }
    }

    /** Classe que a fábrica constrói, tirada da referência ao construtor. */
    @SuppressWarnings("unchecked")
    private static Class<? extends Entity> entityClass(EntityFactory<?> factory) {
        if (factory == null) return Entity.class;
        try {
            Method replace = factory.getClass()
                .getDeclaredMethod("writeReplace");
            replace.setAccessible(true);
            SerializedLambda lambda = (SerializedLambda) replace.invoke(factory);
            if (!lambda.getImplMethodName()
                .equals("<init>"))
                throw new IllegalArgumentException("A fábrica precisa ser uma referência ao construtor: " + lambda);
            return (Class<? extends Entity>) Class.forName(
                lambda.getImplClass()
                    .replace('/', '.'),
                false,
                factory.getClass()
                    .getClassLoader());
        } catch (ReflectiveOperationException e) {
            throw new IllegalArgumentException("Não deu para descobrir a classe da entidade", e);
        }
    }

    /** O que um ovo de criatura cria, ou {@code null}. */
    public static EntityType<?> ofEgg(ItemStack egg) {
        String name = EntityList.getStringFromID(egg.getItemDamage());
        return name == null ? null
            : byString(name).orElse(null);
    }
}
