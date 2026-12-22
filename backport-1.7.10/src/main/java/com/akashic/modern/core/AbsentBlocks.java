package com.akashic.modern.core;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.UnaryOperator;

import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.world.World;

import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.neoforge.common.NeoForge;
import com.akashic.modern.neoforge.event.entity.ProjectileImpactEvent;
import com.akashic.modern.neoforge.registries.Registrar;
import com.akashic.modern.neoforged.bus.api.EventPriority;
import com.akashic.modern.world.food.FoodProperties;
import com.akashic.modern.world.item.BlockItem;
import com.akashic.modern.world.item.BurnTimes;
import com.akashic.modern.world.item.ItemProperties;
import com.akashic.modern.world.item.ModernItem;
import com.akashic.modern.world.item.ScaffoldingBlockItem;
import com.akashic.modern.world.level.block.BellBlock;
import com.akashic.modern.world.level.block.BlockTemplates;
import com.akashic.modern.world.level.block.CampfireBlock;
import com.akashic.modern.world.level.block.CoralPlantBlock;
import com.akashic.modern.world.level.block.LecternBlock;
import com.akashic.modern.world.level.block.LightningRodBlock;
import com.akashic.modern.world.level.block.ModernBlock;
import com.akashic.modern.world.level.block.ModernBlock.Properties;
import com.akashic.modern.world.level.block.ScaffoldingBlock;
import com.akashic.modern.world.level.block.SoundType;
import com.akashic.modern.world.level.block.entity.BlockEntityType;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.material.MapColor;
import com.akashic.modern.world.level.material.PushReaction;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.HitResult;

import cpw.mods.fml.common.event.FMLMissingMappingsEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.common.registry.VillagerRegistry;

/**
 * Blocos e itens do jogo moderno de que o Create precisa e que nem o 1.7.10 nem o Et Futurum têm. A tabela
 * {@code /flattening} leva cada nome moderno para cá. Precisam existir antes de o conteúdo do Create carregar, porque ele
 * os consulta pelo nome ao ser criado.
 */
public final class AbsentBlocks {

    /** Mod do pacote TEOF que já tem a alga e os derivados dela; quando está instalado, valem os dele. */
    private static final String KELP_MOD = "allthemodiumlegacy";

    /** Profissão do ferreiro no 1.7.10. */
    private static final int BLACKSMITH = 3;
    private static final float BELL_TRADE_CHANCE = 0.4F;

    private static final List<ModernBlock> BLOCKS = new ArrayList<>();

    private AbsentBlocks() {}

    /** Chame no preInit, antes do conteúdo. */
    public static void register() {
        if (GameRegistry.findItem(KELP_MOD, "dried_kelp") == null) driedKelp();
        block(
            "dripstone_block",
            ModernBlock::new,
            p -> p.mapColor(MapColor.TERRACOTTA_BROWN)
                .requiresCorrectToolForDrops()
                .strength(1.5F, 1)
                .sound(SoundType.DRIPSTONE_BLOCK),
            CreativeTabs.tabBlock);
        block(
            "lightning_rod",
            LightningRodBlock::new,
            p -> p.mapColor(MapColor.COLOR_ORANGE)
                .forceSolidOn()
                .requiresCorrectToolForDrops()
                .strength(3, 6)
                .sound(SoundType.COPPER)
                .noOcclusion(),
            CreativeTabs.tabRedstone);
        List<Block> corals = List.of(
            coral("tube_coral", MapColor.COLOR_BLUE),
            coral("brain_coral", MapColor.COLOR_PINK),
            coral("bubble_coral", MapColor.COLOR_PURPLE),
            coral("fire_coral", MapColor.COLOR_RED),
            coral("horn_coral", MapColor.COLOR_YELLOW));
        GameRegistry.registerWorldGenerator(new CoralPatches(corals), 0);
        BlockEntityType.CAMPFIRE.addValidBlocks(
            campfire("campfire", MapColor.PODZOL, 15, true, 1),
            campfire("soul_campfire", MapColor.PODZOL, 10, false, 2));
        BlockEntityType.BELL.addValidBlocks(
            block(
                "bell",
                BellBlock::new,
                p -> p.mapColor(MapColor.GOLD)
                    .forceSolidOn()
                    .requiresCorrectToolForDrops()
                    .strength(5)
                    .sound(SoundType.ANVIL)
                    .noOcclusion()
                    .pushReaction(PushReaction.DESTROY),
                CreativeTabs.tabDecorations));
        Block lectern = block(
            "lectern",
            LecternBlock::new,
            p -> p.mapColor(MapColor.WOOD)
                .ignitedByLava()
                .strength(2.5F)
                .sound(SoundType.WOOD)
                .noOcclusion(),
            CreativeTabs.tabRedstone);
        BlockEntityType.LECTERN.addValidBlocks(lectern);
        Blocks.fire.setFireInfo(lectern, 30, 20);
        BurnTimes.set(Item.getItemFromBlock(lectern), 300);
        Block scaffolding = block(
            "scaffolding",
            ScaffoldingBlock::new,
            p -> Properties.ofFullCopy(BlockTemplates.SCAFFOLDING)
                .noOcclusion(),
            CreativeTabs.tabDecorations,
            ScaffoldingBlockItem::new);
        Blocks.fire.setFireInfo(scaffolding, 60, 60);
        BurnTimes.set(Item.getItemFromBlock(scaffolding), 50);
        BLOCKS.forEach(ModernBlock::finishRegistration);
        sellBells(Flattening.block("bell"));
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, AbsentBlocks::onProjectileImpact);
    }

    /** Num mundo salvo sem o mod da alga, a nossa alga seca vira a dele quando ele chega. */
    public static void remap(FMLMissingMappingsEvent event) {
        for (FMLMissingMappingsEvent.MissingMapping missing : event.getAll()) {
            if (!missing.name.equals("create:dried_kelp") && !missing.name.equals("create:dried_kelp_block")) continue;
            String theirs = missing.name.substring("create:".length());
            if (missing.type == GameRegistry.Type.BLOCK) {
                Block block = GameRegistry.findBlock(KELP_MOD, theirs);
                if (block != null) missing.remap(block);
            } else {
                Item item = GameRegistry.findItem(KELP_MOD, theirs);
                if (item != null) missing.remap(item);
            }
        }
    }

    private static void driedKelp() {
        Block block = block(
            "dried_kelp_block",
            ModernBlock::new,
            p -> p.mapColor(MapColor.COLOR_GREEN)
                .strength(0.5F, 2.5F)
                .sound(SoundType.GRASS),
            CreativeTabs.tabBlock);
        Blocks.fire.setFireInfo(block, 30, 60);
        BurnTimes.set(Item.getItemFromBlock(block), 4001);
        ModernItem food = new ModernItem(
            new ItemProperties().food(
                new FoodProperties.Builder().nutrition(1)
                    .saturationModifier(0.3F)
                    .fast()
                    .build()));
        food.setCreativeTab(CreativeTabs.tabFood);
        Registrar.register(Registries.ITEM, name("dried_kelp"), food);
    }

    private static Block campfire(String name, net.minecraft.block.material.MapColor color, int light, boolean sparks,
        int damage) {
        return block(
            name,
            p -> new CampfireBlock(sparks, damage, p),
            p -> p.mapColor(color)
                .strength(2)
                .sound(SoundType.WOOD)
                .lightLevel(state -> state.getValue(CampfireBlock.LIT) ? light : 0)
                .noOcclusion()
                .ignitedByLava(),
            CreativeTabs.tabDecorations);
    }

    /**
     * O sino não tem receita: no jogo moderno vem das vilas e de quem trabalha metal nelas, por 36 esmeraldas. As vilas do
     * 1.7.10 não têm sino, então aqui sobra o ferreiro.
     */
    private static void sellBells(Block bell) {
        VillagerRegistry.instance()
            .registerVillageTradeHandler(BLACKSMITH, (villager, trades, random) -> {
                if (random.nextFloat() < BELL_TRADE_CHANCE)
                    trades.add(new MerchantRecipe(new ItemStack(Items.emerald, 36), new ItemStack(bell)));
            });
    }

    /** Conta ao bloco acertado, como o jogo moderno faz. */
    private static void onProjectileImpact(ProjectileImpactEvent event) {
        if (!(event.getRayTraceResult() instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return;
        World level = ((Entity) event.getProjectile()).worldObj;
        BlockState state = level.getBlockState(hit.getBlockPos());
        if (state.getBlock() instanceof ModernBlock block) block.onProjectileHit(level, state, hit, event.getProjectile());
    }

    private static Block coral(String name, net.minecraft.block.material.MapColor color) {
        Block dead = block(
            "dead_" + name,
            p -> new CoralPlantBlock(null, p),
            p -> p.mapColor(MapColor.COLOR_GRAY)
                .forceSolidOn()
                .requiresCorrectToolForDrops()
                .noCollission()
                .noOcclusion()
                .instabreak(),
            CreativeTabs.tabDecorations);
        return block(
            name,
            p -> new CoralPlantBlock(dead, p),
            p -> p.mapColor(color)
                .noCollission()
                .noOcclusion()
                .instabreak()
                .sound(SoundType.GRASS)
                .pushReaction(PushReaction.DESTROY),
            CreativeTabs.tabDecorations);
    }

    private static ResourceLocation name(String path) {
        return new ResourceLocation("create", path);
    }

    private static Block block(String name, Function<Properties, ModernBlock> factory,
        UnaryOperator<Properties> properties, CreativeTabs tab) {
        return block(name, factory, properties, tab, BlockItem::new);
    }

    private static Block block(String name, Function<Properties, ModernBlock> factory,
        UnaryOperator<Properties> properties, CreativeTabs tab, BiFunction<Block, ItemProperties, Item> item) {
        ModernBlock block = factory.apply(properties.apply(Properties.of()));
        BLOCKS.add(block);
        Registrar.register(Registries.BLOCK, name(name), block);
        Item placer = item.apply(block, new ItemProperties());
        placer.setCreativeTab(tab);
        Registrar.register(Registries.ITEM, name(name), placer);
        return block;
    }
}
