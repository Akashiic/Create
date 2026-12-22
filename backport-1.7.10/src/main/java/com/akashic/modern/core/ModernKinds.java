package com.akashic.modern.core;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.launchwrapper.IClassTransformer;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.tree.ClassNode;

/**
 * Faz os blocos, itens e blocos de entidade do jogo responderem ao {@code instanceof} com o nome moderno: acrescenta à
 * classe do 1.7.10 a interface da camada que faz o papel da classe do 1.21. As interfaces só têm constantes, métodos
 * prontos e métodos que a classe já tinha, então ela não ganha código nenhum. É uma tabela em vez de um mixin vazio para
 * cada classe.
 */
public class ModernKinds implements IClassTransformer {

    private static final String BLOCKS = "com/akashic/modern/world/level/block/";
    private static final String ITEMS = "com/akashic/modern/world/item/";
    private static final String BLOCK_ENTITIES = BLOCKS + "entity/";

    /**
     * Uma linha por classe: o nome dela e os papéis que recebe. Os que começam com {@code kind/} são os que a camada
     * também tem como classe. Basta a classe mais alta, porque as filhas herdam.
     */
    private static final Map<String, List<String>> KINDS = parse("net.minecraft.block.", BLOCKS, """
        BlockAir AirBlock
        BlockAnvil AnvilBlock
        BlockBasePressurePlate BasePressurePlateBlock
        BlockBed BedBlock
        BlockButton ButtonBlock kind/FaceAttachedHorizontalDirectionalBlock
        BlockCactus CactusBlock
        BlockCarpet WoolCarpetBlock
        BlockCauldron LayeredCauldronBlock
        BlockChest ChestBlock
        BlockCocoa CocoaBlock
        BlockCommandBlock CommandBlock
        BlockCrops CropBlock
        BlockDispenser DispenserBlock
        BlockDoor kind/DoorBlock
        BlockEnchantmentTable EnchantingTableBlock
        BlockFalling FallingBlock
        BlockFarmland FarmBlock
        BlockFence FenceBlock kind/CrossCollisionBlock
        BlockFenceGate FenceGateBlock
        BlockFire BaseFireBlock
        BlockFlowerPot FlowerPotBlock
        BlockHopper HopperBlock
        BlockIce IceBlock
        BlockJukebox JukeboxBlock
        BlockLadder kind/LadderBlock
        BlockLeaves LeavesBlock
        BlockLever LeverBlock kind/FaceAttachedHorizontalDirectionalBlock
        BlockLiquid LiquidBlock
        BlockMushroom MushroomBlock
        BlockNote NoteBlock
        BlockPane kind/IronBarsBlock
        BlockPressurePlate PressurePlateBlock
        BlockRailBase kind/BaseRailBlock
        BlockRailPowered PoweredRailBlock
        BlockRedstoneDiode kind/DiodeBlock
        BlockRedstoneTorch RedstoneWallTorchBlock
        BlockReed SugarCaneBlock
        BlockSign StandingSignBlock WallSignBlock
        BlockSlab kind/SlabBlock
        BlockSnow SnowLayerBlock
        BlockStainedGlassPane StainedGlassPaneBlock
        BlockStairs kind/StairBlock
        BlockTorch WallTorchBlock
        BlockTrapDoor kind/TrapDoorBlock
        BlockWall kind/WallBlock
        """, parse("net.minecraftforge.fluids.", BLOCKS, """
        BlockFluidBase LiquidBlock
        """, parse("net.minecraft.item.", ITEMS, """
        ItemBucket BucketItem
        """, parse("net.minecraft.tileentity.", BLOCK_ENTITIES, """
        TileEntityBeacon BeaconBlockEntity
        TileEntityMobSpawner SpawnerBlockEntity
        """, parse("net.minecraft.block.", BLOCK_ENTITIES, """
        BlockJukebox$TileEntityJukebox JukeboxBlockEntity
        """, parse("ganymedes01.etfuturum.tileentities.", BLOCK_ENTITIES, """
        TileEntityBanner BannerBlockEntity
        TileEntityBeeHive BeehiveBlockEntity
        TileEntityShulkerBox ShulkerBoxBlockEntity
        """, parse("ganymedes01.etfuturum.blocks.", BLOCKS, """
        BaseCaveVines GrowingPlantBlock
        BlockAmethystCluster AmethystClusterBlock
        BlockBamboo BambooStalkBlock
        BlockBanner AbstractBannerBlock
        BlockBarrel BarrelBlock
        BlockBeeHive BeehiveBlock
        BlockBerryBush SweetBerryBushBlock
        BlockBubbleColumn BubbleColumnBlock
        BlockChain ChainBlock
        BlockChorusFlower ChorusFlowerBlock
        BlockChorusPlant ChorusPlantBlock
        BlockComposter ComposterBlock
        BlockDirtPath DirtPathBlock
        BlockEndRod EndRodBlock
        BlockGlazedTerracotta GlazedTerracottaBlock
        BlockLantern LanternBlock
        BlockLoom LoomBlock
        BlockMossCarpet WoolCarpetBlock
        BlockObserver ObserverBlock
        BlockShulkerBox ShulkerBoxBlock
        BlockSlime SlimeBlock
        BlockStonecutter StonecutterBlock
        BlockTwistingVines GrowingPlantBlock
        BlockWeepingVines GrowingPlantBlock
        """, Map.of())))))));

    private static Map<String, List<String>> parse(String owner, String layer, String table,
        Map<String, List<String>> others) {
        Map<String, List<String>> kinds = new HashMap<>(others);
        table.lines()
            .map(line -> line.split(" "))
            .forEach(
                line -> kinds.put(
                    owner + line[0],
                    Arrays.stream(line)
                        .skip(1)
                        .map(layer::concat)
                        .toList()));
        return kinds;
    }

    @Override
    public byte[] transform(String name, String transformedName, byte[] basicClass) {
        List<String> kinds = KINDS.get(transformedName);
        if (kinds == null || basicClass == null) return basicClass;
        ClassNode node = new ClassNode();
        new ClassReader(basicClass).accept(node, 0);
        for (String kind : kinds) if (!node.interfaces.contains(kind)) node.interfaces.add(kind);
        ClassWriter writer = new ClassWriter(0);
        node.accept(writer);
        return writer.toByteArray();
    }
}
