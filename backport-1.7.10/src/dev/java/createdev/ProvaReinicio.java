package createdev;

import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.WorldServer;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.core.Flattening;
import com.akashic.modern.world.level.block.BellBlock;
import com.akashic.modern.world.level.block.CampfireBlock;
import com.akashic.modern.world.level.block.LecternBlock;
import com.akashic.modern.world.level.block.ScaffoldingBlock;
import com.akashic.modern.world.level.block.entity.CampfireBlockEntity;
import com.akashic.modern.world.level.block.entity.LecternBlockEntity;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.BellAttachType;

/**
 * Deixa montados os blocos com algo guardado dentro e, na vez seguinte do servidor, confere que voltaram do disco iguais.
 * Ficam longe das outras provas, em chunks que ninguém carrega, então a conferência também passa pela leitura do chunk.
 */
final class ProvaReinicio {

    private static final int COOKED = 123;

    private final WorldServer world = MinecraftServer.getServer().worldServers[0];
    private final BlockPos base = new BlockPos(world.getSpawnPoint().posX, 220, world.getSpawnPoint().posZ + 600);

    static void rodar() {
        new ProvaReinicio().conferir();
    }

    private Map<BlockPos, BlockState> estados() {
        Map<BlockPos, BlockState> states = new LinkedHashMap<>();
        states.put(
            base,
            estado("soul_campfire").setValue(CampfireBlock.FACING, Direction.EAST)
                .setValue(CampfireBlock.SIGNAL_FIRE, true));
        states.put(
            base.offset(2, 0, 0),
            estado("lectern").setValue(LecternBlock.FACING, Direction.WEST)
                .setValue(LecternBlock.HAS_BOOK, true));
        states.put(
            base.offset(4, 0, 0),
            estado("bell").setValue(BellBlock.FACING, Direction.SOUTH)
                .setValue(BellBlock.ATTACHMENT, BellAttachType.DOUBLE_WALL));
        // No chão, que é onde a distância do apoio não muda sozinha.
        states.put(
            base.offset(6, 0, 0),
            estado("scaffolding").setValue(ScaffoldingBlock.DISTANCE, 0));
        return states;
    }

    private static BlockState estado(String name) {
        return Flattening.block(name)
            .defaultBlockState();
    }

    private void conferir() {
        world.theChunkProviderServer.loadChunk(base.getX() >> 4, base.getZ() >> 4);
        world.theChunkProviderServer.loadChunk(base.offset(6, 0, 0).getX() >> 4, base.getZ() >> 4);
        boolean first = !(world.getBlockEntity(base) instanceof CampfireBlockEntity);
        System.out.println("CREATEDEV blocos guardados: " + (first ? "primeira vez" : "conferindo"));
        if (first) montar();
        else {
            estados().forEach(
                (pos, state) -> Prova.igual("depois de reiniciar", world.getBlockState(pos), state));
            CampfireBlockEntity campfire = (CampfireBlockEntity) world.getBlockEntity(base);
            Prova.igual("comida na fogueira", campfire.getItems().get(0).getItem(), Items.beef);
            NBTTagCompound saved = campfire.saveWithFullMetadata();
            Prova.igual("tempo que já assou", saved.getIntArray("CookingTimes")[0] >= COOKED, true);
            LecternBlockEntity lectern = (LecternBlockEntity) world.getBlockEntity(base.offset(2, 0, 0));
            Prova.igual("livro no atril", lectern.getBook().getItem(), Items.written_book);
            Prova.igual("título", lectern.getBook().getDisplayName(), "Livro");
        }
        Prova.resumo("blocos depois de reiniciar");
    }

    private void montar() {
        estados().forEach((pos, state) -> {
            world.setBlock(pos.getX(), pos.getY() - 1, pos.getZ(), net.minecraft.init.Blocks.stone, 0, 2);
            world.setBlock(pos, state, 2);
        });
        CampfireBlockEntity campfire = (CampfireBlockEntity) world.getBlockEntity(base);
        ItemStack beef = new ItemStack(Items.beef);
        campfire.placeFood(null, beef, 600);
        for (int i = 0; i < COOKED; i++) CampfireBlockEntity.serverTick(world, base, world.getBlockState(base), campfire);
        ItemStack book = new ItemStack(Items.written_book);
        NBTTagCompound text = new NBTTagCompound();
        text.setString("title", "Livro");
        text.setString("author", "Alguém");
        net.minecraft.nbt.NBTTagList pages = new net.minecraft.nbt.NBTTagList();
        pages.appendTag(new net.minecraft.nbt.NBTTagString("um"));
        text.setTag("pages", pages);
        book.setTagCompound(text);
        ((LecternBlockEntity) world.getBlockEntity(base.offset(2, 0, 0))).setBook(book);
    }
}
