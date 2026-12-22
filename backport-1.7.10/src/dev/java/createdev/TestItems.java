package createdev;

import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.client.model.HumanoidModel;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.client.renderer.RenderType;
import com.akashic.modern.client.renderer.entity.layers.HumanoidArmorLayer;
import com.akashic.modern.core.Holder;
import com.akashic.modern.core.component.DataComponents;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.neoforge.common.util.TriState;
import com.akashic.modern.sounds.SoundEvents;
import com.akashic.modern.tags.BlockTags;
import com.akashic.modern.tags.TagKey;
import com.akashic.modern.world.entity.EquipmentSlot;
import com.akashic.modern.world.food.FoodProperties;
import com.akashic.modern.world.item.ArmorItem;
import com.akashic.modern.world.item.ArmorMaterial;
import com.akashic.modern.world.item.ArmorSlots;
import com.akashic.modern.world.item.CreativeModeTab;
import com.akashic.modern.world.item.ItemProperties;
import com.akashic.modern.world.item.ItemStacks;
import com.akashic.modern.world.item.ModernItem;
import com.akashic.modern.world.item.UseEffects;
import com.akashic.modern.world.item.SwordItem;
import com.akashic.modern.world.item.Tier;
import com.akashic.modern.world.item.component.Unbreakable;
import com.akashic.modern.world.item.crafting.Ingredient;
import com.tterrag.registrate.AbstractRegistrate;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Itens de verdade para as conferências: vestir, comer, bater, encantar. Usam os nomes e os modelos do Create. */
public final class TestItems {

    static final Holder<ArmorMaterial> CARDBOARD = material("cardboard", 1, 4, 0);
    static final Holder<ArmorMaterial> DIVING = material("netherite_diving", 3, 15, 0.1F);

    private static final Tier WOOD = new Tier() {

        @Override
        public int getUses() {
            return 59;
        }

        @Override
        public float getSpeed() {
            return 2;
        }

        @Override
        public float getAttackDamageBonus() {
            return 0;
        }

        @Override
        public TagKey<Block> getIncorrectBlocksForDrops() {
            return BlockTags.NEEDS_STONE_TOOL;
        }

        @Override
        public int getEnchantmentValue() {
            return 1;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.of(Items.paper);
        }
    };

    private TestItems() {}

    private static Holder<ArmorMaterial> material(String name, int defense, int enchantment, float resistance) {
        Map<ArmorSlots.Type, Integer> all = new EnumMap<>(ArmorSlots.Type.class);
        for (ArmorSlots.Type t : ArmorSlots.Type.values()) all.put(t, defense);
        ArmorMaterial material = new ArmorMaterial(
            all,
            enchantment,
            SoundEvents.ARMOR_EQUIP_LEATHER,
            () -> Ingredient.of(Items.paper),
            List.of(new ArmorMaterial.Layer(new ResourceLocation("create", name))),
            0,
            resistance);
        BuiltInRegistries.ARMOR_MATERIAL.add(new ResourceLocation("create", name), material);
        return BuiltInRegistries.ARMOR_MATERIAL.wrapAsHolder(material);
    }

    /** @return os nomes registrados */
    public static Set<String> register(AbstractRegistrate<?> registrate) {
        Set<String> names = new TreeSet<>();
        for (ArmorItem.Type type : ArmorItem.Type.values()) {
            if (type == ArmorItem.Type.BODY) continue;
            String name = "cardboard_" + type.getName();
            names.add(name);
            registrate.item(name, p -> new ArmorItem(CARDBOARD, type, p))
                .properties(p -> p.durability(type.getDurability(4)))
                .register();
        }
        add(registrate, names, "netherite_diving_helmet", ArmorItem.Type.HELMET);
        add(registrate, names, "netherite_diving_boots", ArmorItem.Type.BOOTS);

        names.add("netherite_backtank");
        registrate.item("netherite_backtank", p -> new Backtank(DIVING, p))
            .properties(p -> p.durability(500))
            .register();

        names.add("cardboard_sword");
        registrate.item("cardboard_sword", p -> new SwordItem(WOOD, p))
            .properties(
                p -> p.stacksTo(1)
                    .component(DataComponents.UNBREAKABLE, new Unbreakable(false))
                    .attributes(SwordItem.createAttributes(WOOD, 3, 1)))
            .register();
        names.add("bar_of_chocolate");
        registrate.item("bar_of_chocolate", ModernItem::new)
            .properties(
                p -> p.food(
                    new FoodProperties.Builder().nutrition(6)
                        .saturationModifier(0.3F)
                        .build()))
            .register();
        names.add("builders_tea");
        registrate.item("builders_tea", ModernItem::new)
            .properties(
                p -> p.stacksTo(16)
                    .food(
                        new FoodProperties.Builder().nutrition(1)
                            .saturationModifier(0.6F)
                            .alwaysEdible()
                            .usingConvertsTo(Items.glass_bottle::asItem)
                            .effect(() -> new PotionEffect(Potion.digSpeed.id, 3600, 0), 1)
                            .build()))
            .register();
        names.add("potato_cannon");
        registrate.item("potato_cannon", ModernItem::new)
            .properties(p -> p.durability(100))
            .register();
        names.add("extendo_grip");
        registrate.item("extendo_grip", BlueBar::new)
            .properties(p -> p.durability(200))
            .register();
        for (String name : List.of("sweet_roll", "honeyed_apple")) {
            names.add(name);
            registrate.item(name, p -> new Crumbs(p, name.equals("honeyed_apple")))
                .properties(
                    p -> p.food(
                        new FoodProperties.Builder().nutrition(6)
                            .saturationModifier(0.8F)
                            .alwaysEdible()
                            .build()))
                .register();
        }
        return names;
    }

    private static void add(AbstractRegistrate<?> registrate, Set<String> names, String name, ArmorItem.Type type) {
        names.add(name);
        registrate.item(name, p -> new ArmorItem(DIVING, type, p))
            .properties(
                p -> p.durability(type.getDurability(37))
                    .fireResistant())
            .register();
    }

    /** Uma aba com tudo o que é do domínio do Create, como as duas do mod. */
    public static void registerTab() {
        BuiltInRegistries.CREATIVE_MODE_TAB.add(
            new ResourceLocation("create", "base"),
            CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.create.base"))
                .icon(() -> ItemChecks.stack("cogwheel"))
                .displayItems((parameters, output) -> output.acceptAll(all()))
                .build());
    }

    static Collection<ItemStack> all() {
        return BuiltInRegistries.ITEM.stream()
            .filter(
                i -> BuiltInRegistries.ITEM.getKey(i)
                    .getResourceDomain()
                    .equals("create"))
            .map(ItemStacks::of)
            .toList();
    }

    /** Desenha as duas camadas da armadura, como o LayeredArmorItem do Create. */
    private static final class Backtank extends ArmorItem implements HumanoidArmorLayer.SelfDrawn {

        Backtank(Holder<com.akashic.modern.world.item.ArmorMaterial> material, ItemProperties properties) {
            super(material, ArmorItem.Type.CHESTPLATE, properties);
        }

        @Override
        @SideOnly(Side.CLIENT)
        @SuppressWarnings({ "unchecked", "rawtypes" })
        public void renderArmorPiece(HumanoidArmorLayer<?, ?, ?> layer, PoseStack pose, MultiBufferSource buffer,
            EntityLivingBase entity, EquipmentSlot slot, int light, HumanoidModel<?> original, ItemStack stack) {
            if (!canEquip(stack, slot, entity)) return;
            for (int i = 2; i >= 1; i--) {
                HumanoidModel<?> model = i == 2 ? layer.innerModel() : layer.outerModel();
                original.copyPropertiesTo((HumanoidModel) model);
                layer.setPartVisibility(model, slot);
                ResourceLocation texture = new ResourceLocation(
                    "create:textures/models/armor/netherite_diving_layer_" + i + ".png");
                model.renderToBuffer(pose, buffer.getBuffer(RenderType.armorCutoutNoCull(texture)), light, 0, -1);
                if (stack.hasFoil())
                    model.renderToBuffer(pose, buffer.getBuffer(RenderType.armorEntityGlint()), light, 0, -1);
            }
        }
    }

    /** Quantas vezes saíram efeitos de uso. */
    static int effects;

    /** Conta os efeitos de quem o usa, no ritmo do jogo ou em todo tique, como a lixa. */
    private static final class Crumbs extends ModernItem implements UseEffects {

        private final boolean always;

        Crumbs(ItemProperties properties, boolean always) {
            super(properties);
            this.always = always;
        }

        @Override
        public TriState useEffectsNow(ItemStack stack, EntityLivingBase entity) {
            return always ? TriState.TRUE : TriState.DEFAULT;
        }

        @Override
        public boolean triggerUseEffects(ItemStack stack, EntityLivingBase entity, int count, Random random) {
            effects++;
            return true;
        }
    }

    /** Barra azul, sempre à vista, como a do que gasta o ar da mochila. */
    private static final class BlueBar extends ModernItem {

        BlueBar(ItemProperties properties) {
            super(properties);
        }

        @Override
        public boolean isBarVisible(ItemStack stack) {
            return true;
        }

        @Override
        public int getBarWidth(ItemStack stack) {
            return 9;
        }

        @Override
        public int getBarColor(ItemStack stack) {
            return 0x4080FF;
        }
    }
}
