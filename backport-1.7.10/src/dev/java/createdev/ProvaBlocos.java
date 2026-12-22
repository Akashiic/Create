package createdev;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;

import com.akashic.modern.world.level.block.*;
import com.akashic.modern.world.level.block.state.BlockState;

import cpw.mods.fml.common.registry.GameRegistry;

/** Confere, com o jogo carregado, se os blocos do 1.7.10 e do Et Futurum respondem pelos nomes modernos. */
final class ProvaBlocos {

    private ProvaBlocos() {}

    static void rodar() {
        papel(Blocks.water, LiquidBlock.class);
        papel(Blocks.flowing_lava, LiquidBlock.class);
        papel(Blocks.farmland, FarmBlock.class);
        papel(Blocks.reeds, SugarCaneBlock.class);
        papel(Blocks.trapped_chest, ChestBlock.class);
        papel(Blocks.wheat, CropBlock.class);
        papel(Blocks.torch, WallTorchBlock.class);
        papel(Blocks.redstone_torch, RedstoneWallTorchBlock.class);
        papel(Blocks.wooden_button, ButtonBlock.class);
        papel(Blocks.lever, com.akashic.modern.world.level.block.kind.FaceAttachedHorizontalDirectionalBlock.class);
        papel(Blocks.iron_door, com.akashic.modern.world.level.block.kind.DoorBlock.class);
        papel(Blocks.detector_rail, com.akashic.modern.world.level.block.kind.BaseRailBlock.class);
        papel(Blocks.unpowered_repeater, com.akashic.modern.world.level.block.kind.DiodeBlock.class);
        papel(Blocks.stained_glass_pane, com.akashic.modern.world.level.block.kind.IronBarsBlock.class);
        papel(Blocks.sticky_piston, FarmBlock.class, false);
        papel(etFuturum("lantern"), LanternBlock.class);
        papel(etFuturum("chain"), ChainBlock.class);
        papel(etFuturum("observer"), ObserverBlock.class);
        papel(etFuturum("slime"), SlimeBlock.class);

        Prova.igual("água parada", ((LiquidBlock) Blocks.water).fluid().getName(), "water");
        Prova.igual("lava correndo", ((LiquidBlock) Blocks.flowing_lava).fluid().getName(), "lava");
        Prova.igual("nível da água", BlockState.of(Blocks.flowing_water, 3).getValue(LiquidBlock.LEVEL), 3);
        Prova.igual("trigo maduro", ((CropBlock) Blocks.wheat).isMaxAge(BlockState.of(Blocks.wheat, 7)), true);
        Prova.igual("trigo novo", ((CropBlock) Blocks.wheat).isMaxAge(BlockState.of(Blocks.wheat, 6)), false);
        Prova.igual("umidade", BlockState.of(Blocks.farmland, 7).getValue(FarmBlock.MOISTURE), 7);
        Prova.igual("tocha de chão sem direção", BlockState.of(Blocks.torch, 5).hasProperty(WallTorchBlock.FACING), false);
        Prova.igual("tocha de parede com direção", BlockState.of(Blocks.torch, 1).hasProperty(WallTorchBlock.FACING), true);
        Prova.igual("trilho ativador", ((PoweredRailBlock) Blocks.activator_rail).isActivatorRail(), true);
        Prova.igual("trilho elétrico", ((PoweredRailBlock) Blocks.golden_rail).isActivatorRail(), false);
        Prova.igual("caldeirão cheio", ((LayeredCauldronBlock) Blocks.cauldron).isFull(BlockState.of(Blocks.cauldron, 3)), true);
        Prova.igual("caldeirão vazio", ((LayeredCauldronBlock) Blocks.cauldron).isFull(BlockState.of(Blocks.cauldron, 0)), false);
        Prova.resumo("blocos");
    }

    private static Block etFuturum(String name) {
        return GameRegistry.findBlock("etfuturum", name);
    }

    private static void papel(Block block, Class<?> kind) {
        papel(block, kind, true);
    }

    private static void papel(Block block, Class<?> kind, boolean esperado) {
        String name = block == null ? "bloco ausente" : block.getUnlocalizedName();
        Prova.igual(name + " como " + kind.getSimpleName(), kind.isInstance(block), esperado);
    }
}
