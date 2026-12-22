package com.akashic.modern.world.entity;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.tags.TagKey;
import com.akashic.modern.tags.TagManager;
import com.akashic.modern.world.phys.Vec3;

/**
 * Tipos das entidades que não são do port. As do jogo e do Et Futurum ganham o nome moderno pela tabela
 * {@code flattening/entities.txt}; as de outros mods entram quando alguém pergunta por elas.
 */
final class LegacyEntityTypes {

    /** Separa os tipos modernos que no 1.7.10 são a mesma classe com um campo diferente. */
    private record Variant(Predicate<Entity> is, Predicate<NBTTagCompound> saved, Consumer<Entity> make) {}

    /** Uma linha da tabela já montada. */
    private record Known(String name, EntityType<?> type, List<String> legacy, Variant variant) {}

    private static final Map<String, Variant> VARIANTS = new HashMap<>();

    private static final Map<String, Known> BY_NAME = new LinkedHashMap<>();
    /** Tipos que usam cada nome do 1.7.10, com as variantes antes do tipo comum. */
    private static final Map<String, List<Known>> BY_LEGACY = new HashMap<>();
    /** Nome no EntityList e tipo de cada entidade de outro mod já vista. */
    private static final Map<String, EntityType<?>> FOREIGN = new HashMap<>();
    /** Tipos de outros mods de que já se viu uma entidade, e portanto se sabe o tamanho. */
    private static final Set<EntityType<?>> FOREIGN_SEEN = Collections.newSetFromMap(new IdentityHashMap<>());
    private static final Map<EntityType<?>, String> LEGACY_NAMES = new IdentityHashMap<>();

    static {
        VARIANTS.put(
            "wither_skeleton",
            new Variant(
                e -> e instanceof EntitySkeleton s && s.getSkeletonType() == 1,
                tag -> tag.getByte("SkeletonType") == 1,
                e -> ((EntitySkeleton) e).setSkeletonType(1)));
        VARIANTS.put(
            "zombie_villager",
            new Variant(
                e -> e instanceof EntityZombie z && z.isVillager(),
                tag -> tag.getBoolean("IsVillager"),
                e -> ((EntityZombie) e).setVillager(true)));
        VARIANTS.put(
            "cat",
            new Variant(
                e -> e instanceof EntityOcelot o && o.isTamed(),
                tag -> !tag.getString("OwnerUUID")
                    .isEmpty() || !tag.getString("Owner")
                        .isEmpty(),
                e -> ((EntityOcelot) e).setTamed(true)));
        horse("donkey", 1);
        horse("mule", 2);
        horse("zombie_horse", 3);
        horse("skeleton_horse", 4);
        read();
    }

    private LegacyEntityTypes() {}

    private static void horse(String name, int kind) {
        VARIANTS.put(
            name,
            new Variant(
                e -> e instanceof EntityHorse h && h.getHorseType() == kind,
                tag -> tag.getInteger("Type") == kind,
                e -> ((EntityHorse) e).setHorseType(kind)));
    }

    private static void read() {
        try (BufferedReader in = new BufferedReader(
            new InputStreamReader(
                LegacyEntityTypes.class.getResourceAsStream("/flattening/entities.txt"),
                StandardCharsets.UTF_8))) {
            for (String line; (line = in.readLine()) != null;) if (!line.isBlank() && line.charAt(0) != '#') parse(line);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static void parse(String line) {
        String[] parts = line.split(" ");
        String name = parts[0];
        List<String> legacy = parts[1].equals("-") ? List.of() : List.of(parts[1].split(","));
        Variant variant = VARIANTS.get(name);
        EntityType.Builder<Entity> builder = EntityType.Builder
            .<Entity>of((type, level) -> construct(legacy, variant, level), MobCategory.byName(parts[2]))
            .sized(Float.parseFloat(parts[3]), Float.parseFloat(parts[4]));
        List<String> tags = new ArrayList<>();
        for (int i = 5; i < parts.length; i++) {
            String extra = parts[i];
            String value = extra.substring(extra.indexOf('=') + 1);
            if (extra.startsWith("#")) tags.add(extra.substring(1));
            else switch (extra.substring(0, Math.max(extra.length() - value.length() - 1, 0))) {
                case "eye" -> builder.eyeHeight(Float.parseFloat(value));
                case "" -> builder.fireImmune();
                case "p" -> builder.attach(EntityAttachment.PASSENGER, point(value));
                case "v" -> builder.ridingOffset(-Float.parseFloat(value));
                case "range" -> builder.clientTrackingRange(Integer.parseInt(value));
                case "every" -> builder.updateInterval(value.equals("max") ? Integer.MAX_VALUE : Integer.parseInt(value));
                default -> throw new IllegalStateException("entities.txt: " + line);
            }
        }
        EntityType<?> type = builder.build(legacyClass(name));
        Known known = new Known(name, type, legacy, variant);
        BY_NAME.put(name, known);
        if (!legacy.isEmpty()) LEGACY_NAMES.put(type, legacy.get(0));
        for (String l : legacy) {
            List<Known> all = BY_LEGACY.computeIfAbsent(l, k -> new ArrayList<>());
            // Só o primeiro nome da lista tem variantes; os outros já são uma classe para cada tipo.
            if (variant != null && l.equals(legacy.get(0))) all.add(0, known);
            else all.add(known);
        }
        for (String t : tags) TagManager.add(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation(t)), type);
    }

    private static Vec3 point(String text) {
        String[] axes = text.split(",");
        return axes.length == 1 ? new Vec3(0, Double.parseDouble(text), 0)
            : new Vec3(Double.parseDouble(axes[0]), Double.parseDouble(axes[1]), Double.parseDouble(axes[2]));
    }

    private static Class<? extends Entity> legacyClass(String name) {
        return switch (name) {
            case "player" -> EntityPlayer.class;
            case "fishing_bobber" -> EntityFishHook.class;
            case "lightning_bolt" -> EntityLightningBolt.class;
            default -> Entity.class;
        };
    }

    private static Entity construct(List<String> names, Variant variant, World level) {
        for (String name : names) {
            Entity made = EntityList.createEntityByName(name, level);
            if (made == null) continue;
            if (variant != null && name.equals(names.get(0))) variant.make.accept(made);
            return made;
        }
        return null;
    }

    static Map<String, EntityType<?>> vanilla() {
        Map<String, EntityType<?>> all = new LinkedHashMap<>();
        BY_NAME.forEach((name, known) -> all.put(name, known.type));
        return all;
    }

    @SuppressWarnings("unchecked")
    static <T extends Entity> EntityType<T> get(String name) {
        return (EntityType<T>) BY_NAME.get(name).type;
    }

    static EntityType<?> of(Entity entity) {
        if (entity instanceof EntityPlayer) return get("player");
        if (entity instanceof EntityFishHook) return get("fishing_bobber");
        if (entity instanceof EntityLightningBolt) return get("lightning_bolt");
        // Classes que o mod dono não registrou valem como a classe de que herdam.
        for (Class<?> c = entity.getClass(); c != Entity.class; c = c.getSuperclass()) {
            String name = (String) EntityList.classToStringMapping.get(c);
            if (name == null) continue;
            List<Known> known = BY_LEGACY.get(name);
            if (known == null) return foreign(name, entity);
            for (Known k : known)
                if (k.variant == null || !name.equals(k.legacy.get(0)) || k.variant.is.test(entity)) return k.type;
        }
        return foreign(
            entity.getClass()
                .getSimpleName(),
            entity);
    }

    /** @param tag dados gravados da entidade, que dizem a variante; pode faltar */
    static EntityType<?> byLegacyName(String name, NBTTagCompound tag) {
        List<Known> known = BY_LEGACY.get(name);
        if (known == null) return EntityList.stringToClassMapping.containsKey(name) && !isFromPort(name)
            ? foreign(name, null)
            : null;
        for (Known k : known) if (k.variant == null || !name.equals(k.legacy.get(0))
            || tag != null && k.variant.saved.test(tag)) return k.type;
        return null;
    }

    private static boolean isFromPort(String name) {
        return TypedEntity.class.isAssignableFrom((Class<?>) EntityList.stringToClassMapping.get(name));
    }

    /** Põe no registro moderno as entidades de outros mods que ainda não estão lá. */
    static void discover() {
        for (Object name : List.copyOf(EntityList.stringToClassMapping.keySet()))
            if (!BY_LEGACY.containsKey(name) && !isFromPort((String) name)) foreign((String) name, null);
    }

    private static synchronized EntityType<?> foreign(String name, Entity seen) {
        EntityType<?> type = FOREIGN.get(name);
        if (type == null) {
            Class<?> c = (Class<?>) EntityList.stringToClassMapping.get(name);
            if (c == null) c = seen.getClass();
            type = EntityType.Builder
                .<Entity>of((t, level) -> EntityList.createEntityByName(name, level), category(c))
                .build(c.asSubclass(Entity.class));
            FOREIGN.put(name, type);
            LEGACY_NAMES.put(type, name);
            EntityTypeRegistry.addForeign(modernName(name), type);
        }
        if (seen != null && FOREIGN_SEEN.add(type)) type.learnDimensions(
            EntityDimensions.scalable(seen.width, seen.height)
                .withEyeHeight(seen.getEyeHeight()));
        return type;
    }

    private static MobCategory category(Class<?> type) {
        if (EnumCreatureType.monster.getCreatureClass()
            .isAssignableFrom(type)) return MobCategory.MONSTER;
        if (EnumCreatureType.waterCreature.getCreatureClass()
            .isAssignableFrom(type)) return MobCategory.WATER_CREATURE;
        if (EnumCreatureType.ambient.getCreatureClass()
            .isAssignableFrom(type)) return MobCategory.AMBIENT;
        if (EnumCreatureType.creature.getCreatureClass()
            .isAssignableFrom(type)) return MobCategory.CREATURE;
        return MobCategory.MISC;
    }

    /** "mod.Nome" vira "mod:nome", e o que não tem mod no nome fica em "minecraft". */
    private static ResourceLocation modernName(String legacy) {
        int dot = legacy.indexOf('.');
        String domain = dot > 0 ? legacy.substring(0, dot) : "minecraft";
        return new ResourceLocation(clean(domain), clean(legacy.substring(dot + 1)));
    }

    private static String clean(String text) {
        return text.toLowerCase(Locale.ROOT)
            .replaceAll("[^a-z0-9_./-]", "_");
    }

    static Optional<String> translationKey(EntityType<?> type) {
        return Optional.ofNullable(LEGACY_NAMES.get(type))
            .map(name -> "entity." + name + ".name");
    }
}
