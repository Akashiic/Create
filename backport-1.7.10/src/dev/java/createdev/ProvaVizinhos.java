package createdev;

import java.util.Arrays;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.world.WorldServer;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.core.component.DataComponents;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.neoforge.items.IItemHandler;
import com.akashic.modern.neoforge.items.wrapper.SidedInvWrapper;
import com.akashic.modern.world.item.ItemStacks;
import com.akashic.modern.world.level.BaseSpawner;
import com.akashic.modern.world.level.block.BeehiveBlock;
import com.akashic.modern.world.level.block.ComposterBlock;
import com.akashic.modern.world.level.block.Rotation;
import com.akashic.modern.world.level.block.entity.AbstractFurnaceBlockEntity;
import com.akashic.modern.world.level.block.entity.BannerBlockEntity;
import com.akashic.modern.world.level.block.entity.BeaconBlockEntity;
import com.akashic.modern.world.level.block.entity.BeehiveBlockEntity;
import com.akashic.modern.world.level.block.entity.Hoppers;
import com.akashic.modern.world.level.block.entity.JukeboxBlockEntity;
import com.akashic.modern.world.level.block.entity.ShulkerBoxBlockEntity;
import com.akashic.modern.world.level.block.entity.SignText;
import com.akashic.modern.world.level.block.entity.SpawnerBlockEntity;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.Property;

/** Confere no servidor os blocos do jogo e do Et Futurum que o Create lê, enche e esvazia. */
final class ProvaVizinhos {

    private static final int Y = 220;

    private final WorldServer world = MinecraftServer.getServer().worldServers[0];
    private final BlockPos pos = new BlockPos(world.getSpawnPoint().posX, Y, world.getSpawnPoint().posZ);

    private ProvaVizinhos() {}

    static void rodar() {
        ProvaVizinhos prova = new ProvaVizinhos();
        prova.estados();
        prova.colmeia();
        prova.composteira();
        prova.placa();
        prova.funil();
        prova.gerador();
        prova.sinalizador();
        prova.caixaDeSom();
        prova.estandarteEShulker();
        prova.world.setBlock(prova.pos.getX(), Y, prova.pos.getZ(), Blocks.air, 0, 2);
        Prova.resumo("blocos vizinhos");
    }

    private static Block bloco(String name) {
        Block block = Block.getBlockFromName(name);
        if (block == null) throw new IllegalStateException("Não existe " + name);
        return block;
    }

    /** Põe o bloco sem o avisar dos vizinhos e devolve o bloco de entidade dele. */
    private TileEntity por(Block block, int meta) {
        world.setBlock(pos.getX(), Y, pos.getZ(), Blocks.air, 0, 2);
        world.setBlock(pos.getX(), Y, pos.getZ(), block, meta, 2);
        world.setBlockMetadataWithNotify(pos.getX(), Y, pos.getZ(), meta, 2);
        return world.getTileEntity(pos.getX(), Y, pos.getZ());
    }

    private static <T extends Comparable<T>> void ida(String block, int meta, Property<T> property, T value) {
        BlockState state = BlockState.of(bloco(block), meta);
        Prova.igual(block + "@" + meta + " " + property.getName(), state.getValue(property), value);
        Prova.igual(
            "volta de " + block + " " + property.getName(),
            BlockState.of(state.getBlock(), meta)
                .setValue(property, value)
                .getMeta(),
            meta);
    }

    private static void giro(String block, int meta, int expected) {
        Prova.igual(
            "giro de " + block + "@" + meta,
            BlockState.of(bloco(block), meta)
                .rotate(Rotation.CLOCKWISE_90)
                .getMeta(),
            expected);
    }

    private void estados() {
        ida("etfuturum:beehive", 4, BlockStateProperties.HORIZONTAL_FACING, Direction.WEST);
        ida("etfuturum:beehive", 11, BlockStateProperties.HORIZONTAL_FACING, Direction.EAST);
        ida("etfuturum:beehive", 11, BlockStateProperties.LEVEL_HONEY, 5);
        giro("etfuturum:beehive", 8, 11);
        ida("etfuturum:composter", 8, BlockStateProperties.LEVEL_COMPOSTER, 8);
        ida("etfuturum:lantern", 1, BlockStateProperties.HANGING, true);
        ida("etfuturum:chain", 2, BlockStateProperties.AXIS, Direction.Axis.Z);
        giro("etfuturum:chain", 2, 1);
        ida("etfuturum:observer", 12, BlockStateProperties.FACING, Direction.WEST);
        ida("etfuturum:observer", 12, BlockStateProperties.POWERED, true);
        ida("etfuturum:barrel", 1, BlockStateProperties.FACING, Direction.UP);
        ida("etfuturum:end_rod", 3, BlockStateProperties.FACING, Direction.SOUTH);
        // Girar um broto não pode mudar o tamanho dele.
        giro("etfuturum:amethyst_cluster_1", 2, 5);
        giro("etfuturum:amethyst_cluster_1", 8, 11);
        ida("etfuturum:loom", 2, BlockStateProperties.HORIZONTAL_FACING, Direction.WEST);
        ida("etfuturum:sweet_berry_bush", 3, BlockStateProperties.AGE_3, 3);
        ida("etfuturum:chorus_flower", 5, BlockStateProperties.AGE_5, 5);
    }

    private void colmeia() {
        Block hive = bloco("etfuturum:beehive");
        Prova.igual("colmeia é BeehiveBlock", hive instanceof BeehiveBlock, true);
        TileEntity te = por(hive, 11);
        BeehiveBlockEntity bees = (BeehiveBlockEntity) te;
        Prova.igual("mel na colmeia cheia", bees.getHoneyLevel(), 5);
        // O que o cano do Create faz ao puxar o mel.
        BlockState state = world.getBlockState(pos);
        world.setBlock(pos, state.setValue(BlockStateProperties.LEVEL_HONEY, 0), 3);
        Prova.igual("colmeia depois de esvaziada", world.getBlockState(pos), BlockState.of(hive, 5));
        Prova.igual("mel que sobrou na colmeia", bees.getHoneyLevel(), 0);
        Prova.igual("a colmeia ainda é a mesma", world.getTileEntity(pos.getX(), Y, pos.getZ()), te);

        // Encher de volta também tem de valer para os dois.
        world.setBlock(pos, world.getBlockState(pos).setValue(BlockStateProperties.LEVEL_HONEY, 5), 3);
        Prova.igual("mel na colmeia enchida", bees.getHoneyLevel(), 5);
        NBTTagCompound bee = new NBTTagCompound();
        bee.setTag("EntityData", new NBTTagCompound());
        bee.getCompoundTag("EntityData").setString("id", "etfuturum.bee");
        NBTTagList inside = new NBTTagList();
        inside.appendTag(bee);
        NBTTagCompound tag = new NBTTagCompound();
        te.writeToNBT(tag);
        tag.setTag("Bees", inside);
        te.readFromNBT(tag);
        ((BeehiveBlock) hive).releaseBeesAndResetHoneyLevel(
            world,
            world.getBlockState(pos),
            pos,
            null,
            BeehiveBlockEntity.BeeReleaseStatus.BEE_RELEASED);
        Prova.igual("colmeia depois da tesoura", world.getBlockState(pos), BlockState.of(hive, 5));
        Prova.igual("mel depois da tesoura", bees.getHoneyLevel(), 0);
    }

    private void composteira() {
        ComposterBlock composter = (ComposterBlock) bloco("etfuturum:composter");
        Prova.igual("chance da semente", ComposterBlock.getValue(new ItemStack(Items.wheat_seeds)), 0.3f);
        Prova.igual("chance da pedra", ComposterBlock.getValue(new ItemStack(Blocks.stone)), 0f);
        Prova.igual("chance de nada", ComposterBlock.getValue(ItemStacks.EMPTY), 0f);
        por((Block) composter, 0);
        ISidedInventory empty = composter.getContainer(world.getBlockState(pos), world, pos);
        Prova.igual("entrada por cima", empty.getAccessibleSlotsFromSide(1).length, 1);
        Prova.igual("saída por baixo da vazia", empty.getAccessibleSlotsFromSide(0).length, 0);
        // Bolo sempre sobe um nível. O braço mecânico pergunta antes de pôr, e perguntar não pode gastar nada.
        IItemHandler above = new SidedInvWrapper(empty, Direction.UP);
        Prova.igual("bolos que sobrariam", above.insertItem(0, new ItemStack(Items.cake, 3), true).stackSize, 2);
        Prova.igual("nível depois de perguntar", world.getBlockState(pos).getValue(BlockStateProperties.LEVEL_COMPOSTER), 0);
        Prova.igual("pedra recusada", above.insertItem(0, new ItemStack(Blocks.stone), false).stackSize, 1);
        Prova.igual("bolos que sobraram", above.insertItem(0, new ItemStack(Items.cake, 3), false).stackSize, 2);
        Prova.igual("nível depois do bolo", world.getBlockState(pos).getValue(BlockStateProperties.LEVEL_COMPOSTER), 1);
        por((Block) composter, 8);
        ISidedInventory full = composter.getContainer(world.getBlockState(pos), world, pos);
        Prova.igual("adubo pronto", item(full.getStackInSlot(0)), "minecraft:dye");
        IItemHandler below = new SidedInvWrapper(full, Direction.DOWN);
        Prova.igual("adubo em simulação", below.extractItem(0, 1, true).isEmpty(), false);
        Prova.igual("nível depois de simular", world.getBlockState(pos).getValue(BlockStateProperties.LEVEL_COMPOSTER), 8);
        Prova.igual("adubo tirado", item(below.extractItem(0, 1, false)), "minecraft:dye");
        Prova.igual("nível depois de tirar o adubo", world.getBlockState(pos).getValue(BlockStateProperties.LEVEL_COMPOSTER), 0);
    }

    private static String item(ItemStack stack) {
        return stack == null ? null : Item.itemRegistry.getNameForObject(stack.getItem());
    }

    private void placa() {
        TileEntitySign sign = (TileEntitySign) por(Blocks.standing_sign, 0);
        SignText text = new SignText().setMessage(0, Component.literal("Create"))
            .setMessage(3, Component.literal("uma linha comprida demais"));
        Prova.igual("placa mudou", sign.setText(text, true), true);
        Prova.igual("placa igual não muda", sign.setText(text, true), false);
        Prova.igual("texto da placa", Arrays.asList(sign.signText), List.of("Create", "", "", "uma linha compr"));
        Prova.igual("leitura da placa", sign.getText(true).getMessage(0, false).getString(), "Create");
        Prova.igual("verso da placa", sign.getText(false), new SignText());
    }

    private void funil() {
        IInventory chest = (IInventory) por(Blocks.chest, 2);
        chest.setInventorySlotContents(9, new ItemStack(Items.diamond));
        world.setBlock(pos, world.getBlockState(pos).setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST), 3);
        Prova.igual("baú girado", world.getBlockState(pos), BlockState.of(Blocks.chest, 5));
        Prova.igual("baú girado é o mesmo", world.getTileEntity(pos.getX(), Y, pos.getZ()), chest);
        Prova.igual("diamante no baú girado", item(chest.getStackInSlot(9)), "minecraft:diamond");
        Prova.igual("baú achado", Hoppers.getContainerAt(world, pos) != null, true);
        ItemStack rest = Hoppers.addItem(null, chest, new ItemStack(Items.coal, 5), Direction.UP);
        Prova.igual("sobra do que coube", rest.isEmpty(), true);
        Prova.igual("carvão no baú", chest.getStackInSlot(0).stackSize, 5);
        for (int i = 0; i < chest.getSizeInventory(); i++) chest.setInventorySlotContents(i, new ItemStack(Blocks.stone, 64));
        rest = Hoppers.addItem(null, chest, new ItemStack(Items.coal, 5), Direction.UP);
        Prova.igual("sobra do que não coube", rest.stackSize, 5);
        for (int i = 0; i < chest.getSizeInventory(); i++) chest.setInventorySlotContents(i, null);
        Prova.igual("carvão é combustível", AbstractFurnaceBlockEntity.isFuel(new ItemStack(Items.coal)), true);
        Prova.igual("pedra não é combustível", AbstractFurnaceBlockEntity.isFuel(new ItemStack(Blocks.stone)), false);
    }

    private void gerador() {
        TileEntityMobSpawner te = (TileEntityMobSpawner) por(Blocks.mob_spawner, 0);
        te.func_145881_a()
            .setEntityName("Blaze");
        BaseSpawner spawner = ((SpawnerBlockEntity) te).getSpawner();
        Prova.igual("sorteio do gerador", spawner.spawnPotentials.size(), 0);
        Prova.igual("criatura do gerador", spawner.nextSpawnData.entityToSpawn().getString("id"), "Blaze");
        NBTTagCompound tag = new NBTTagCompound();
        te.writeToNBT(tag);
        NBTTagList potentials = new NBTTagList();
        for (String name : List.of("Zombie", "Skeleton")) {
            NBTTagCompound entry = new NBTTagCompound();
            entry.setString("Type", name);
            entry.setInteger("Weight", 1);
            entry.setTag("Properties", new NBTTagCompound());
            potentials.appendTag(entry);
        }
        tag.setTag("SpawnPotentials", potentials);
        te.readFromNBT(tag);
        Prova.igual(
            "criaturas do sorteio",
            ((SpawnerBlockEntity) te).getSpawner().spawnPotentials.stream()
                .map(d -> d.entityToSpawn().getString("id"))
                .toList(),
            List.of("Zombie", "Skeleton"));
    }

    private void sinalizador() {
        BeaconBlockEntity beacon = (BeaconBlockEntity) por(Blocks.beacon, 0);
        Prova.igual("feixe livre", beacon.isBeamBlocked(), false);
        world.setBlock(pos.getX(), Y + 3, pos.getZ(), Blocks.glass, 0, 2);
        Prova.igual("feixe através do vidro", beacon.isBeamBlocked(), false);
        world.setBlock(pos.getX(), Y + 3, pos.getZ(), Blocks.stone, 0, 2);
        Prova.igual("feixe cortado pela pedra", beacon.isBeamBlocked(), true);
        world.setBlock(pos.getX(), Y + 3, pos.getZ(), Blocks.air, 0, 2);
    }

    private void caixaDeSom() {
        JukeboxBlockEntity box = (JukeboxBlockEntity) por(Blocks.jukebox, 0);
        Prova.igual("caixa de som vazia", box.getTheItem().isEmpty(), true);
        box.setTheItem(new ItemStack(Items.record_cat));
        Prova.igual("disco na caixa", box.getTheItem().getItem(), Items.record_cat);
        Prova.igual("caixa com disco", world.getBlockState(pos).getValue(BlockStateProperties.HAS_RECORD), true);
        Prova.igual("disco tirado", box.removeItem(0, 1).getItem(), Items.record_cat);
        Prova.igual("caixa sem disco", world.getBlockState(pos).getValue(BlockStateProperties.HAS_RECORD), false);
        Prova.igual("nada para tirar", box.removeItem(0, 1).isEmpty(), true);
    }

    private void estandarteEShulker() {
        BannerBlockEntity banner = (BannerBlockEntity) por(bloco("etfuturum:banner"), 0);
        Prova.igual("item do estandarte", item(banner.getItem()), "etfuturum:banner");
        ShulkerBoxBlockEntity box = (ShulkerBoxBlockEntity) por(bloco("etfuturum:shulker_box"), 0);
        Prova.igual("shulker vazia", box.isEmpty(), true);
        box.setInventorySlotContents(4, new ItemStack(Items.diamond, 3));
        Prova.igual("shulker com algo", box.isEmpty(), false);
        ItemStack copy = new ItemStack(bloco("etfuturum:shulker_box"));
        copy.applyComponents(box.collectComponents());
        Prova.igual(
            "conteúdo levado pela shulker",
            copy.get(DataComponents.CONTAINER)
                .nonEmptyStream()
                .map(s -> item(s) + " x" + s.stackSize)
                .toList(),
            List.of("minecraft:diamond x3"));
        box.setInventorySlotContents(4, null);
    }
}
