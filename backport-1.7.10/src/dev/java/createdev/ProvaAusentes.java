package createdev;

import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.FakePlayerFactory;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.core.Flattening;
import com.akashic.modern.core.component.DataComponents;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.server.network.Filterable;
import com.akashic.modern.world.inventory.LecternMenu;
import com.akashic.modern.world.item.component.WrittenBookContent;
import com.akashic.modern.world.item.crafting.RecipeManager;
import com.akashic.modern.world.level.block.BellBlock;
import com.akashic.modern.world.level.block.CampfireBlock;
import com.akashic.modern.world.level.block.LecternBlock;
import com.akashic.modern.world.level.block.LightningRodBlock;
import com.akashic.modern.world.level.block.ModernBlock;
import com.akashic.modern.world.level.block.ScaffoldingBlock;
import com.akashic.modern.world.level.block.entity.BellBlockEntity;
import com.akashic.modern.world.level.block.entity.BlockEntityType;
import com.akashic.modern.world.level.block.entity.CampfireBlockEntity;
import com.akashic.modern.world.level.block.entity.LecternBlockEntity;
import com.akashic.modern.world.level.block.entity.ModernBlockEntity;
import com.akashic.modern.world.level.block.state.BlockState;

import cpw.mods.fml.common.registry.VillagerRegistry;

/** Confere no servidor os blocos do jogo moderno que o port traz por conta própria. */
final class ProvaAusentes {

    private static final int Y = 220;

    private final WorldServer world = MinecraftServer.getServer().worldServers[0];
    private final BlockPos pos = new BlockPos(world.getSpawnPoint().posX, Y, world.getSpawnPoint().posZ);
    private final Random random = new Random(7);

    private ProvaAusentes() {}

    static void rodar() {
        ProvaAusentes prova = new ProvaAusentes();
        prova.nomes();
        prova.paraRaios();
        prova.coral();
        prova.fogueira();
        prova.sino();
        prova.atril();
        prova.andaime();
        prova.limpar();
        Prova.resumo("blocos ausentes");
    }

    private void limpar() {
        for (int x = -2; x <= 2; x++) for (int y = -2; y <= 2; y++) for (int z = -2; z <= 2; z++)
            world.setBlock(pos.getX() + x, Y + y, pos.getZ() + z, Blocks.air, 0, 2);
    }

    private static Block moderno(String name) {
        return Flattening.block(name);
    }

    /** Cada nome moderno leva a um bloco de verdade, com item e algo que caia dele. */
    private void nomes() {
        for (String name : new String[] { "dried_kelp_block", "dripstone_block", "lightning_rod", "tube_coral",
            "brain_coral", "bubble_coral", "fire_coral", "horn_coral", "campfire",
            "soul_campfire", "bell", "lectern", "scaffolding" }) {
            Block block = moderno(name);
            Prova.igual(name + " existe", block != null && block != Blocks.air, true);
            Prova.igual(name + " tem item", Item.getItemFromBlock(block) != null, true);
        }
        for (String recipe : new String[] { "lightning_rod", "dried_kelp_block", "campfire", "soul_campfire",
            "lectern", "scaffolding" }) Prova.igual(
            "receita " + recipe,
            RecipeManager.get()
                .getRecipes()
                .stream()
                .anyMatch(
                    r -> r.id()
                        .toString()
                        .equals("create:absent/" + recipe)),
            true);
    }

    private void paraRaios() {
        limpar();
        world.setBlock(pos.getX(), Y - 1, pos.getZ(), Blocks.stone, 0, 3);
        LightningRodBlock rod = (LightningRodBlock) moderno("lightning_rod");
        BlockState base = rod.defaultBlockState();
        world.setBlock(pos, base, 3);
        Prova.igual("para-raios achado a 100 blocos", LightningRodBlock.findNear(world, pos.getX() + 60, pos.getZ() - 80), pos);
        world.addWeatherEffect(new EntityLightningBolt(world, pos.getX(), Y + 1, pos.getZ()));
        BlockState hit = world.getBlockState(pos);
        Prova.igual("para-raios ligado pelo raio", hit.getValue(LightningRodBlock.POWERED), true);
        Prova.igual("sinal do para-raios", world.getSignal(pos, Direction.NORTH), 15);
        rod.tick(hit, world, pos, random);
        Prova.igual("para-raios desligado", world.getBlockState(pos), base);
        // Só picareta de pedra em diante.
        Prova.igual("para-raios com picareta de madeira", rod.getHarvestLevel(0), 1);
        cai("para-raios", base, new ItemStack(rod));
    }

    private void coral() {
        limpar();
        world.setBlock(pos.getX(), Y - 1, pos.getZ(), Blocks.stone, 0, 3);
        ModernBlock coral = (ModernBlock) moderno("tube_coral");
        ModernBlock dead = (ModernBlock) moderno("dead_tube_coral");
        world.setBlock(pos.getX(), Y, pos.getZ(), coral, 0, 2);
        coral.tick(world.getBlockState(pos), world, pos, random);
        Prova.igual("coral seco morre", world.getBlock(pos.getX(), Y, pos.getZ()), dead);
        world.setBlock(pos.getX() + 1, Y, pos.getZ(), Blocks.water, 0, 2);
        world.setBlock(pos.getX(), Y, pos.getZ(), coral, 0, 2);
        coral.tick(world.getBlockState(pos), world, pos, random);
        Prova.igual("coral molhado vive", world.getBlock(pos.getX(), Y, pos.getZ()), coral);
        cai("coral sem toque suave", world.getBlockState(pos));
        world.setBlock(pos.getX(), Y - 1, pos.getZ(), Blocks.air, 0, 3);
        Prova.igual("coral sem chão some", world.isAirBlock(pos.getX(), Y, pos.getZ()), true);
    }

    /** Assa, esfria, apaga e acende, e guarda o que tem quando o mundo é salvo. */
    private void fogueira() {
        limpar();
        world.setBlock(pos.getX(), Y - 1, pos.getZ(), Blocks.stone, 0, 3);
        CampfireBlock block = (CampfireBlock) moderno("campfire");
        BlockState lit = block.defaultBlockState();
        world.setBlock(pos, lit, 3);
        Prova.igual("fogueira acesa ilumina", world.getBlockLightValue(pos.getX(), Y, pos.getZ()) >= 15 || lit.getLightEmission(world, pos) == 15, true);
        CampfireBlockEntity be = (CampfireBlockEntity) world.getBlockEntity(pos);
        Prova.igual("pedra não assa", be.getCookableRecipe(new ItemStack(Blocks.stone)).isPresent(), false);
        ItemStack beef = new ItemStack(Items.beef, 6);
        var recipe = be.getCookableRecipe(beef);
        Prova.igual("bife assa", recipe.isPresent(), true);
        if (recipe.isEmpty()) return;
        int time = recipe.get().value().getCookingTime();
        Prova.igual("tempo de assar", time, 600);
        for (int i = 0; i < 4; i++) Prova.igual("cabe a comida " + i, be.placeFood(null, beef, time), true);
        Prova.igual("não cabe a quinta", be.placeFood(null, beef, time), false);
        Prova.igual("sobraram bifes", beef.getCount(), 2);
        for (int i = 0; i < 599; i++) CampfireBlockEntity.serverTick(world, pos, lit, be);
        Prova.igual("nada pronto antes da hora", caidos(Items.cooked_beef), 0);

        // Grava e lê de volta no meio do caminho.
        NBTTagCompound saved = be.saveWithFullMetadata();
        CampfireBlockEntity again = (CampfireBlockEntity) ModernBlockEntity.loadStatic(pos, lit, saved);
        Prova.igual("fogueira gravada", again.saveWithFullMetadata(), saved);

        BlockState out = lit.setValue(CampfireBlock.LIT, false);
        CampfireBlockEntity.serverTick(world, pos, out, be);
        CampfireBlockEntity.serverTick(world, pos, lit, be);
        CampfireBlockEntity.serverTick(world, pos, lit, be);
        Prova.igual("apagada, esfria dois tiques", caidos(Items.cooked_beef), 0);
        CampfireBlockEntity.serverTick(world, pos, lit, be);
        Prova.igual("quatro bifes prontos", caidos(Items.cooked_beef), 4);
        Prova.igual("fogueira vazia", be.getItems().stream().allMatch(ItemStack::isEmpty), true);

        be.placeFood(null, beef, time);
        EntityArrow arrow = new EntityArrow(world, pos.getX() + 0.5, Y + 2, pos.getZ() + 0.5);
        arrow.setFire(5);
        world.setBlock(pos, out, 3);
        Prova.igual("trocar o estado não perde a comida", world.getBlockEntity(pos) == be && !be.getItems().get(0).isEmpty(), true);
        arrow.motionY = -1;
        world.spawnEntityInWorld(arrow);
        for (int i = 0; i < 20 && !world.getBlockState(pos).getValue(CampfireBlock.LIT); i++) arrow.onUpdate();
        Prova.igual("flecha em chamas acende", world.getBlockState(pos).getValue(CampfireBlock.LIT), true);
        arrow.setDead();

        EntityPlayer player = FakePlayerFactory.getMinecraft(world);
        player.setCurrentItemOrArmor(0, new ItemStack(Items.iron_shovel));
        usar(player);
        Prova.igual("pá apaga", world.getBlockState(pos).getValue(CampfireBlock.LIT), false);
        Prova.igual("pá gasta", player.getCurrentEquippedItem().getItemDamage(), 1);
        player.setCurrentItemOrArmor(0, new ItemStack(Items.flint_and_steel));
        usar(player);
        Prova.igual("isqueiro acende", world.getBlockState(pos).getValue(CampfireBlock.LIT), true);
        player.setCurrentItemOrArmor(0, null);

        limparItens();
        world.setBlock(pos.getX(), Y, pos.getZ(), Blocks.air, 0, 3);
        Prova.igual("a comida cai com a fogueira", caidos(Items.beef), 1);
        Item charcoal = Items.coal;
        cai("fogueira", lit, new ItemStack(charcoal, 2, 1));
        limparItens();

        // Fumaça até cinco blocos acima, e bem mais alta sobre feno.
        world.setBlock(pos, lit, 3);
        Prova.igual("fumaça cinco acima", CampfireBlock.isSmokeyPos(world, pos.above(5)), true);
        Prova.igual("fumaça seis acima", CampfireBlock.isSmokeyPos(world, pos.above(6)), false);
        world.setBlock(pos.getX(), Y - 1, pos.getZ(), Blocks.hay_block, 0, 3);
        Prova.igual("sinal de fumaça", world.getBlockState(pos).getValue(CampfireBlock.SIGNAL_FIRE), true);
    }

    private void usar(EntityPlayer player) {
        world.getBlock(pos.getX(), Y, pos.getZ())
            .onBlockActivated(world, pos.getX(), Y, pos.getZ(), player, 1, 0.5F, 0.4F, 0.5F);
    }

    @SuppressWarnings("unchecked")
    private List<EntityItem> itens() {
        return world.getEntitiesWithinAABB(
            EntityItem.class,
            AxisAlignedBB.getBoundingBox(pos.getX() - 4, Y - 8, pos.getZ() - 4, pos.getX() + 5, Y + 6, pos.getZ() + 5));
    }

    private int caidos(Item item) {
        int count = 0;
        for (EntityItem e : itens()) if (!e.isDead && e.getEntityItem().getItem() == item) count += e.getEntityItem().stackSize;
        return count;
    }

    private void limparItens() {
        for (EntityItem e : itens()) {
            e.setDead();
            world.removeEntity(e);
        }
    }

    private void sino() {
        limpar();
        world.setBlock(pos.getX(), Y - 1, pos.getZ(), Blocks.stone, 0, 3);
        BellBlock block = (BellBlock) moderno("bell");
        world.setBlock(pos, block.defaultBlockState(), 3);
        BellBlockEntity be = (BellBlockEntity) world.getBlockEntity(pos);
        world.setBlock(pos.getX() + 1, Y, pos.getZ(), Blocks.redstone_block, 0, 3);
        Prova.igual("redstone toca o sino", be.shaking, true);
        for (int i = 0; i < 50; i++) BellBlockEntity.tick(world, pos, world.getBlockState(pos), be);
        Prova.igual("o sino para", be.shaking, false);
        EntityPlayer player = FakePlayerFactory.getMinecraft(world);
        Block.getBlockById(Block.getIdFromBlock(block)).onBlockActivated(world, pos.getX(), Y, pos.getZ(), player, 2, 0.5F, 0.4F, 0);
        Prova.igual("clique na frente toca", be.shaking && be.clickDirection == Direction.NORTH, true);
        be.shaking = false;
        block.onBlockActivated(world, pos.getX(), Y, pos.getZ(), player, 4, 0, 0.4F, 0.5F);
        Prova.igual("clique no lado do suporte não toca", be.shaking, false);
        cai("sino", world.getBlockState(pos), new ItemStack(block));
        // Uns ferreiros têm de vendê-lo, e nem todos.
        int sellers = 0;
        for (int i = 0; i < 100; i++) {
            MerchantRecipeList trades = new MerchantRecipeList();
            VillagerRegistry.manageVillagerTrades(trades, null, 3, random);
            for (Object trade : trades) if (((MerchantRecipe) trade).getItemToSell().getItem() == Item.getItemFromBlock(block)) sellers++;
        }
        Prova.igual("ferreiros vendem sino", sellers > 10 && sellers < 90, true);
    }

    private void atril() {
        limpar();
        limparItens();
        world.setBlock(pos.getX(), Y - 1, pos.getZ(), Blocks.stone, 0, 3);
        LecternBlock block = (LecternBlock) moderno("lectern");
        world.setBlock(pos, block.defaultBlockState(), 3);
        LecternBlockEntity be = (LecternBlockEntity) world.getBlockEntity(pos);
        ItemStack book = new ItemStack(Items.written_book);
        book.set(
            DataComponents.WRITTEN_BOOK_CONTENT,
            new WrittenBookContent(
                Filterable.passThrough("Livro"),
                "Alguém",
                0,
                List.of(
                    Filterable.passThrough(Component.literal("um")),
                    Filterable.passThrough(Component.literal("dois")),
                    Filterable.passThrough(Component.literal("três"))),
                true));
        EntityPlayer player = FakePlayerFactory.getMinecraft(world);
        player.inventory.clearInventory(null, -1);
        player.setCurrentItemOrArmor(0, book.copy());
        usar(player);
        Prova.igual("livro no atril", world.getBlockState(pos).getValue(LecternBlock.HAS_BOOK), true);
        Prova.igual("livro saiu da mão", player.getCurrentEquippedItem() == null || player.getCurrentEquippedItem().isEmpty(), true);
        player.setCurrentItemOrArmor(0, null);
        Prova.igual("comparador na primeira página", world.getBlockState(pos).getAnalogOutputSignal(world, pos), 1);
        LecternMenu menu = (LecternMenu) be.createMenu(1, player.inventory, player);
        menu.clickMenuButton(player, LecternMenu.BUTTON_NEXT_PAGE);
        Prova.igual("página virada", be.getPage(), 1);
        Prova.igual("pulso da página", world.getBlockState(pos).getValue(LecternBlock.POWERED), true);
        Prova.igual("comparador no meio", be.getRedstoneSignal(), 8);
        block.tick(world.getBlockState(pos), world, pos, random);
        Prova.igual("fim do pulso", world.getBlockState(pos).getValue(LecternBlock.POWERED), false);
        menu.clickMenuButton(player, 100 + 50);
        Prova.igual("não passa da última", be.getPage(), 2);
        Prova.igual("comparador na última página", be.getRedstoneSignal(), 15);
        NBTTagCompound saved = be.saveWithFullMetadata();
        LecternBlockEntity again = (LecternBlockEntity) ModernBlockEntity.loadStatic(pos, world.getBlockState(pos), saved);
        Prova.igual("página gravada", again.getPage(), 2);
        Prova.igual("livro gravado", again.getBook().get(DataComponents.WRITTEN_BOOK_CONTENT), be.getBook().get(DataComponents.WRITTEN_BOOK_CONTENT));
        menu.clickMenuButton(player, LecternMenu.BUTTON_TAKE_BOOK);
        Prova.igual("livro levado", player.inventory.hasItem(Items.written_book), true);
        Prova.igual("atril vazio", world.getBlockState(pos).getValue(LecternBlock.HAS_BOOK), false);
        Prova.igual("comparador sem livro", world.getBlockState(pos).getAnalogOutputSignal(world, pos), 0);
        player.inventory.clearInventory(null, -1);
        LecternBlock.tryPlaceBook(null, world, pos, world.getBlockState(pos), book.copy());
        world.setBlock(pos.getX(), Y, pos.getZ(), Blocks.air, 0, 3);
        Prova.igual("o livro salta do atril quebrado", caidos(Items.written_book), 1);
        limparItens();
        Prova.igual("tipo da placa", new TileEntitySign().getType(), BlockEntityType.SIGN);
        Prova.igual("tipo do atril", be.getType(), BlockEntityType.LECTERN);
    }

    private void andaime() {
        limpar();
        world.setBlock(pos.getX(), Y - 1, pos.getZ(), Blocks.stone, 0, 3);
        ScaffoldingBlock block = (ScaffoldingBlock) moderno("scaffolding");
        EntityPlayer player = FakePlayerFactory.getMinecraft(world);
        player.rotationYaw = 270;
        ItemStack stack = new ItemStack(block, 20);
        player.setCurrentItemOrArmor(0, stack);
        Item item = stack.getItem();
        item.onItemUse(stack, player, world, pos.getX(), Y - 1, pos.getZ(), 1, 0.5F, 1, 0.5F);
        Prova.igual("andaime no chão", world.getBlock(pos.getX(), Y, pos.getZ()), block);
        item.onItemUse(stack, player, world, pos.getX(), Y, pos.getZ(), 4, 0, 0.5F, 0.5F);
        Prova.igual("clique no lado emenda em cima", world.getBlock(pos.getX(), Y + 1, pos.getZ()), block);
        item.onItemUse(stack, player, world, pos.getX(), Y + 1, pos.getZ(), 1, 0.5F, 1, 0.5F);
        Prova.igual("clique no topo emenda à frente", world.getBlock(pos.getX() + 1, Y + 1, pos.getZ()), block);
        Prova.igual(
            "distância do apoio",
            world.getBlockState(new BlockPos(pos.getX() + 1, Y + 1, pos.getZ())).getValue(ScaffoldingBlock.DISTANCE),
            1);
        player.setCurrentItemOrArmor(0, null);
        world.setBlock(pos.getX(), Y - 1, pos.getZ(), Blocks.air, 0, 3);
        // O andaime olha o apoio no tique seguinte.
        block.tick(world.getBlockState(pos), world, pos, random);
        Prova.igual("andaime sem apoio sai do lugar", world.isAirBlock(pos.getX(), Y, pos.getZ()), true);
    }

    @SuppressWarnings("unchecked")
    private void cai(String what, BlockState state, ItemStack... expected) {
        List<ItemStack> drops = (List<ItemStack>) (List<?>) state.getBlock()
            .getDrops(world, pos.getX(), pos.getY(), pos.getZ(), state.getMeta(), 0);
        Prova.igual("quantas coisas caem de " + what, drops.size(), expected.length);
        for (int i = 0; i < Math.min(drops.size(), expected.length); i++)
            Prova.igual("cai de " + what, drops.get(i).toString(), expected[i].toString());
    }
}
