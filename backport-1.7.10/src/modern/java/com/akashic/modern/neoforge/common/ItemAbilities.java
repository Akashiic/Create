package com.akashic.modern.neoforge.common;

import java.util.Map;
import java.util.Set;

import net.minecraft.item.Item;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;

/** Habilidades que o NeoForge define. */
public final class ItemAbilities {

    public static final ItemAbility AXE_DIG = ItemAbility.get("axe_dig");
    public static final ItemAbility AXE_STRIP = ItemAbility.get("axe_strip");
    public static final ItemAbility AXE_SCRAPE = ItemAbility.get("axe_scrape");
    public static final ItemAbility AXE_WAX_OFF = ItemAbility.get("axe_wax_off");
    public static final ItemAbility PICKAXE_DIG = ItemAbility.get("pickaxe_dig");
    public static final ItemAbility SHOVEL_DIG = ItemAbility.get("shovel_dig");
    public static final ItemAbility SHOVEL_FLATTEN = ItemAbility.get("shovel_flatten");
    public static final ItemAbility SHOVEL_DOUSE = ItemAbility.get("shovel_douse");
    public static final ItemAbility HOE_DIG = ItemAbility.get("hoe_dig");
    public static final ItemAbility HOE_TILL = ItemAbility.get("till");
    public static final ItemAbility SWORD_DIG = ItemAbility.get("sword_dig");
    public static final ItemAbility SWORD_SWEEP = ItemAbility.get("sword_sweep");
    public static final ItemAbility SHEARS_DIG = ItemAbility.get("shears_dig");
    public static final ItemAbility SHEARS_HARVEST = ItemAbility.get("shears_harvest");

    private static final Map<String, Set<ItemAbility>> BY_TOOL = Map.of(
        "axe",
        Set.of(AXE_DIG, AXE_STRIP, AXE_SCRAPE, AXE_WAX_OFF),
        "pickaxe",
        Set.of(PICKAXE_DIG),
        "shovel",
        Set.of(SHOVEL_DIG, SHOVEL_FLATTEN, SHOVEL_DOUSE),
        "hoe",
        Set.of(HOE_DIG, HOE_TILL),
        "sword",
        Set.of(SWORD_DIG, SWORD_SWEEP),
        "shears",
        Set.of(SHEARS_DIG, SHEARS_HARVEST));

    private ItemAbilities() {}

    /** O que uma ferramenta do 1.7.10 sabe fazer, pelo tipo que ela declara ou pela classe. */
    public static boolean legacyToolCan(Item item, ItemStack stack, ItemAbility ability) {
        String kind = item instanceof ItemHoe ? "hoe" : item instanceof ItemSword ? "sword" : item instanceof ItemShears ? "shears" : null;
        if (kind != null && BY_TOOL.get(kind)
            .contains(ability)) return true;
        for (String tool : item.getToolClasses(stack)) {
            Set<ItemAbility> known = BY_TOOL.get(tool);
            if (known != null && known.contains(ability)) return true;
        }
        return false;
    }
}
