#!/usr/bin/env python3
"""Traz arquivos do código original para o port, trocando o que muda de forma mecânica no 1.7.10.

Uso:
  dev/port.py <arquivo ou pasta>...        # caminhos dentro de um dos repositórios originais
  dev/port.py --check <arquivo ou pasta>...  # só mostra os imports que ainda não têm equivalente

O resultado vai para src/create/java, no mesmo pacote. Arquivos que já existem no port não são sobrescritos sem --force.
O que o script não resolve aparece no fim como "sem equivalente" e precisa de decisão à mão.
"""
import argparse
import collections
import pathlib
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
OUT = ROOT / 'src/create/java'
# Arquivos escritos à mão no lugar dos originais; o conversor não gera os que existem aqui.
MANUAL = ROOT / 'src/create/manual'
MODERN = [ROOT / 'src/modern/java/com/akashic/modern', ROOT / 'src/main/java/com/akashic/modern']

# Classes modernas que existem no 1.7.10 com outro nome ou pacote.
CLASSES = {
    'net.minecraft.world.level.Level': 'net.minecraft.world.World',
    'net.minecraft.world.level.LevelAccessor': 'net.minecraft.world.World',
    'net.minecraft.world.level.LevelReader': 'net.minecraft.world.World',
    'net.minecraft.world.level.BlockGetter': 'net.minecraft.world.IBlockAccess',
    'net.minecraft.world.level.BlockAndTintGetter': 'net.minecraft.world.IBlockAccess',
    'net.minecraft.world.level.SignalGetter': 'net.minecraft.world.IBlockAccess',
    'net.minecraft.server.level.ServerLevel': 'net.minecraft.world.WorldServer',
    'net.minecraft.client.multiplayer.ClientLevel': 'net.minecraft.client.multiplayer.WorldClient',
    'net.minecraft.world.entity.Entity': 'net.minecraft.entity.Entity',
    'net.minecraft.world.entity.LivingEntity': 'net.minecraft.entity.EntityLivingBase',
    'net.minecraft.world.entity.Mob': 'net.minecraft.entity.EntityLiving',
    'net.minecraft.world.entity.item.ItemEntity': 'net.minecraft.entity.item.EntityItem',
    'net.minecraft.world.entity.player.Player': 'net.minecraft.entity.player.EntityPlayer',
    'net.minecraft.world.entity.player.Inventory': 'net.minecraft.entity.player.InventoryPlayer',
    'net.minecraft.server.level.ServerPlayer': 'net.minecraft.entity.player.EntityPlayerMP',
    'net.minecraft.client.player.LocalPlayer': 'net.minecraft.client.entity.EntityClientPlayerMP',
    'net.minecraft.world.item.ItemStack': 'net.minecraft.item.ItemStack',
    'net.minecraft.world.item.Item': 'net.minecraft.item.Item',
    'net.minecraft.world.level.block.Block': 'net.minecraft.block.Block',
    'net.minecraft.world.level.block.entity.BlockEntity': 'net.minecraft.tileentity.TileEntity',
    'net.minecraft.nbt.CompoundTag': 'net.minecraft.nbt.NBTTagCompound',
    'net.minecraft.nbt.ListTag': 'net.minecraft.nbt.NBTTagList',
    'net.minecraft.nbt.Tag': 'net.minecraft.nbt.NBTBase',
    'net.minecraft.nbt.StringTag': 'net.minecraft.nbt.NBTTagString',
    'net.minecraft.nbt.IntTag': 'net.minecraft.nbt.NBTTagInt',
    'net.minecraft.nbt.FloatTag': 'net.minecraft.nbt.NBTTagFloat',
    'net.minecraft.nbt.DoubleTag': 'net.minecraft.nbt.NBTTagDouble',
    'net.minecraft.resources.ResourceLocation': 'net.minecraft.util.ResourceLocation',
    'net.minecraft.util.RandomSource': 'java.util.Random',
    'net.minecraft.client.Minecraft': 'net.minecraft.client.Minecraft',
    'net.minecraft.client.gui.Font': 'net.minecraft.client.gui.FontRenderer',
    'net.minecraft.client.gui.screens.Screen': 'net.minecraft.client.gui.GuiScreen',
    'net.minecraft.client.KeyMapping': 'net.minecraft.client.settings.KeyBinding',
    'net.minecraft.client.particle.Particle': 'net.minecraft.client.particle.EntityFX',
    'net.minecraft.client.renderer.texture.TextureAtlasSprite':
        'net.minecraft.client.renderer.texture.TextureAtlasSprite',
    'net.minecraft.client.renderer.texture.TextureAtlas': 'net.minecraft.client.renderer.texture.TextureMap',
    'net.minecraft.world.Container': 'net.minecraft.inventory.IInventory',
    'net.minecraft.world.inventory.AbstractContainerMenu': 'net.minecraft.inventory.Container',
    'net.minecraft.world.inventory.Slot': 'net.minecraft.inventory.Slot',
    'net.minecraft.world.damagesource.DamageSource': 'net.minecraft.util.DamageSource',
    'net.minecraft.ChatFormatting': 'net.minecraft.util.EnumChatFormatting',
    'net.minecraft.server.MinecraftServer': 'net.minecraft.server.MinecraftServer',
    'net.neoforged.api.distmarker.Dist': 'cpw.mods.fml.relauncher.Side',
    'net.neoforged.api.distmarker.OnlyIn': 'cpw.mods.fml.relauncher.SideOnly',
    'net.minecraft.world.entity.vehicle.AbstractMinecart': 'net.minecraft.entity.item.EntityMinecart',
    'net.minecraft.world.entity.vehicle.Minecart': 'net.minecraft.entity.item.EntityMinecartEmpty',
    'net.minecraft.world.entity.vehicle.MinecartChest': 'net.minecraft.entity.item.EntityMinecartChest',
    'net.minecraft.world.entity.vehicle.MinecartFurnace': 'net.minecraft.entity.item.EntityMinecartFurnace',
    'net.minecraft.world.entity.item.PrimedTnt': 'net.minecraft.entity.item.EntityTNTPrimed',
    'net.minecraft.world.entity.item.FallingBlockEntity': 'net.minecraft.entity.item.EntityFallingBlock',
    'net.minecraft.world.entity.decoration.ItemFrame': 'net.minecraft.entity.item.EntityItemFrame',
    'net.minecraft.world.entity.decoration.HangingEntity': 'net.minecraft.entity.EntityHanging',
    'net.minecraft.world.entity.projectile.ThrownPotion': 'net.minecraft.entity.projectile.EntityPotion',
    'net.minecraft.world.entity.projectile.ThrownEgg': 'net.minecraft.entity.projectile.EntityEgg',
    'net.minecraft.world.entity.projectile.SmallFireball': 'net.minecraft.entity.projectile.EntitySmallFireball',
    'net.minecraft.world.entity.projectile.AbstractArrow': 'net.minecraft.entity.projectile.EntityArrow',
    'net.minecraft.world.entity.projectile.AbstractHurtingProjectile':
        'net.minecraft.entity.projectile.EntityFireball',
    'net.minecraft.world.entity.projectile.FireworkRocketEntity': 'net.minecraft.entity.item.EntityFireworkRocket',
    'net.minecraft.world.entity.LightningBolt': 'net.minecraft.entity.effect.EntityLightningBolt',
    'net.minecraft.world.entity.ExperienceOrb': 'net.minecraft.entity.item.EntityXPOrb',
    'net.minecraft.world.entity.TamableAnimal': 'net.minecraft.entity.passive.EntityTameable',
    'net.minecraft.world.entity.npc.AbstractVillager': 'net.minecraft.entity.passive.EntityVillager',
    'net.minecraft.world.entity.animal.Animal': 'net.minecraft.entity.passive.EntityAnimal',
    'net.minecraft.world.entity.animal.Cat': 'net.minecraft.entity.passive.EntityOcelot',
    'net.minecraft.world.entity.animal.Sheep': 'net.minecraft.entity.passive.EntitySheep',
    'net.minecraft.world.entity.animal.Wolf': 'net.minecraft.entity.passive.EntityWolf',
    'net.minecraft.world.entity.animal.SnowGolem': 'net.minecraft.entity.monster.EntitySnowman',
    'net.minecraft.world.entity.animal.horse.Horse': 'net.minecraft.entity.passive.EntityHorse',
    'net.minecraft.world.entity.boss.wither.WitherBoss': 'net.minecraft.entity.boss.EntityWither',
    'net.minecraft.world.entity.monster.Blaze': 'net.minecraft.entity.monster.EntityBlaze',
    'net.minecraft.world.entity.monster.Creeper': 'net.minecraft.entity.monster.EntityCreeper',
    'net.minecraft.world.entity.monster.EnderMan': 'net.minecraft.entity.monster.EntityEnderman',
    'net.minecraft.world.entity.monster.Skeleton': 'net.minecraft.entity.monster.EntitySkeleton',
    'net.minecraft.world.entity.monster.Slime': 'net.minecraft.entity.monster.EntitySlime',
    'net.minecraft.world.entity.monster.Spider': 'net.minecraft.entity.monster.EntitySpider',
    'net.minecraft.world.entity.player.Abilities': 'net.minecraft.entity.player.PlayerCapabilities',
    'net.minecraft.world.level.Explosion': 'net.minecraft.world.Explosion',
    'net.minecraft.world.level.GameRules': 'net.minecraft.world.GameRules',
    'net.minecraft.world.level.chunk.LevelChunk': 'net.minecraft.world.chunk.Chunk',
    'net.minecraft.world.level.chunk.ChunkAccess': 'net.minecraft.world.chunk.Chunk',
    'net.minecraft.world.level.material.Fluid': 'net.minecraftforge.fluids.Fluid',
    'net.minecraft.world.phys.shapes.EntityCollisionContext':
        'com.akashic.modern.world.phys.shapes.CollisionContext',
    'net.minecraft.world.level.block.piston.PistonHeadBlock': 'net.minecraft.block.BlockPistonExtension',
    'net.minecraft.world.Difficulty': 'net.minecraft.world.EnumDifficulty',
    'org.jetbrains.annotations.Nullable': 'javax.annotation.Nullable',
    # O log4j do 1.7.10 tem os mesmos métodos do slf4j que o Create usa.
    'org.slf4j.Logger': 'org.apache.logging.log4j.Logger',
    'com.mojang.logging.LogUtils': 'org.apache.logging.log4j.LogManager',
}
# Imports que somem, com as anotações correspondentes.
DROPPED = {
    'net.minecraft.MethodsReturnNonnullByDefault',
    'javax.annotation.ParametersAreNonnullByDefault',
    'net.minecraft.FieldsAreNonnullByDefault',
    'org.jetbrains.annotations.NotNull',
    'org.jetbrains.annotations.ApiStatus',
    'org.jetbrains.annotations.ApiStatus.Internal',
    'org.jetbrains.annotations.ApiStatus.ScheduledForRemoval',
    'org.jetbrains.annotations.ApiStatus.Experimental',
    'org.jetbrains.annotations.Unmodifiable',
    'org.jetbrains.annotations.UnmodifiableView',
    'com.tterrag.registrate.util.nullness.NonnullType',
    'com.simibubi.create.foundation.mixin.accessor.StateHolderAccessor',
    'org.jetbrains.annotations.UnknownNullability',
}
# Prefixos espelhados em com.akashic.modern.
SHIMS = [
    ('net.minecraft.', ''),
    ('com.mojang.blaze3d.', 'blaze3d.'),
    ('com.mojang.math.', 'math.'),
    ('net.neoforged.neoforge.', 'neoforge.'),
    ('net.neoforged.', 'neoforged.'),
]
# Classes do jogo moderno que viram duas no port: a do 1.7.10 nas referências e a da camada moderna onde o código herda
# dela, constrói uma ou usa o construtor como função.
EXTENDED = {
    'Block': ('ModernBlock', 'com.akashic.modern.world.level.block.ModernBlock'),
    'Item': ('ModernItem', 'com.akashic.modern.world.item.ModernItem'),
    'BlockEntity': ('ModernBlockEntity', 'com.akashic.modern.world.level.block.entity.ModernBlockEntity'),
}
# Classes internas com outro nome no port.
NESTED = [
    (r'\bItem\.Properties\b', 'ItemProperties', 'com.akashic.modern.world.item.ItemProperties'),
    (r'\b(?:Block|BlockBehaviour)\.Properties\b', 'ModernBlock.Properties', EXTENDED['Block'][1]),
    (r'\bBlockBehaviour\b(?!\.)', 'ModernBlock', EXTENDED['Block'][1]),
    (r'\bItem\.TooltipContext\b', 'ItemLogic.TooltipContext', 'com.akashic.modern.world.item.ItemLogic'),
]
# Classe -> pasta em que o nome solto "Properties" aparece importado.
IMPORTS = {
    'net.minecraft.world.level.block.state.BlockBehaviour.Properties':
        'com.akashic.modern.world.level.block.ModernBlock.Properties',
    'net.minecraft.world.level.block.Block.Properties':
        'com.akashic.modern.world.level.block.ModernBlock.Properties',
    'net.minecraft.world.item.Item.Properties': 'com.akashic.modern.world.item.ItemProperties',
    'net.minecraft.world.level.Level.ExplosionInteraction': 'com.akashic.modern.world.level.ExplosionInteraction',
    'net.minecraft.world.item.ArmorItem.Type': 'com.akashic.modern.world.item.ArmorSlots.Type',
    'net.minecraft.world.item.Item.TooltipContext': 'com.akashic.modern.world.item.ItemLogic.TooltipContext',
}
# Chamadas que só servem para gerar os arquivos de dados, que o jar oficial já traz prontos.
DATAGEN_CALLS = ['blockstate', 'loot', 'recipe', 'model', 'setData', 'addMiscData', 'visual', 'defaultModel',
                 'defaultBlockstate', 'defaultLoot', 'defaultLang', 'dataMap']
# Tipos que só existem durante a geração de dados. Todo método, construtor ou classe interna que os declara é retirado.
DATAGEN_TYPES = ('CachedOutput|ConfiguredModel|CreateTag(?:Appender|sProvider)|DataGenContext|DataProvider|ModelFile|PackOutput|RecipeOutput|Registrate(?:Block'
                 'LootTables|Blockstate|ItemModel|Recipe|Tags)\\w*|TagAppender')
# Trocas que só valem para um arquivo.
FILE_RULES = {
    'com/simibubi/create/foundation/block/CopperBlockSet.java': [
        # A receita do bloco principal vem dos dados já gerados.
        (r'\n[ \t]*protected final NonNullBiConsumer<DataGenContext[^;]*;', ''),
        (r'\n[ \t]*this\.mainBlockRecipe = mainBlockRecipe;', ''),
        (r'\n\tpublic CopperBlockSet\([^)]*mainBlockRecipe\) \{[^}]*\}\n', ''),
        (r'NonNullBiConsumer<DataGenContext<Block, \?>, RegistrateRecipeProvider> mainBlockRecipe, ', ''),
        (r'variants, (?:mainBlockRecipe|NonNullBiConsumer\.noop\(\)), ', 'variants, '),
    ],
    'com/simibubi/create/AllShapes.java': [
        # Cabeça de pistão curta virada para cima; o bloco do 1.7.10 não tem estados.
        (r'Blocks\.PISTON_HEAD\.defaultBlockState\(\)[^,]*, UP\)\s*\.setValue\(PistonHeadBlock\.SHORT, true\)\s*\.getShape\(null, null\)',
         'shape(0, 12, 0, 16, 16, 16).add(6, 0, 6, 10, 12, 10).build()'),
    ],
    'com/simibubi/create/foundation/data/WindowGen.java': [
        # Os modelos dos vidros vêm do jar oficial.
        (r',\s*NonNullBiConsumer<DataGenContext<Block, G>, RegistrateBlockstateProvider> stateProvider', ''),
        (r'\n[ \t]*(?:NonNullBiConsumer<DataGenContext|Function<RegistrateBlockstateProvider)[^;=]*=[^;]*;', ''),
        (r', stateProvider(?=[,)])', ''),
        (r'(\w+)::defaultMapColor\b', r'() -> \1.defaultMapColor()'),
    ],
    'com/simibubi/create/content/kinetics/belt/BeltShapes.java': [
        (r'import static [\w.]*Block\.box;\n', ''),
        (r'(?<![\w.])box\(', 'Shapes.box16('),
    ],
    'com/simibubi/create/content/logistics/tunnel/BeltTunnelShapes.java': [
        (r'import static [\w.]*Block\.box;\n', ''),
        (r'(?<![\w.])box\(', 'Shapes.box16('),
    ],
    'com/simibubi/create/content/kinetics/belt/BeltBlock.java': [
        # O 1.7.10 não tem o mundo de depuração.
        (r'\n\t\tif \([^;{]*DebugLevelSource\)\s*return;', ''),
        (r'import [\w.]*DebugLevelSource;\n', ''),
    ],
    'com/simibubi/create/content/kinetics/mechanicalArm/ArmBlockEntity.java': [
        (r'\n\t*ChunkSource chunkSource = level\.getChunkSource\(\);', ''),
        (r'chunkSource\.hasChunk\(', 'level.hasChunk('),
    ],
    'com/simibubi/create/content/trains/entity/Carriage.java': [
        (r'serialisedEntity = (tag\.getCompound\("Entity"\)\s*\.copy\(\))', r'serialisedEntity = (CompoundTag) \1'),
    ],
    'com/simibubi/create/content/contraptions/mounted/MinecartContraptionItem.java': [
        (r'import [\w.]*\.AbstractMinecart\.Type;', 'import com.akashic.modern.world.entity.vehicle.MinecartType;'),
        (r'(?<![\w.])(?:AbstractMinecart\.)?Type\b(?=\.| \w)', 'MinecartType'),
        (r'(\w+)\.getMinecartType\(\)', r'MinecartType.of(\1)'),
        (r'AbstractMinecart\.createMinecart\(([^;]*?\.minecartType, \w+),\s*\w+\)', r'MinecartType.create(\1)'),
    ],
    'com/simibubi/create/foundation/codec/CreateStreamCodecs.java': [
        # Gravar em NBT não pede os registros no 1.7.10.
        (r'BiFunction<C, HolderLookup\.Provider, CompoundTag>', 'java.util.function.Function<C, CompoundTag>'),
        (r'BiFunction<HolderLookup\.Provider, CompoundTag, C>', 'java.util.function.Function<CompoundTag, C>'),
        (r'import (?:java\.util\.function\.BiFunction|net\.minecraft\.core\.HolderLookup);\n', ''),
    ],
    'com/simibubi/create/content/decoration/palettes/PaletteBlockPattern.java': [
        # Os modelos e as receitas vêm do jar oficial.
        (r'\n\tprivate (?:IPatternBlockStateGenerator|NonNullFunction<NonNullSupplier<Block>, NonNullBiConsumer)[^;{]*;', ''),
        (r'\n\t\tpattern\.(?:additionalRecipes|blockStateGenerator) = [^;]*;', ''),
        (r'\.blockStateFactory\(p -> p::\w+\)', ''),
        (r'\n\tpublic IPatternBlockStateGenerator [\s\S]*?\n\t\}\n', ''),
        (r'\n\tpublic void addRecipes[\s\S]*?\n\t\}\n', ''),
        (r'\n\tprivate PaletteBlockPattern blockStateFactory[\s\S]*?\n\t\}\n', ''),
        (r'\n\t// Model generators[\s\S]*?(?=\n\t// Utility)', ''),
        (r'\n\t@FunctionalInterface\n\tstatic interface I\w+\s+extends [\s\S]*?\n\t\}\n', ''),
        (r'import [\w.]*\.ConfiguredModel;\n', ''),
    ],
    'com/simibubi/create/content/decoration/palettes/PalettesVariantEntry.java': [
        (r'\n\t\tREGISTRATE\.addDataGenerator\([^;]*;', ''),
    ],
    'com/simibubi/create/content/decoration/copycat/FilteredBlockAndTintGetter.java': (view := [
        # A luz dos blocos vem pelo mundo de trás.
        (r'\n\t@Override\n\tpublic (?:LevelLightEngine|int getHeight|int getMinBuildHeight)[\s\S]*?\n\t\}\n', ''),
        (r'import [\w.]*\.LevelLightEngine;\n', ''),
        (r'implements BlockAndTintGetter \{', 'implements com.akashic.modern.world.level.BlockView {'),
        (r'(\n\t@Override\n\tpublic BlockEntity getBlockEntity)', r'\n\t@Override\n\tpublic BlockAndTintGetter behind() {\n\t\treturn wrapped;\n\t}\n\1'),
    ]),
    'com/simibubi/create/foundation/utility/worldWrappers/WrappedBlockAndTintGetter.java': view,
    'net/createmod/catnip/nbt/NBTProcessors.java': [
        # As placas do 1.7.10 só guardam letras; não há clique para esconder nelas.
        (r'(UnaryOperator<CompoundTag> signProcessor = data -> )\{\n[\s\S]*?\n\t\};', r'\1data;'),
    ],
    'net/createmod/ponder/api/level/PonderLevel.java': [
        (r'Supplier<ClientLevel> asClientWorld', 'Supplier<WrappedClientLevel> asClientWorld'),
    ],
    'net/createmod/ponder/render/VirtualRenderHelper.java': [
        # Desenho instanciado do Flywheel.
        (r'\n\tprivate static final RendererReloadCache[^;]*;', ''),
        (r'\n\t/\*\*(?:(?!\*/)[\s\S])*\*/\n\tpublic static Model [\s\S]*?\n\t\}\n', ''),
    ],
    'com/simibubi/create/AllMountedDispenseItemBehaviors.java': [
        (r'new FireworkRocketEntity\((context\.world, stack, x, y, z), true\)', r'com.akashic.modern.ext.FireworkExt.shotAtAngle(\1)'),
        # O desenho da bola de fogo do 1.7.10 é sempre o da carga de fogo.
        (r'\n[ \t]*fireball\.setItem\(stack\);[^\n]*', ''),
    ],
    'net/createmod/catnip/placement/PlacementOffset.java': [
        # As conquistas do 1.7.10 não têm gatilho de bloco colocado.
        (r'\n\t\tif \(player instanceof ServerPlayer\)\n\t*CriteriaTriggers[^;]*;\n', ''),
        (r'import [\w.]*\.CriteriaTriggers;\n', ''),
    ],
    'com/simibubi/create/foundation/utility/BlockHelper.java': [
        (r'\n\t\t\} else if \(Mods\.FRAMEDBLOCKS[\s\S]*?;(?=\n\t\t\})', ''),
        (r'import [^;]*FramedBlocksInSchematics;\n', ''),
        # Escreve direto no chunk, como o original, para o trilho não se ajeitar aos vizinhos antes da hora.
        (r'\t\tint idx = chunk\.getSectionIndex[\s\S]*?chunk\.setUnsaved\(true\);', r'''\t\tBlockState old = LevelChunkSection.at(chunk, target.getY())
			.setBlockState(target.getX() & 15, target.getY() & 15, target.getZ() & 15, state, false);'''),
    ],
    'com/simibubi/create/foundation/block/BigOutlines.java': [
        (r'mc\.hitResult = result;', 'mc.objectMouseOver = result.toLegacy();'),
    ],
    'com/simibubi/create/foundation/block/CreateCopperStairBlock.java': (copper := [
        # A camada guarda a resistência na escala do 1.7.10.
        (r'return explosionResistance;', 'return blockResistance / 5;'),
    ]),
    'com/simibubi/create/foundation/block/CreateWeatheringCopperStairBlock.java': copper,
    'com/simibubi/create/foundation/item/TooltipHelper.java': [
        (r'Minecraft\.getInstance\(\)\.getLocale\(\)', 'net.createmod.catnip.platform.CatnipClientServices.CLIENT_HOOKS.getCurrentLocale()'),
    ],
    'com/simibubi/create/foundation/damageTypes/DamageTypeBuilder.java': [
        (r'import [\w.]*\.Combat(?:Entry|Tracker);\n', ''),
    ],
    'com/simibubi/create/foundation/model/BakedModelHelper.java': [
        (r'new SimpleBakedModel\(([^;]*), ItemOverrides\.EMPTY\)', r'SimpleBakedModel.of(\1)'),
        (r'import [\w.]*\.ItemOverrides;\n', ''),
    ],
    'com/simibubi/create/compat/computercraft/ComputerCraftProxy.java': [
        (r'import [^;]*implementation\.ComputerBehaviour;\n', ''),
        (r'\n\t\tMods\.COMPUTERCRAFT[^;]*;', ''),
        (r'\n\tprivate static void registerWithDependency[\s\S]*?\n\t\}\n', ''),
    ],
    'com/simibubi/create/compat/computercraft/AbstractComputerBehaviour.java': [
        (r'import dan200[^;]*;\n', ''),
        (r'\n\tpublic IPeripheral [\s\S]*?\n\t\}\n', ''),
    ],
    'com/simibubi/create/Create.java': [
        # Integrações com mods que não existem no 1.7.10 e geração de dados.
        (r'\n[ \t]*Mods\.(?:CURIOS|INVENTORYSORTER)\.executeIfInstalled\([^;]*;', ''),
        (r'\n[ \t]*modEventBus\.addListener\([^;]*CreateDatagen::\w+\);', ''),
        (r'\n[ \t]*AllTriggers\.register\(\);', ''),
    ],
    'com/simibubi/create/CreateClient.java': [
        (r'\n[ \t]*Mods\.(?:FTBLIBRARY|SODIUM)\.executeIfInstalled\([^;]*;', ''),
        (r'\n[ \t]*(?:PojavChecker|AllInstanceTypes)\.init\(\);', ''),
    ],
    'com/simibubi/create/AllBlockSpoutingBehaviours.java': [
        (r'\n[ \t]*if \(!Mods\.TCONSTRUCT\.isLoaded\(\)\)[\s\S]*?\n\t\t\}(?=\n\t\})', ''),
    ],
    'com/simibubi/create/AllRecipeTypes.java': [
        # Com o construtor aberto por tipo, o Java não escolhe sozinho entre as duas formas da enumeração.
        (r'\((DeployerApplicationRecipe|ManualApplicationRecipe)::new\)', r'((ProcessingRecipe.Factory<ItemApplicationRecipeParams, \1>) \1::new)'),
    ],
    'com/simibubi/create/AllSoundEvents.java': [
        (r'\n[ \t]*public static SoundEntryProvider provider\([^}]*\}\n', ''),
        (r'\n\t(?:public |private )?static class SoundEntryProvider[\s\S]*?\n\t\}\n', '\n'),
    ],
    'com/simibubi/create/foundation/advancement/AllAdvancements.java': [
        (r'import net\.minecraft\.advancements\.Advancement;\n', ''),
        # O 1.7.10 não tem enfeites de armadura.
        (r'AllAdvancements::createArmorTrimmedCardboardChestplate', 'AllItems.CARDBOARD_CHESTPLATE'),
        (r'\n\tprivate static ItemStack createArmorTrimmed[\s\S]*?\n\t\}\n', ''),
        (r'\n\t// Datagen\n[\s\S]*?public static void register\(\) \{\n',
         '\n\tpublic static void register() {\n\t\tCreateAdvancement.registerAll(ENTRIES);\n'),
    ],
    'com/simibubi/create/AllBlocks.java': [
        (r'(CopperBlockSet\.DEFAULT_VARIANTS), \(c, p\) -> \{[^}]*\}', r'\1'),
    ],
    'com/simibubi/create/content/redstone/displayLink/source/ScoreboardDisplaySource.java': [
        (r'sLevel\.getScoreboard\(\)\s*\.listPlayerScores\(objective\)', 'com.akashic.modern.world.scores.Scores.list(sLevel.getScoreboard(), objective)'),
        (r'score\.value\(\)', 'score.getScorePoints()'),
        (r'score\.owner\(\)', 'score.getPlayerName()'),
    ],
    'com/simibubi/create/content/redstone/displayLink/source/StatTrackingDisplaySource.java': [
        (r'scoreboard\.addObjective\(name, [^;]*;', 'com.akashic.modern.world.scores.Scores.addDummy(scoreboard, name, getObjectiveDisplayName());'),
        (r'scoreboard\.getOrCreatePlayerScore\(ScoreHolder\.forNameOnly\(s\.getScoreboardName\(\)\), objective\)\s*\.set\(',
         'scoreboard.func_96529_a(s.getScoreboardName(), objective)\n\t\t\t\t.setScorePoints('),
    ],
    'com/simibubi/create/content/contraptions/Contraption.java': [
        # As vilas do 1.7.10 não têm pontos de interesse.
        (r"\n\n\t\t\t// when the blockstate is set to air, the block's POI[\s\S]*?\n\t\t\t\t\}\);\n(?=\n\t\t\tworld\.markAndNotifyBlock)", '\n'),
        (r'\n\t\tif \(PoiTypes\.forState\(info\.state\(\)\)\s*\.isPresent\(\)\)\s*return false;', ''),
    ],
    # Mods que não existem no 1.7.10.
    'com/simibubi/create/content/contraptions/actors/harvester/HarvesterMovementBehaviour.java': [
        (r'\n\t\t\tif \([^;{]*Mods\.FARMERSDELIGHT\.isLoaded\(\)\) \{[^}]*\}\n', ''),
        (r'import [^;]*FarmersDelightCompat;\n', ''),
    ],
    'com/simibubi/create/content/schematics/requirement/ItemRequirement.java': [
        (r' else if \((?:[\w.]*\.)?Mods\.FRAMEDBLOCKS\.contains\(block\)\) \{[^}]*\}', ''),
        (r'import [^;]*FramedBlocksInSchematics;\n', ''),
    ],
    'com/simibubi/create/content/kinetics/saw/TreeCutter.java': [
        (r'return Mods\.DYNAMICTREES\.runIfInstalled\(\(\) -> \(\) -> DynamicTree\.isDynamicBranch\(startBlock\)\)\s*\.orElse\(false\);', 'return false;'),
        (r'\n\t\tif \(canDynamicTreeCutFrom\(startBlock\)\)\s*return Mods\.DYNAMICTREES[^;]*;', ''),
        (r'import [^;]*\.DynamicTree;\n', ''),
    ],
    # O mapa dos trens entra com a frente das integrações, no JourneyMap e no Xaero do 1.7.10.
    'com/simibubi/create/compat/trainmap/TrainMapEvents.java': [
        (r'\n\t\tif \(Mods\.\w+\.isLoaded\(\)\)\s*\w+TrainMap\.\w+\([^;]*;', ''),
    ],
    'com/simibubi/create/compat/trainmap/TrainMapManager.java': [
        (r'if \(Mods\.XAEROWORLDMAP[\s\S]*?\} else \{\s*tick\(playerDimension\);\s*\}', 'tick(playerDimension);'),
    ],
    # A busca junto com a do NEI também é da frente das integrações.
    'com/simibubi/create/content/logistics/stockTicker/StockKeeperRequestScreen.java': [
        (r'\n\t\tif \(Mods\.JEI\.isLoaded\(\)\) \{[^}]*CreateJEI[^}]*\}', ''),
        (r'\n\t\tif \(!Mods\.JEI\.isLoaded\(\)\)\s*return;\s*SearchSyncMode mode[\s\S]*?\n\t\t\}(?=\n\t\})', ''),
        (r'import (?:mezz|[^;]*\.CreateJEI)[^;]*;\n', ''),
    ],
    'com/simibubi/create/content/kinetics/waterwheel/WaterWheelStructuralBlock.java': [
        (r'manager\.crack\((.*), bhr\.getDirection\(\)\);',
         r'com.akashic.modern.client.particle.BlockDestroyEffects.crack(manager, \1, bhr.getDirection());'),
    ],
    'com/simibubi/create/infrastructure/ponder/AllCreatePonderScenes.java': [
        (r'DeferredHolder\.create\((Registries\.BLOCK, BuiltInRegistries)', r'ResourceKey.create(\1'),
        (r'import [^;]*\.DeferredHolder;\n', 'import net.minecraft.resources.ResourceKey;\n'),
    ],
    # Block já tem um getMaterial no 1.7.10.
    'com/simibubi/create/content/trains/track/ITrackBlock.java': (material := [
        (r'\b(track(?:Block)?\.|(?<![\w.]))getMaterial\(\)', r'\1getTrackMaterial()'),
    ]),
    'com/simibubi/create/content/trains/track/TrackBlock.java': material,
    'com/simibubi/create/content/trains/track/TrackMaterial.java': material,
}


def in_steps(m):
    """Cada chamada solta de um método de inicialização vira um passo que pode falhar sozinho; ver a classe Steps."""
    def step(call):
        name = re.sub(r'\(.*', '', call[2]) if 'addListener' not in call[2] else call[2].split('(', 1)[1][:-1].replace('"', '')
        return f'{call[1]}com.simibubi.create.port.Steps.run("{name}", () -> {call[2]});'
    return m[1] + re.sub(r'^(\t{2,3})((?!return|super|throw|this)[\w.]+\([^;{\n]*\));$', step, m[2], flags=re.M) + m[3]


for name, methods in {
        'com/simibubi/create/Create.java': 'onCtor|init|onRegister',
        'com/simibubi/create/CreateClient.java': 'onCtorClient|clientInit'}.items():
    FILE_RULES[name].append((rf'(\n\tpublic static void (?:{methods})\([^)]*\) \{{\n)([\s\S]*?)(\n\t\}}\n)', in_steps))
# Arquivos que o port não usa.
SKIPPED = re.compile(r"""
    com/simibubi/create/(?:
        compat/(?:computercraft/implementation|curios|dynamictrees|farmersdelight|framedblocks|ftb|inventorySorter|jei/(?!ConversionRecipe)|pojav|sodium|tconstruct)/?
      | compat/trainmap/(?:FTB|Journey|Xaero)
      | foundation/(?:mixin|pack)/
      | foundation/advancement/(?:AllTriggers|CriterionTriggerBase|SimpleCreateTrigger)
      | foundation/data/(?:recipe/(?!CommonMetal|Mods)|AssetLookup|BlockStateGen|CreateDatamap|DamageTypeTagGen
            |DirectionalAxis|ModelGen|RuntimeData|SimpleDatagen|SpecialBlockStateGen)
      | infrastructure/(?:data|gametest)/
      | api/data/(?:TrainHatInfoProvider|recipe/(?!DatagenMod))
      | content/.*Generator\.java$
      | content/.*Visual\.java$
      # Desenho instanciado do Flywheel; ver src/create/manual/dev/engine_room.
      | content/(?:contraptions/actors/(?:ActorInstance|psi/PIInstance)|fluids/Fluid(?:Mesh|Instance)
            |kinetics/base/RotatingInstance|processing/burner/Scroll(?:Transformed)?Instance|trains/bogey/BogeyVisualizer)
      | foundation/(?:render/(?:AllInstanceTypes|SpecialModels)|utility/flywheel/)
      | content/decoration/copycat/SpecialCopycatPanelBlockState
      # Mundos de versões antigas do Create em jogos mais novos.
      | infrastructure/RemapHelper
      | foundation/virtualWorld/Virtual(?:Chunk\w*|LevelEntityGetter)
      | foundation/utility/DataFixerHelper
    )
  | net/createmod/catnip/levelWrappers/
  | net/createmod/ponder/mixin/
""", re.X)
# Expressões que o código original usa para o Minecraft do cliente.
MC = r'(\bMinecraft\.getMinecraft\(\)\s*\.\s*|\b(?:mc|MC|minecraft)\s*\.\s*)'
# Expressões que dão os registros do mundo, como em level().registryAccess().
REGISTRIES = (r'registries|(?:\w+(?:\([^()]*\))?\s*\.\s*)*(?:registryAccess|getHolderLookupProvider)\(\)'
              r'|GlobalRegistryAccess\.get(?:OrThrow)?\(\)'
              r'|(?:\w+\s*\.\s*)*(?:context|ctx)\s*\.\s*registries\(\)')
# Trocas dentro do código, depois dos nomes de classe.
CODE = [
    # Antes de tudo, porque pode estar no meio de um tipo que as regras de baixo procuram.
    (r'@(?:NotNull|NonnullType|Unmodifiable|UnmodifiableView)\s+', ''),
    (r'^[ \t]*@(?:ApiStatus\.)?Experimental\n', ''),
    # Quem fala com computadores no 1.7.10 é o OpenComputers, que não entra por capacidade.
    (r'\n(\t+)if \(Mods\.COMPUTERCRAFT\.isLoaded\(\)\) \{\n\s*event\.registerBlockEntity\([\s\S]*?\n\1\}', ''),
    # A anotação do Java 8 da época não vale dentro de um tipo.
    (r'(?<=[<>,])(\s*)@Nullable ', r'\1'),
    (r'\bResourceLocation\.fromNamespaceAndPath\(', 'new ResourceLocation('),
    # A classe da camada só guarda as cores; o tipo delas é o do 1.7.10.
    (r'(?<![\w.])MapColor\b(?!\.|;)', 'net.minecraft.block.material.MapColor'),
    # Block já tem uma classe interna com esse nome, que nas subclasses ganharia do import.
    (r'(?<![\w.])SoundType\b', 'com.akashic.modern.world.level.block.SoundType'),
    (r'\bResourceLocation\.(?:parse|tryParse|withDefaultNamespace)\(', 'new ResourceLocation('),
    (r'\.isClientSide\(\)', '.isRemote'),
    (r'\.isClientSide\b', '.isRemote'),
    (r'\blevel\.random\b', 'level.rand'),
    (r'\blevel\.getRandom\(\)', 'level.rand'),
    (r'\bworld\.random\b', 'world.rand'),
    (r'\bworld\.getRandom\(\)', 'world.rand'),
    (r'\bRandom\.create\(', 'new Random('),
    (r'\bItemStack\.EMPTY\b', 'ItemStacks.EMPTY'),
    (r'\bItemStack\.(isSameItemSameComponents|isSameItem|matches)\(', r'ItemStacks.\1('),
    (r'\bBlock\.box\(', 'Shapes.box16('),
    (r'\bWorld\.isInSpawnableBounds\(', 'LevelExt.isInSpawnableBounds('),
    (r'(?<![\w.])(?:Block\.)?(UPDATE_(?:ALL|CLIENTS|IMMEDIATE|INVISIBLE|KNOWN_SHAPE|MOVE_BY_PISTON|NEIGHBORS|NONE|SUPPRESS_DROPS)\w*)', r'LevelExt.\1'),
    (r'\bJsonParser\.parseString\(', 'new JsonParser().parse('),
    (r'(\bMinecraft\.getInstance\(\)\s*\.getLanguageManager\(\)\s*)\.getSelected\(\)', r'\1.getCurrentLanguage().getLanguageCode()'),
    # As receitas aparecem no NEI, que a frente das integrações escreve; as da linha de montagem voltam com ela.
    (r'\n(?:\t@Override\n)?\t(?:public )?Supplier<Supplier<SequencedAssemblySubCategory>> getJEISubCategory\(\)(?:;| \{[\s\S]*?\n\t\})\n', ''),
    (r'^import [^;]*\.SequencedAssemblySubCategory;\n', ''),
    # Registros: o 1.7.10 não precisa deles para ler ou gravar NBT.
    (rf'(?:,\s*|(?<=\())(?:{REGISTRIES})(?=\s*\))', ''),
    (rf'(?<=[(,])(\s*)(?:{REGISTRIES}),\s*', r'\1'),
    (r'\b(\w+)\s*->\s*null\b', r'\1 -> null'),
    (r'@OnlyIn\((?:value\s*=\s*)?(?:Dist|Side)\.CLIENT\)', '@SideOnly(Side.CLIENT)'),
    # Cliente: o 1.7.10 guarda as mesmas coisas em campos com outro nome.
    (r'\bMinecraft\.getInstance\(\)', 'Minecraft.getMinecraft()'),
    (r'\bMinecraft::getInstance\b', 'Minecraft::getMinecraft'),
    (rf'{MC}level\b(?!\()', r'\1theWorld'),
    (rf'{MC}player\b(?!\()', r'\1thePlayer'),
    (rf'{MC}font\b(?!\()', r'\1fontRenderer'),
    (rf'{MC}options\b(?!\()', r'\1gameSettings'),
    (rf'{MC}screen\b(?!\()', r'\1currentScreen'),
    (rf'{MC}gameMode\b(?!\()', r'\1playerController'),
    (rf'{MC}cameraEntity\b(?!\()', r'\1renderViewEntity'),
    (rf'{MC}hitResult\b(?!\()', r'\1getHitResult()'),
    (rf'{MC}gameRenderer\b(?!\()', r'\1getGameRenderer()'),
    (rf'{MC}particleEngine\b(?!\()', r'\1effectRenderer'),
    (rf'{MC}setScreen\(', r'\1displayGuiScreen('),
    # NBT: valueOf virou construtor.
    (r'\b(NBTTag(?:String|Int|Float|Double|Byte|Long|Short))\.valueOf\(', r'new \1('),
    # Campos de entidade com outro nome.
    (r'\btickCount\b', 'ticksExisted'),
    (r'\bhurtMarked\b', 'velocityChanged'),
    (r'\bxo\b', 'prevPosX'), (r'\byo\b', 'prevPosY'), (r'\bzo\b', 'prevPosZ'),
    (r'\bxOld\b', 'lastTickPosX'), (r'\byOld\b', 'lastTickPosY'), (r'\bzOld\b', 'lastTickPosZ'),
    (r'\byRotO\b', 'prevRotationYaw'), (r'\bxRotO\b', 'prevRotationPitch'),
    (r'\bnoPhysics\b', 'noClip'),
    (r'\binvulnerableTime\b', 'hurtResistantTime'),
    (r'\bhorizontalCollision\b', 'isCollidedHorizontally'),
    (r'\bgetBoundingBox\(\)', 'getBoundingBoxAABB()'),
    # Jogador
    (r'\bcontainerMenu\b(?!\()', 'openContainer'),
    (r'(?<=[aA]bilities\(\)\.)instabuild\b', 'isCreativeMode'),
    (r'(?<=[aA]bilities\(\)\.)flying\b', 'isFlying'),
    (r'(?<=[aA]bilities\(\)\.)mayfly\b', 'allowFlying'),
    (r'(?<=[aA]bilities\(\)\.)mayBuild\b', 'allowEdit'),
    (r'(?<=[iI]nventory\(\)\.)selected\b', 'currentItem'),
    (r'\b(inv|inventory|playerInventory)\.selected\b', r'\1.currentItem'),
    (r'\bInventory\.(getSelectionSize|isHotbarSlot)\(', r'InventoryExt.\1('),
    (r'\bInventoryPlayer\.(getSelectionSize|isHotbarSlot)\(', r'InventoryExt.\1('),
    (r'\b(font|fontRenderer)\.lineHeight\b', r'\1.FONT_HEIGHT'),
    # Nomes que o 1.7.10 já usa para outra coisa.
    (r'\bgetRenderBoundingBox\(\)', 'getRenderBounds()'),
    (r'\bgetBreakSound\(\)', 'breakSound()'),
    (r'\bkill\(\)', 'killEntity()'),
    (r'\bteleportTo\(', 'moveAndSync('),
    (r'\bgetPosition\((?=[^)])', 'getPositionAt('),
    (r'(?<=[\w)])\.random\b(?!\()', '.rand'),
    (r'\bItem\.(ABSOLUTE_MAX_STACK_SIZE|DEFAULT_MAX_STACK_SIZE)\b', r'ItemStacks.\1'),
    (r'\bItemStack\.(parseOptional|parse|hashItemAndComponents)\(', r'ItemStacks.\1('),
    (r'\bnew ItemStack\(', 'ItemStacks.of('),
    (r'\bBlock\.(popResource|popResourceFromFace|dropResources|getDrops|getId|isShapeFullBlock|isFaceFull'
     r'|canSupportCenter|canSupportRigidBlock|updateFromNeighbourShapes|shouldRenderFace|byItem|stateById|pushEntitiesUp)\(',
     r'BlockLogic.\1('),
    (r'\bStateDefinition\.Builder<[^<>]*>', 'StateDefinition.Builder'),
    (r'\bBuilder<Block, BlockState>', 'Builder'),
    # Blocos do jogo original usados só como fonte de dureza, som e cor.
    (r'\b(initialProperties\(\(\) -> |ofFullCopy\()Blocks\.', r'\1BlockTemplates.'),
    # Sobra de cadeias de datagen removidas.
    (r'(?<=[;{}])(\n+)[ \t]*(?!(?:return|break|continue|yield)\b)[a-z]\w*;\n', r'\1'),
    (r'(\)\n[ \t]*)(?!(?:return|break|continue|yield)\b)[a-z]\w*;\n', r'\1{}\n'),
    # O tipo do bloco registrado é o declarado, e não o da classe da camada.
    (r'\b(REGISTRATE|registrate|r|reg)(\s*\.)(block|item)(?=\((?:[^()]|\([^()]*\))*?, Modern(Block|Item)::new\))',
     r'\1\2<\4>\3'),
    (r'\.transform\(BracketGenerator\.itemModel\([^)]*\)\)', '.build()'),
    (r'\bStateDefinition<[^<>]*>', 'StateDefinition'),
    (r'\bprotected ((?:ItemInteractionResult useItemOn|boolean isPathfindable|InteractionResult useWithoutItem)\()',
     r'public \1'),
    (r'\bSide\.DEDICATED_SERVER\b', 'Side.SERVER'),
    (r'^\s*@(?:MethodsReturnNonnullByDefault|ParametersAreNonnullByDefault|FieldsAreNonnullByDefault)\s*\n', ''),
    (r'^\s*@(?:Internal|ScheduledForRemoval)(?:\([^)]*\))?\s*\n', ''),
    (r'@UnknownNullability\s+', ''),
    (r'^\s*@ApiStatus\.\w+(?:\([^)]*\))?\s*\n', ''),
]
# Codec de bloco: existe só para o formato de dados moderno. Os outros MapCodec leem receitas, filtros e entidades.
BLOCK_CODEC = [
    (r'\n[ \t]*public static final MapCodec<[^;]*;\n', '\n'),
    (r'\n[ \t]*@Override\n[ \t]*(?:protected|public)[^\n]*MapCodec<[^{]*codec\(\)\s*\{[^}]*\}\n', '\n'),
]


# Classes da camada que as trocas acima fazem aparecer no código e que precisam de import.
NEEDS = {
    'ItemProperties': 'com.akashic.modern.world.item.ItemProperties',
    'ItemStacks': 'com.akashic.modern.world.item.ItemStacks',
    'LevelExt': 'com.akashic.modern.ext.LevelExt',
    'InventoryExt': 'com.akashic.modern.ext.InventoryExt',
    'BlockTemplates': 'com.akashic.modern.world.level.block.BlockTemplates',
    'BlockLogic': 'com.akashic.modern.world.level.block.BlockLogic',
    'Shapes': 'com.akashic.modern.world.phys.shapes.Shapes',
    'RegistryAccess': 'com.akashic.modern.core.RegistryAccess',
}


# Cada frente de trabalho acrescenta as suas regras em dev/regras/<frente>.txt, para que duas frentes não mexam nas
# mesmas linhas deste arquivo. O formato está em dev/regras/LEIA-ME.txt.
for rules in sorted((pathlib.Path(__file__).resolve().parent / 'regras').glob('*.txt')):
    for line in rules.read_text('utf-8').splitlines():
        if not line.strip() or line.startswith('#'):
            continue
        if line.startswith('troca '):
            pattern, new = line[len('troca '):].split(' => ', 1)
            CODE.append((pattern, new.strip()))
        elif line.startswith('herda '):
            modern, layer = (part.strip() for part in line[len('herda '):].split('=', 1))
            EXTENDED[modern.rsplit('.', 1)[1]] = (layer.rsplit('.', 1)[1], layer)
        elif line.startswith('remove '):
            DROPPED.add(line[len('remove '):].strip())
        elif line.startswith('importa '):
            name, fqn = (part.strip() for part in line[len('importa '):].split('=', 1))
            NEEDS[name] = fqn
        else:
            modern, legacy = (part.strip() for part in line.split('=', 1))
            CLASSES[modern] = legacy


def shim(fqn):
    """Nome da classe na camada moderna e se ela já foi escrita."""
    for prefix, sub in SHIMS:
        if fqn.startswith(prefix):
            parts = (sub + fqn[len(prefix):]).split('.')
            exists = any((base / '/'.join(parts[:n])).with_suffix('.java').exists()
                         for base in MODERN for n in range(len(parts), 0, -1) if parts[n - 1][0].isupper())
            return 'com.akashic.modern.' + '.'.join(parts), exists
    return None, False


def package_path(source):
    m = re.search(r'^package\s+([\w.]+);', source, re.M)
    return m.group(1).replace('.', '/') if m else None


def closing(text, start):
    """Posição do parêntese ou chave que fecha o que abre em start, sem se enganar com textos e comentários."""
    opening = text[start]
    closer = ')' if opening == '(' else '}'
    depth, i = 0, start
    while i < len(text):
        c = text[i]
        if c in '"\'':
            i += 1
            while text[i] != c:
                i += 2 if text[i] == '\\' else 1
        elif text.startswith('//', i):
            i = text.index('\n', i)
        elif text.startswith('/*', i):
            i = text.index('*/', i) + 1
        elif c == opening:
            depth += 1
        elif c == closer:
            depth -= 1
            if depth == 0:
                return i
        i += 1
    raise ValueError('parêntese sem par')


def strip_datagen(source):
    """Tira das declarações as chamadas de geração de dados."""
    if 'tterrag' not in source and 'registrate' not in source.lower():
        return source
    call = re.compile(r'\s*\.(?:' + '|'.join(DATAGEN_CALLS) + r')\(')
    pos = 0
    while m := call.search(source, pos):
        end = closing(source, m.end() - 1)
        source = source[:m.start()] + source[end + 1:]
        pos = m.start()
    # customItemModel só gera o modelo do item e termina a declaração dele.
    item = re.compile(r'\.transform\((?:ModelGen\.)?customItemModel\(')
    pos = 0
    while m := item.search(source, pos):
        end = closing(source, m.start() + len('.transform'))
        source = source[:m.start()] + '.build()' + source[end + 1:]
        pos = m.start()
    return source


def strip_datagen_members(source, types=DATAGEN_TYPES):
    """Tira os membros cuja declaração menciona um tipo da geração de dados."""
    source = re.sub(r' implements DataProvider(?= \{)', '', source)
    prefix = r'\n(?:[ \t]*(?:/\*\*(?:(?!\*/)[\s\S])*\*/|@\w+(?:\([^)\n]*\))?)[ \t]*\n)*[ \t]+'
    method = re.compile(prefix + r'(?!return\b|else\b|new\b)(?:[\w@][\w.<>\[\]?,& ]*?[ \t]+)?\w+\((?P<args>[^;{}=]*?)\)(?:\s*throws [\w, ]+)?\s*[{;]')
    nested = re.compile(prefix + r'(?:\w+ )*class (?P<args>[^{;]*)\{')
    for pattern in (method, nested):
        pos = 0
        while m := pattern.search(source, pos):
            header = m.group(0)
            named = re.search(rf'\b(?:{types})\b[^,()]*\s\w+\s*(?:,|$)', m.group('args')) if pattern is method \
                else re.search(rf'\b(?:{types})\b', m.group('args'))
            returned = pattern is method and re.search(rf'\b(?:{types})\b[^(]*\(', header.split('*/')[-1])
            if '->' in header or not (named or returned):
                pos = m.end() - 1
                continue
            end = closing(source, m.end() - 1) if header.endswith('{') else m.end() - 1
            source = source[:m.start()] + source[end + 1:]
            pos = m.start()
    return source


def drop_unused(imports, body):
    """Tira os imports que o código restante não usa mais."""
    kept = []
    for line in imports.splitlines(True):
        m = re.match(r'import (?:static )?[\w.]+\.(\w+);', line)
        if m and not re.search(rf'\b{m.group(1)}\b', body):
            continue
        kept.append(line)
    return ''.join(kept)


def strip_visuals(source):
    """Tira os métodos e classes internas que só servem ao desenho instanciado do Flywheel."""
    pattern = (r'\n(?:[ \t]*(?:/\*\*(?:(?!\*/)[\s\S])*\*/|@\w+(?:\([^)]*\))?)[ \t]*\n)*[ \t]*(?:public |default |@Nullable )*'
               r'(?:static class Visual|(?:Actor|Bogey)Visual createVisual\([^)]*\))\s*\{')
    while m := re.search(pattern, source):
        source = source[:m.start()] + '\n' + source[closing(source, m.end() - 1) + 1:]
    source = re.sub(r', \w+BogeyVisual\.\w+::new', '', source)
    return source.replace('SizeRenderer(BogeyRenderer renderer, BogeyVisualizer visualizer)', 'SizeRenderer(BogeyRenderer renderer)')


def drop_registries(body):
    """Tira os parâmetros com os registros do mundo, que no 1.7.10 são globais, e quem os passa adiante."""
    body = re.sub(r'\bHolderLookup\.@\w+ Provider\b', 'HolderLookup.Provider', body)
    declared = r'(?:final\s+)?(?:@\w+\s+)?(?:(?:HolderLookup\.)?Provider|RegistryAccess)\s+(\w+)'
    names = {m.group(1) for m in re.finditer(rf'(?<=[(,])\s*{declared}(?=\s*[,)])', body)}
    names |= {m.group(1) for m in re.finditer(rf'^\s*{declared} = [^;]*;', body, re.M)}
    if not names:
        return body
    body = re.sub(rf'^\s*{declared} = [^;]*;\n', '', body, flags=re.M)
    body = re.sub(rf',\s*{declared}(?=\s*[,)])', '', body)
    body = re.sub(rf'(?<=\()\s*{declared}(?:,\s*|(?=\)))', '', body)
    name = '|'.join(sorted(names))
    body = re.sub(rf',\s*(?:{name})(?=\s*[,)])', '', body)
    body = re.sub(rf'(?<=[(,])\s*(?:{name})(?:,\s*|(?=\)))', '', body)
    return re.sub(rf'(?<![\w.])(?:{name})\.', 'RegistryAccess.GLOBAL.', body)


def qualified(m):
    """Troca um nome completo de classe no meio do código."""
    fqn = m.group(0)
    if fqn in CLASSES:
        return CLASSES[fqn]
    return shim(fqn)[0]


def split_extended(body, imports):
    """Troca pela classe da camada moderna os usos que não podem ser a do 1.7.10."""
    for name, (new, fqn) in EXTENDED.items():
        if not re.search(rf'^import net\.minecraft\..*\.{name};', imports, re.M):
            continue
        # O "extends" da própria classe, e não o de um parâmetro de tipo dela.
        body = re.sub(rf'(\b(?:class|record)\s+\w+(?:<(?:[^<>{{]|<[^<>{{]*>)*>)?\s+extends\s+){name}\b(?!\.)', rf'\1{new}', body)
        if name != 'BlockEntity':
            body = re.sub(rf'(?<![\w.]){name}::new\b', f'{new}::new', body)
            body = re.sub(rf'\bnew {name}\(', f'new {new}(', body)
    return body


def port(source, path=''):
    missing, renames, extra = [], {}, set()
    if path.endswith('BlockEntity.java'):
        # TileEntity já tem um invalidate, que na camada é o fim da remoção.
        source = re.sub(r'\binvalidate\(\)', 'onInvalidated()', source)
        # O campo que diz se a entidade saiu do mundo é o tileEntityInvalid.
        if not re.search(r'\b(?:boolean|BlockEntityBehaviour) remove\b', source):
            source = re.sub(r'(?<![\w.:])(?:this\.)?remove\b(?!\s*\()(?=\s*[;)=&|])', 'tileEntityInvalid', source)
    source = strip_visuals(strip_datagen(source))
    for pattern, new in FILE_RULES.get(path, []):
        source = re.sub(pattern, new, source)
    # A geração de mundo do port chama os bootstrap; o resto dos registros vem dos JSON.
    source = strip_datagen_members(source, DATAGEN_TYPES if '/worldgen/' in path else DATAGEN_TYPES + '|BootstrapContext')
    first = re.search(r'^import ', source, re.M)
    if first:
        cut = [m for m in re.finditer(r'^import .*\n', source, re.M)][-1].end()
        source = drop_unused(source[:cut], source[cut:]) + source[cut:]

    own_names = {m[2]: CLASSES.get(m[1]) or shim(m[1])[0] or m[1] for m in re.finditer(r'^import ([\w.]+\.(\w+));', source, re.M)}

    def on_import(m):
        static, fqn = m.group(1) or '', m.group(2)
        if fqn in DROPPED or fqn.startswith(('com.tterrag.registrate.providers', 'com.simibubi.create.foundation.data.ModelGen',
                'com.simibubi.create.foundation.data.AssetLookup', 'com.simibubi.create.foundation.data.BlockStateGen')) or fqn.endswith(('.BracketGenerator', '.BlockBehaviour')):
            return ''
        if fqn in IMPORTS:
            return f'import {static}{IMPORTS[fqn]};\n'
        base, member = (fqn.rsplit('.', 1) if static else (fqn, None))
        if base in CLASSES:
            new = CLASSES[base]
            old_name, new_name = base.rsplit('.', 1)[1], new.rsplit('.', 1)[1]
            if old_name != new_name and own_names.get(new_name, new) != new and not static:
                # MobEffect é Potion no 1.7.10, e o jogo moderno tem outra Potion. O nome inteiro separa as duas.
                renames[old_name] = new
                return ''
            if old_name != new_name:
                renames[old_name] = new_name
            return f'import {static}{new}{"." + member if member else ""};\n'
        for outer, new in CLASSES.items():
            if fqn.startswith(outer + '.') and not static:
                missing.append(fqn)
                return m.group(0)
        new, exists = shim(fqn)
        if new:
            if not exists:
                missing.append(fqn)
            return f'import {static}{new};\n'
        return m.group(0)

    first = re.search(r'^import ', source, re.M)
    if first:
        cut = [m for m in re.finditer(r'^import .*\n', source, re.M)][-1].end()
        head, body = source[:cut], split_extended(source[cut:], source[:cut])
        head = re.sub(r'^(import [^;]*;)[ \t]*//.*$', r'\1', head, flags=re.M)
        if re.search(r'\.(?:HolderLookup(?:\.Provider)?|RegistryAccess);', head):
            body = drop_registries(body)
        body = re.sub(r'\bnet\.(?:minecraft|neoforged)(?:\.[a-z_0-9]+)+\.[A-Z]\w*', qualified, body)
        for pattern, new, fqn in NESTED:
            body, n = re.subn(pattern, new, body)
            if n:
                extra.add(f'import {fqn};\n')
        for name, (new, fqn) in EXTENDED.items():
            if re.search(rf'\b{new}\b', body):
                extra.add(f'import {fqn};\n')
        source = head + body
    out = re.sub(r'^import\s+(static\s+)?([\w.*]+);[ \t]*\n', on_import, source, flags=re.M)
    head = list(re.finditer(r'^import .*\n', out, re.M))
    cut = head[-1].end() if head else re.search(r'^package .*\n', out, re.M).end()
    imports, body = out[:cut], out[cut:]
    for old, new in sorted(renames.items(), key=lambda kv: -len(kv[0])):
        body = re.sub(rf'(?<![\w.]){old}\b(?!\s*\()|(?<=new ){old}\b', new, body)
    rules = CODE + BLOCK_CODEC if re.search(r'\b(?:simpleCodec\(|propertiesCodec\(\))', body) else CODE
    for pattern, new in rules:
        body = re.sub(pattern, new, body, flags=re.M)
    # Item.Properties chega por herança nas subclasses de Item; na camada ela é uma classe solta.
    if re.search(r'\bclass \w+[^{;]*? extends \w*Item\b', body) and not re.search(r'^import .*\.Properties;', imports, re.M):
        body = re.sub(r'(?<![\w.])Properties\b(?!\s*\{)', 'ItemProperties', body)
    for name, fqn in NEEDS.items():
        if re.search(rf'\b{name}\b' if name == 'ItemProperties' else rf'(?<![\w.]){name}(?:[.<]|\) ?\w| \w+ =)', body) and f' {fqn};' not in imports:
            extra.add(f'import {fqn};\n')
    lines = [l for l in imports.splitlines(True)]
    seen, kept = set(), []
    for l in lines:
        if l.startswith('import '):
            if l in seen:
                continue
            seen.add(l)
        kept.append(l)
    imports = re.sub(r'\n{3,}', '\n\n', ''.join(kept) + ''.join(sorted(e for e in extra if e not in seen)))
    return imports + body, missing


def files(paths):
    for p in map(pathlib.Path, paths):
        yield from sorted(p.rglob('*.java')) if p.is_dir() else [p]


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument('paths', nargs='+')
    ap.add_argument('--check', action='store_true')
    ap.add_argument('--force', action='store_true')
    args = ap.parse_args()
    missing = collections.defaultdict(list)
    for f in files(args.paths):
        source = f.read_text('utf-8').replace('\r\n', '\n')
        folder = package_path(source)
        if folder is None or f.name == 'package-info.java' or SKIPPED.match(f'{folder}/{f.name}'):
            continue
        target = OUT / folder / f.name
        if (MANUAL / folder / f.name).exists():
            target.unlink(missing_ok=True)
            continue
        text, absent = port(source, f'{folder}/{f.name}')
        for a in absent:
            missing[a].append(f.stem)
        if args.check:
            continue
        if target.exists() and not args.force:
            print(f'já existe, mantido: {target.relative_to(ROOT)}')
            continue
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_text(text, 'utf-8')
        print(target.relative_to(ROOT))
    if missing:
        print('\nsem equivalente:', file=sys.stderr)
        for name, users in sorted(missing.items(), key=lambda kv: -len(kv[1])):
            print(f'  {len(users):3} {name}  ({", ".join(users[:4])})', file=sys.stderr)


if __name__ == '__main__':
    main()
