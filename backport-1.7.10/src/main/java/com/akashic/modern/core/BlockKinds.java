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
 * Faz os blocos do jogo responderem ao {@code instanceof} com o nome moderno: acrescenta à classe do 1.7.10 a interface
 * da camada que faz o papel da classe do 1.21. As interfaces só têm constantes e métodos prontos, então a classe não
 * ganha código nenhum. É uma tabela em vez de um mixin vazio para cada bloco.
 */
public class BlockKinds implements IClassTransformer {

    private static final String LAYER = "com/akashic/modern/world/level/block/";
    private static final String GAME = "net.minecraft.block.";
    private static final String ET_FUTURUM = "ganymedes01.etfuturum.blocks.";

    /**
     * Uma linha por classe: o nome dela e os papéis que recebe. Os que começam com {@code kind/} são os que a camada
     * também tem como classe. Basta a classe mais alta, porque as filhas herdam.
     */
    private static final Map<String, List<String>> KINDS = parse(GAME, """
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
        """, parse("net.minecraftforge.fluids.", """
        BlockFluidBase LiquidBlock
        """, parse(ET_FUTURUM, """
        BaseCaveVines GrowingPlantBlock
        BlockBamboo BambooStalkBlock
        BlockBanner AbstractBannerBlock
        BlockBerryBush SweetBerryBushBlock
        BlockBubbleColumn BubbleColumnBlock
        BlockChain ChainBlock
        BlockChorusFlower ChorusFlowerBlock
        BlockChorusPlant ChorusPlantBlock
        BlockComposter ComposterBlock
        BlockDirtPath DirtPathBlock
        BlockLantern LanternBlock
        BlockMossCarpet WoolCarpetBlock
        BlockObserver ObserverBlock
        BlockShulkerBox ShulkerBoxBlock
        BlockSlime SlimeBlock
        BlockTwistingVines GrowingPlantBlock
        BlockWeepingVines GrowingPlantBlock
        """, Map.of())));

    private static Map<String, List<String>> parse(String owner, String table, Map<String, List<String>> others) {
        Map<String, List<String>> kinds = new HashMap<>(others);
        table.lines()
            .map(line -> line.split(" "))
            .forEach(
                line -> kinds.put(
                    owner + line[0],
                    Arrays.stream(line)
                        .skip(1)
                        .map(LAYER::concat)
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
