package com.akashic.modern.sounds;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.util.ResourceLocation;

/** Sons do jogo pelo nome moderno. {@link SoundEvent#id} acha o equivalente instalado. */
public final class SoundEvents {

    private static final List<SoundEvent> ALL = new ArrayList<>();

    public static final SoundEvent AMETHYST_BLOCK_BREAK = of("block.amethyst_block.break");
    public static final SoundEvent AMETHYST_BLOCK_FALL = of("block.amethyst_block.fall");
    public static final SoundEvent AMETHYST_BLOCK_HIT = of("block.amethyst_block.hit");
    public static final SoundEvent AMETHYST_BLOCK_PLACE = of("block.amethyst_block.place");
    public static final SoundEvent AMETHYST_BLOCK_STEP = of("block.amethyst_block.step");
    public static final SoundEvent ANVIL_LAND = of("block.anvil.land");
    public static final SoundEvent ARMOR_EQUIP_GENERIC = of("item.armor.equip_generic");
    public static final SoundEvent ARMOR_EQUIP_GOLD = of("item.armor.equip_gold");
    public static final SoundEvent ARMOR_EQUIP_LEATHER = of("item.armor.equip_leather");
    public static final SoundEvent ARMOR_EQUIP_NETHERITE = of("item.armor.equip_netherite");
    public static final SoundEvent BAMBOO_WOOD_STEP = of("block.bamboo_wood.step");
    public static final SoundEvent AXE_SCRAPE = of("item.axe.scrape");
    public static final SoundEvent AXE_WAX_OFF = of("item.axe.wax_off");
    public static final SoundEvent BARREL_CLOSE = of("block.barrel.close");
    public static final SoundEvent BARREL_OPEN = of("block.barrel.open");
    public static final SoundEvent BELL_BLOCK = of("block.bell.use");
    public static final SoundEvent BLAZE_AMBIENT = of("entity.blaze.ambient");
    public static final SoundEvent BLAZE_HURT = of("entity.blaze.hurt");
    public static final SoundEvent BLAZE_SHOOT = of("entity.blaze.shoot");
    public static final SoundEvent BOAT_PADDLE_LAND = of("entity.boat.paddle_land");
    public static final SoundEvent BOOK_PAGE_TURN = of("item.book.page_turn");
    public static final SoundEvent BOOK_PUT = of("item.book.put");
    public static final SoundEvent BUBBLE_COLUMN_WHIRLPOOL_AMBIENT = of("block.bubble_column.whirlpool_ambient");
    public static final SoundEvent BUCKET_EMPTY = of("item.bucket.empty");
    public static final SoundEvent BUCKET_EMPTY_LAVA = of("item.bucket.empty_lava");
    public static final SoundEvent BUCKET_FILL = of("item.bucket.fill");
    public static final SoundEvent BUCKET_FILL_LAVA = of("item.bucket.fill_lava");
    public static final SoundEvent CALCITE_HIT = of("block.calcite.hit");
    public static final SoundEvent CAMPFIRE_CRACKLE = of("block.campfire.crackle");
    public static final SoundEvent CANDLE_EXTINGUISH = of("block.candle.extinguish");
    public static final SoundEvent CHAIN_BREAK = of("block.chain.break");
    public static final SoundEvent CHAIN_HIT = of("block.chain.hit");
    public static final SoundEvent CHAIN_STEP = of("block.chain.step");
    public static final SoundEvent CHEST_CLOSE = of("block.chest.close");
    public static final SoundEvent CHEST_OPEN = of("block.chest.open");
    public static final SoundEvent CHISELED_BOOKSHELF_BREAK = of("block.chiseled_bookshelf.break");
    public static final SoundEvent CHISELED_BOOKSHELF_FALL = of("block.chiseled_bookshelf.fall");
    public static final SoundEvent CHORUS_FRUIT_TELEPORT = of("item.chorus_fruit.teleport");
    public static final SoundEvent COPPER_BREAK = of("block.copper.break");
    public static final SoundEvent CREEPER_HURT = of("entity.creeper.hurt");
    public static final SoundEvent DYE_USE = of("item.dye.use");
    public static final SoundEvent ELYTRA_FLYING = of("item.elytra.flying");
    public static final SoundEvent FENCE_GATE_CLOSE = of("block.fence_gate.close");
    public static final SoundEvent FENCE_GATE_OPEN = of("block.fence_gate.open");
    public static final SoundEvent FIRE_EXTINGUISH = of("block.fire.extinguish");
    public static final SoundEvent FIRECHARGE_USE = of("item.firecharge.use");
    public static final SoundEvent FLINTANDSTEEL_USE = of("item.flintandsteel.use");
    public static final SoundEvent FOX_TELEPORT = of("entity.fox.teleport");
    public static final SoundEvent FROG_TONGUE = of("entity.frog.tongue");
    public static final SoundEvent GENERIC_DRINK = of("entity.generic.drink");
    public static final SoundEvent GENERIC_EAT = of("entity.generic.eat");
    public static final SoundEvent GENERIC_EXPLODE = of("entity.generic.explode");
    public static final SoundEvent GENERIC_EXTINGUISH_FIRE = of("entity.generic.extinguish_fire");
    public static final SoundEvent GILDED_BLACKSTONE_BREAK = of("block.gilded_blackstone.break");
    public static final SoundEvent GRAVEL_PLACE = of("block.gravel.place");
    public static final SoundEvent INK_SAC_USE = of("item.ink_sac.use");
    public static final SoundEvent IRON_DOOR_CLOSE = of("block.iron_door.close");
    public static final SoundEvent IRON_DOOR_OPEN = of("block.iron_door.open");
    public static final SoundEvent HONEYCOMB_WAX_ON = of("item.honeycomb.wax_on");
    public static final SoundEvent IRON_TRAPDOOR_CLOSE = of("block.iron_trapdoor.close");
    public static final SoundEvent IRON_TRAPDOOR_OPEN = of("block.iron_trapdoor.open");
    public static final SoundEvent ITEM_BREAK = of("entity.item.break");
    public static final SoundEvent ITEM_FRAME_ADD_ITEM = of("entity.item_frame.add_item");
    public static final SoundEvent ITEM_FRAME_BREAK = of("entity.item_frame.break");
    public static final SoundEvent ITEM_FRAME_REMOVE_ITEM = of("entity.item_frame.remove_item");
    public static final SoundEvent ITEM_FRAME_ROTATE_ITEM = of("entity.item_frame.rotate_item");
    public static final SoundEvent ITEM_PICKUP = of("entity.item.pickup");
    public static final SoundEvent LAVA_EXTINGUISH = of("block.lava.extinguish");
    public static final SoundEvent LEVER_CLICK = of("block.lever.click");
    public static final SoundEvent METAL_BREAK = of("block.metal.break");
    public static final SoundEvent METAL_FALL = of("block.metal.fall");
    public static final SoundEvent METAL_HIT = of("block.metal.hit");
    public static final SoundEvent METAL_PLACE = of("block.metal.place");
    public static final SoundEvent METAL_PRESSURE_PLATE_CLICK_OFF = of("block.metal_pressure_plate.click_off");
    public static final SoundEvent METAL_PRESSURE_PLATE_CLICK_ON = of("block.metal_pressure_plate.click_on");
    public static final SoundEvent METAL_STEP = of("block.metal.step");
    public static final SoundEvent MINECART_INSIDE = of("entity.minecart.inside");
    public static final SoundEvent NETHERITE_BLOCK_BREAK = of("block.netherite_block.break");
    public static final SoundEvent NETHERITE_BLOCK_FALL = of("block.netherite_block.fall");
    public static final SoundEvent NETHERITE_BLOCK_HIT = of("block.netherite_block.hit");
    public static final SoundEvent NETHERITE_BLOCK_PLACE = of("block.netherite_block.place");
    public static final SoundEvent NETHERITE_BLOCK_STEP = of("block.netherite_block.step");
    public static final SoundEvent NETHERRACK_BREAK = of("block.netherrack.break");
    public static final SoundEvent NETHERRACK_HIT = of("block.netherrack.hit");
    public static final SoundEvent NOTE_BLOCK_BASEDRUM = of("block.note_block.basedrum");
    public static final SoundEvent NOTE_BLOCK_BASS = of("block.note_block.bass");
    public static final SoundEvent NOTE_BLOCK_BELL = of("block.note_block.bell");
    public static final SoundEvent NOTE_BLOCK_CHIME = of("block.note_block.chime");
    public static final SoundEvent NOTE_BLOCK_HARP = of("block.note_block.harp");
    public static final SoundEvent NOTE_BLOCK_HAT = of("block.note_block.hat");
    public static final SoundEvent NOTE_BLOCK_IRON_XYLOPHONE = of("block.note_block.iron_xylophone");
    public static final SoundEvent NOTE_BLOCK_SNARE = of("block.note_block.snare");
    public static final SoundEvent NOTE_BLOCK_XYLOPHONE = of("block.note_block.xylophone");
    public static final SoundEvent PAINTING_BREAK = of("entity.painting.break");
    public static final SoundEvent PAINTING_PLACE = of("entity.painting.place");
    public static final SoundEvent PIG_AMBIENT = of("entity.pig.ambient");
    public static final SoundEvent PLAYER_ATTACK_CRIT = of("entity.player.attack.crit");
    public static final SoundEvent PLAYER_ATTACK_NODAMAGE = of("entity.player.attack.nodamage");
    public static final SoundEvent PLAYER_HURT = of("entity.player.hurt");
    public static final SoundEvent PLAYER_HURT_DROWN = of("entity.player.hurt_drown");
    public static final SoundEvent PLAYER_HURT_FREEZE = of("entity.player.hurt_freeze");
    public static final SoundEvent PLAYER_HURT_ON_FIRE = of("entity.player.hurt_on_fire");
    public static final SoundEvent PLAYER_HURT_SWEET_BERRY_BUSH = of("entity.player.hurt_sweet_berry_bush");
    public static final SoundEvent RESPAWN_ANCHOR_CHARGE = of("block.respawn_anchor.charge");
    public static final SoundEvent SAND_BREAK = of("block.sand.break");
    public static final SoundEvent SHEEP_SHEAR = of("entity.sheep.shear");
    public static final SoundEvent SHULKER_OPEN = of("entity.shulker.open");
    public static final SoundEvent SLIME_BLOCK_FALL = of("block.slime_block.fall");
    public static final SoundEvent SLIME_BLOCK_PLACE = of("block.slime_block.place");
    public static final SoundEvent SNOWBALL_THROW = of("entity.snowball.throw");
    public static final SoundEvent SOUL_ESCAPE = of("particle.soul_escape");
    public static final SoundEvent SOUL_SAND_PLACE = of("block.soul_sand.place");
    public static final SoundEvent STONE_BUTTON_CLICK_OFF = of("block.stone_button.click_off");
    public static final SoundEvent STONE_BUTTON_CLICK_ON = of("block.stone_button.click_on");
    public static final SoundEvent STONE_PLACE = of("block.stone.place");
    public static final SoundEvent THORNS_HIT = of("enchant.thorns.hit");
    public static final SoundEvent TNT_PRIMED = of("entity.tnt.primed");
    public static final SoundEvent UI_BUTTON_CLICK = of("ui.button.click");
    public static final SoundEvent UI_STONECUTTER_TAKE_RESULT = of("ui.stonecutter.take_result");
    public static final SoundEvent WARDEN_TENDRIL_CLICKS = of("entity.warden.tendril_clicks");
    public static final SoundEvent WEEPING_VINES_BREAK = of("block.weeping_vines.break");
    public static final SoundEvent WOODEN_BUTTON_CLICK_OFF = of("block.wooden_button.click_off");
    public static final SoundEvent WOODEN_BUTTON_CLICK_ON = of("block.wooden_button.click_on");
    public static final SoundEvent WOODEN_PRESSURE_PLATE_CLICK_OFF = of("block.wooden_pressure_plate.click_off");
    public static final SoundEvent WOODEN_PRESSURE_PLATE_CLICK_ON = of("block.wooden_pressure_plate.click_on");
    public static final SoundEvent WOODEN_DOOR_CLOSE = of("block.wooden_door.close");
    public static final SoundEvent WOODEN_DOOR_OPEN = of("block.wooden_door.open");
    public static final SoundEvent WOODEN_TRAPDOOR_CLOSE = of("block.wooden_trapdoor.close");
    public static final SoundEvent WOODEN_TRAPDOOR_OPEN = of("block.wooden_trapdoor.open");
    public static final SoundEvent WOOD_HIT = of("block.wood.hit");
    public static final SoundEvent WOOD_PLACE = of("block.wood.place");
    public static final SoundEvent WOOL_BREAK = of("block.wool.break");
    public static final SoundEvent WOOL_HIT = of("block.wool.hit");
    public static final SoundEvent WOOL_PLACE = of("block.wool.place");
    public static final SoundEvent WOOL_STEP = of("block.wool.step");

    private SoundEvents() {}

    private static SoundEvent of(String name) {
        SoundEvent sound = new SoundEvent(new ResourceLocation(name));
        ALL.add(sound);
        return sound;
    }

    /** Todos os sons daqui. */
    public static List<SoundEvent> all() {
        return Collections.unmodifiableList(ALL);
    }
}
