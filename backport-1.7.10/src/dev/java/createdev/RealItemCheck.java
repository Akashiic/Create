package createdev;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldSettings.GameType;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.component.DataComponentType;
import com.akashic.modern.core.component.DataComponents;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.neoforge.capabilities.Capabilities;
import com.akashic.modern.neoforge.items.IItemHandler;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.world.item.ItemStacks;
import com.akashic.modern.world.item.component.ItemLore;
import com.akashic.modern.world.item.crafting.Ingredient;
import com.akashic.modern.world.item.crafting.RecipeHolder;
import com.akashic.modern.world.item.crafting.RecipeManager;

/** Tanques, caixa de ferramentas e roupa de mergulho com o código do próprio Create. */
final class RealItemCheck {

    /** Se o Create de verdade está no jar; sem ele, os nomes são dos itens de {@link TestItems}. */
    static final boolean REAL = RealItemCheck.class.getResource("/com/simibubi/create/Create.class") != null;

    private static final int X = 40;
    private static final int Y = 200;

    private RealItemCheck() {}

    static void run() {
        WorldServer world = MinecraftServer.getServer().worldServers[0];
        EntityPlayerMP player = AdvancementCheck.player(MinecraftServer.getServer(), 2);
        world.getChunkFromBlockCoords(X, 0);
        for (String tank : List.of("copper_backtank", "netherite_backtank")) {
            for (String how : List.of("quebrado", "no criativo", "explodido", "vestido"))
                roundTrip(world, player, tank, tank(tank), how);
        }
        for (String how : List.of("quebrado", "no criativo", "explodido", "guardado"))
            roundTrip(world, player, "brown_toolbox", toolbox(world, player), how);
        diving(world, player);
        properties(world, player);
        ingredients();
        world.setBlock(X, Y - 1, 0, Blocks.air, 0, 2);
        world.setBlock(X, Y, 0, Blocks.air, 0, 2);
        player.inventory.clearInventory(null, -1);
        Prova.resumo("itens reais");
    }

    @SuppressWarnings("unchecked")
    private static <T> DataComponentType<T> type(String name) {
        return (DataComponentType<T>) BuiltInRegistries.DATA_COMPONENT_TYPE.get(new ResourceLocation("create", name));
    }

    private static int air(ItemStack tank) {
        return tank.getOrDefault(RealItemCheck.<Integer>type("banktank_air"), 0);
    }

    private static ItemStack tank(String name) {
        ItemStack tank = ItemChecks.stack(name);
        tank.set(RealItemCheck.<Integer>type("banktank_air"), 500);
        tank.set(DataComponents.CUSTOM_NAME, Component.literal("Meu tanque"));
        tank.set(DataComponents.LORE, new ItemLore(List.of(Component.literal("Velho"))));
        tank.addEnchantment(
            BuiltInRegistries.ENCHANTMENT.get(new ResourceLocation("create", "capacity"))
                .legacy(),
            2);
        return tank;
    }

    private static void place(WorldServer world, EntityPlayerMP player, ItemStack stack) {
        world.setBlock(X, Y, 0, Blocks.air, 0, 3);
        world.setBlock(X, Y - 1, 0, Blocks.stone, 0, 2);
        player.theItemInWorldManager.setGameType(GameType.SURVIVAL);
        player.setPosition(X + 0.5, Y + 3, 3.5);
        player.inventory.clearInventory(null, -1);
        player.inventory.setInventorySlotContents(player.inventory.currentItem, stack);
        player.theItemInWorldManager.activateBlockOrUseItem(player, world, stack, X, Y - 1, 0, 1, 0.5F, 1, 0.5F);
        Prova.igual("um item gasto ao pôr", stack.stackSize, 0);
        player.inventory.clearInventory(null, -1);
    }

    private static List<ItemStack> drops(WorldServer world) {
        List<ItemStack> drops = new ArrayList<>();
        for (Object o : world.getEntitiesWithinAABB(
            EntityItem.class,
            AxisAlignedBB.getBoundingBox(X - 5, Y - 5, -5, X + 6, Y + 6, 6))) {
            drops.add(((EntityItem) o).getEntityItem());
            ((EntityItem) o).setDead();
        }
        world.updateEntities();
        return drops;
    }

    /** Uma caixa com coisas dentro, tirada do mundo pelo soco, que a guarda no inventário. */
    private static ItemStack toolbox(WorldServer world, EntityPlayerMP player) {
        ItemStack named = ItemChecks.stack("brown_toolbox");
        named.set(DataComponents.CUSTOM_NAME, Component.literal("Minha caixa"));
        place(world, player, named);
        IItemHandler inside = Capabilities.ItemHandler.BLOCK
            .getCapability(world, new BlockPos(X, Y, 0), null, null, null);
        ItemStack sword = new ItemStack(Items.iron_sword, 1, 7);
        sword.setStackDisplayName("Fura-bolo");
        Prova.igual("engrenagens que sobram", inside.insertItem(0, new ItemStack(ItemChecks.stack("cogwheel").getItem(), 64), false).isEmpty(), true);
        Prova.igual("mais engrenagens", inside.insertItem(1, new ItemStack(ItemChecks.stack("cogwheel").getItem(), 13), false).isEmpty(), true);
        Prova.igual("espada que sobra", inside.insertItem(4, sword, false).isEmpty(), true);
        // A caixa ganha o número dela quando o mundo é salvo.
        world.getTileEntity(X, Y, 0)
            .writeToNBT(new NBTTagCompound());
        return punch(world, player);
    }

    private static ItemStack punch(WorldServer world, EntityPlayerMP player) {
        player.inventory.clearInventory(null, -1);
        world.getBlock(X, Y, 0)
            .onBlockClicked(world, X, Y, 0, player);
        Prova.igual("a caixa sai do mundo com o soco", world.isAirBlock(X, Y, 0), true);
        Prova.igual("o soco não deixa nada no chão", drops(world), List.of());
        ItemStack found = null;
        for (ItemStack stack : player.inventory.mainInventory) if (stack != null) {
            Prova.igual("uma caixa só", found, null);
            found = stack.copy();
        }
        player.inventory.clearInventory(null, -1);
        return found == null ? ItemChecks.stack("brown_toolbox") : found;
    }

    private static void roundTrip(WorldServer world, EntityPlayerMP player, String name, ItemStack item, String how) {
        String what = name + " " + how;
        ItemStack before = item.copy();
        if (name.endsWith("toolbox")) Prova.igual(
            "a caixa guarda o que tinha",
            String.valueOf(before.writeToNBT(new NBTTagCompound()))
                .contains("Fura-bolo"),
            true);
        place(world, player, item);
        TileEntity placed = world.getTileEntity(X, Y, 0);
        if (placed == null) {
            Prova.igual("pôr " + what, world.getBlock(X, Y, 0), name);
            return;
        }
        NBTTagCompound saved = new NBTTagCompound();
        placed.writeToNBT(saved);
        world.setTileEntity(X, Y, 0, TileEntity.createAndLoadEntity(saved));
        Prova.igual(what + ": entidade recriada", world.getTileEntity(X, Y, 0) != placed, true);

        ItemStack got = null;
        switch (how) {
            case "vestido" -> {
                player.theItemInWorldManager.activateBlockOrUseItem(player, world, null, X, Y, 0, 1, 0.5F, 1, 0.5F);
                got = player.inventory.armorInventory[2];
                Prova.igual(what + ": nada no chão", drops(world), List.of());
            }
            case "guardado" -> got = punch(world, player);
            case "explodido" -> world.createExplosion(null, X + 0.5, Y + 1.2, 0.5, name.startsWith("copper") ? 8 : 3, true);
            case "no criativo" -> {
                player.theItemInWorldManager.setGameType(GameType.CREATIVE);
                player.theItemInWorldManager.tryHarvestBlock(X, Y, 0);
            }
            default -> {
                // Os tanques pedem ferramenta; a caixa sai com a mão.
                if (name.endsWith("backtank")) player.inventory
                    .setInventorySlotContents(player.inventory.currentItem, new ItemStack(Items.diamond_pickaxe));
                player.theItemInWorldManager.tryHarvestBlock(X, Y, 0);
            }
        }
        if (how.equals("explodido") && name.startsWith("netherite")) {
            Prova.igual(what + ": aguenta", world.isAirBlock(X, Y, 0), false);
            Prova.igual(what + ": nada cai", drops(world), List.of());
            return;
        }
        Prova.igual(what + ": saiu do mundo", world.isAirBlock(X, Y, 0), true);
        List<ItemStack> drops = drops(world);
        if (how.equals("quebrado") || how.equals("explodido") && !drops.isEmpty()) {
            Prova.igual(what + ": quantos caem", drops.size(), 1);
            got = drops.isEmpty() ? null : drops.getFirst();
        } else {
            Prova.igual(what + ": nada cai", drops, List.of());
            if (how.equals("explodido") || how.equals("no criativo")) return;
        }
        if (got == null || !ItemStacks.matches(got, before)) Prova.igual(
            what + ": volta igual",
            got == null ? null : got.writeToNBT(new NBTTagCompound()),
            before.writeToNBT(new NBTTagCompound()));
        player.inventory.clearInventory(null, -1);
    }

    /** Toda receita lida tem de aceitar algum item e algum fluido em cada lugar. */
    private static void ingredients() {
        int fluids = 0;
        for (RecipeHolder<?> r : RecipeManager.get()
            .getRecipes()) {
            for (Ingredient ingredient : r.value()
                .getIngredients())
                if (ingredient.getItems().length == 0 && !ingredient.isEmpty()) Prova.igual("item sem opção em " + r.id(), ingredient, "algo");
            try {
                for (Object fluid : (List<?>) r.value()
                    .getClass()
                    .getMethod("getFluidIngredients")
                    .invoke(r.value())) {
                    Object[] options = (Object[]) fluid.getClass()
                        .getMethod("getFluids")
                        .invoke(fluid);
                    Prova.igual("fluido sem opção em " + r.id(), options.length > 0, true);
                    fluids++;
                }
            } catch (NoSuchMethodException e) {
                // Só as receitas de máquina têm fluidos.
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
        }
        System.out.println("CREATEDEV fluidos pedidos por receitas: " + fluids);
    }

    /** Dureza, resistência a explosão e se a mão vazia colhe, como no jogo moderno. */
    private static void properties(WorldServer world, EntityPlayerMP player) {
        player.inventory.clearInventory(null, -1);
        for (String line : List.of(
            "andesite_casing 1.5 6.0 false",
            "brass_casing 1.5 6.0 false",
            "copper_casing 1.5 6.0 false",
            "netherite_backtank 50.0 1200.0 false",
            "brown_toolbox 2.0 2.0 true",
            "cut_granite 1.5 6.0 false",
            "cut_calcite 0.75 0.75 false",
            "cut_deepslate 3.0 6.0 false",
            "asurine 1.25 6.0 false",
            "limestone 1.25 0.8 false",
            "scoria 1.5 6.0 false",
            "exposed_copper_shingles 3.0 6.0 false",
            "andesite_table_cloth 1.5 6.0 false",
            "red_table_cloth 0.1 0.1 true")) {
            Block block = (Block) Block.blockRegistry.getObject("create:" + line.split(" ")[0]);
            world.setBlock(X, Y, 0, block, 0, 2);
            Prova.igual(
                "propriedades",
                line.split(" ")[0] + " "
                    + block.getBlockHardness(world, X, Y, 0)
                    + " "
                    + block.getExplosionResistance(null, world, X, Y, 0, X, Y, 0)
                    + " "
                    + block.canHarvestBlock(player, 0),
                line);
        }
        world.setBlock(X, Y, 0, Blocks.air, 0, 2);
        drops(world);
    }

    /** Três segundos com a cabeça na água: o tanque gasta um por segundo e o fôlego não acaba. */
    private static void diving(WorldServer world, EntityPlayerMP player) {
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++)
            for (int y = 0; y <= 5; y++) world.setBlock(X + x, Y + y, z, x * x == 4 || z * z == 4 || y == 0 ? Blocks.glass : Blocks.water, 0, 2);
        long time = world.getTotalWorldTime();
        try {
            for (boolean dressed : new boolean[] { false, true }) {
                player.inventory.clearInventory(null, -1);
                player.setPosition(X + 0.5, Y + 2, 0.5);
                player.setAir(300);
                ItemStack tank = tank("copper_backtank");
                if (dressed) {
                    player.inventory.armorInventory[3] = ItemChecks.stack("copper_diving_helmet");
                    player.inventory.armorInventory[2] = tank;
                }
                for (int i = 1; i <= 60; i++) {
                    world.getWorldInfo()
                        .incrementTotalWorldTime(time - time % 20 + i);
                    player.setPosition(X + 0.5, Y + 2, 0.5);
                    player.onEntityUpdate();
                }
                Prova.igual("fôlego depois de 60 tiques, vestido " + dressed, player.getAir(), dressed ? 300 : 240);
                Prova.igual("ar do tanque, vestido " + dressed, air(tank), dressed ? 497 : 500);
            }
            ItemStack tank = tank("copper_backtank");
            Prova.igual("ar que cabe com capacidade 2", maxAir(tank), 900 + 2 * 300);
        } finally {
            world.getWorldInfo()
                .incrementTotalWorldTime(time);
            for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++)
                for (int y = 0; y <= 5; y++) world.setBlock(X + x, Y + y, z, Blocks.air, 0, 2);
        }
    }

    private static Object maxAir(ItemStack tank) {
        try {
            Method max = Class.forName("com.simibubi.create.content.equipment.armor.BacktankUtil")
                .getMethod("maxAir", ItemStack.class);
            return max.invoke(null, tank);
        } catch (ReflectiveOperationException e) {
            return e;
        }
    }
}
