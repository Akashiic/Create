package com.akashic.modern.commands.arguments.selector;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.player.EntityPlayer;

/** Nomes modernos das entidades do 1.7.10. */
public final class EntityNames {

    /** Só os que não são o nome do 1.7.10 escrito em minúsculas. */
    private static final Map<String, String> RENAMED = new HashMap<>();
    private static final String[] HORSES = { "horse", "donkey", "mule", "zombie_horse", "skeleton_horse" };

    static {
        String[] pairs = { "PigZombie", "zombified_piglin", "MinecartRideable", "minecart", "MinecartChest",
            "chest_minecart", "MinecartFurnace", "furnace_minecart", "MinecartTNT", "tnt_minecart", "MinecartHopper",
            "hopper_minecart", "MinecartSpawner", "spawner_minecart", "MinecartCommandBlock", "command_block_minecart",
            "XPOrb", "experience_orb", "ThrownEnderpearl", "ender_pearl", "EyeOfEnderSignal", "eye_of_ender",
            "ThrownPotion", "potion", "ThrownExpBottle", "experience_bottle", "PrimedTnt", "tnt", "FallingSand",
            "falling_block", "FireworksRocketEntity", "firework_rocket", "LavaSlime", "magma_cube", "WitherBoss",
            "wither", "MushroomCow", "mooshroom", "SnowMan", "snow_golem", "Ozelot", "ocelot", "VillagerGolem",
            "iron_golem", "EnderCrystal", "end_crystal" };
        for (int i = 0; i < pairs.length; i += 2) RENAMED.put(pairs[i], pairs[i + 1]);
    }

    private EntityNames() {}

    /** Todos os nomes que {@link #of(Entity)} pode dar. */
    public static Set<String> all() {
        Set<String> names = new TreeSet<>();
        for (Object legacy : EntityList.stringToClassMapping.keySet()) names.add(of((String) legacy));
        for (String horse : HORSES) names.add("minecraft:" + horse);
        names.add("minecraft:player");
        names.add("minecraft:wither_skeleton");
        names.add("minecraft:zombie_villager");
        return names;
    }

    static boolean exists(String name) {
        return all().contains(name);
    }

    /** Nome com o domínio, como "minecraft:chest_minecart". */
    public static String of(Entity entity) {
        if (entity instanceof EntityPlayer) return "minecraft:player";
        if (entity instanceof EntitySkeleton s && s.getSkeletonType() == 1) return "minecraft:wither_skeleton";
        if (entity instanceof EntityHorse h) return "minecraft:" + HORSES[Math.floorMod(h.getHorseType(), HORSES.length)];
        String name = EntityList.getEntityString(entity);
        if ("Zombie".equals(name) && ((EntityZombie) entity).isVillager()) return "minecraft:zombie_villager";
        return name == null ? "" : of(name);
    }

    /** @param legacy nome registrado; o de um mod é "mod.Nome" */
    public static String of(String legacy) {
        String renamed = RENAMED.get(legacy);
        if (renamed != null) return "minecraft:" + renamed;
        int dot = legacy.indexOf('.');
        String domain = dot < 0 ? "minecraft" : legacy.substring(0, dot);
        String path = legacy.substring(dot + 1)
            .replaceAll("([a-z0-9])([A-Z])", "$1_$2")
            .replace(' ', '_');
        // As entidades do jogo original se chamam "EntityHorse" ou só "Pig".
        if (dot < 0 && path.startsWith("Entity_")) path = path.substring("Entity_".length());
        return (domain + ":" + path).toLowerCase(Locale.ROOT);
    }
}
