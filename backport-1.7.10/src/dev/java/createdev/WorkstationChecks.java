package createdev;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

import net.minecraft.block.Block;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerRepair;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.NetworkManager;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldSettings.GameType;

import com.akashic.modern.core.component.DataComponents;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.world.item.component.ItemLore;

/** Bigorna, bancada de ferraria e quebra de blocos, pelas mesmas portas que o jogador usa. */
final class WorkstationChecks {

    private WorkstationChecks() {}

    static void run(WorldServer world, EntityPlayerMP player) {
        // O jogo avisa o cliente de cada bloco quebrado; estes avisos ficam guardados e se perdem.
        player.playerNetServerHandler = new NetHandlerPlayServer(
            MinecraftServer.getServer(),
            new NetworkManager(false),
            player);
        world.setBlock(0, 200, 0, Blocks.anvil, 0, 2);
        anvil(new ContainerRepair(player.inventory, world, 0, 200, 0, player), player, "");
        world.setBlock(0, 200, 0, Blocks.anvil, 0, 2);
        ContainerRepair modern = modernAnvil(world, player);
        if (modern == null) System.out.println("CREATEDEV bigorna do Et Futurum: não conferida, falta o mod");
        else anvil(modern, player, "Et Futurum, ");
        world.setBlock(0, 200, 0, Blocks.air, 0, 2);
        smithing(world, player);
        breaking(world, player);
        if (!RealItemCheck.REAL) carriedData(world, player);
        player.inventory.clearInventory(null, -1);
    }

    /** O que conserta a armadura de papelão: no Create, o papelão dele. */
    private static ItemStack repair(int count) {
        ItemStack stack = RealItemCheck.REAL ? ItemChecks.stack("cardboard") : new ItemStack(Items.paper);
        stack.stackSize = count;
        return stack;
    }

    private static ItemStack damaged(String name, int damage) {
        ItemStack stack = ItemChecks.stack(name);
        stack.setItemDamage(damage);
        return stack;
    }

    private static String describe(ItemStack stack) {
        if (stack == null) return "nada";
        String name = Item.itemRegistry.getNameForObject(stack.getItem());
        return stack.stackSize + " "
            + name.substring(name.indexOf(':') + 1)
            + (stack.isItemStackDamageable() ? " gasto " + stack.getItemDamage() : "")
            + (stack.hasDisplayName() ? " chamado " + stack.getDisplayName() : "")
            + (stack.isItemEnchanted() ? " encantado " + EnchantmentHelper.getEnchantments(stack) : "");
    }

    /** O Et Futurum pode trocar a bigorna do jogo pela dele. */
    private static ContainerRepair modernAnvil(WorldServer world, EntityPlayer player) {
        try {
            return (ContainerRepair) Class.forName("ganymedes01.etfuturum.inventory.ContainerAnvil")
                .getConstructors()[0].newInstance(player, world, 0, 200, 0);
        } catch (ClassNotFoundException e) {
            return null;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void anvil(ContainerRepair anvil, EntityPlayer player, String kind) {
        player.experienceLevel = 30;
        int max = ItemChecks.stack("cardboard_chestplate")
            .getMaxDamage();
        Prova.igual(kind + "durabilidade do peitoral", max, 64);

        anvil.getSlot(0)
            .putStack(damaged("cardboard_chestplate", 40));
        anvil.getSlot(1)
            .putStack(repair(5));
        // Cada folha conserta um quarto: 40, 24, 8, 0.
        Prova.igual(kind + "conserto com o material", describe(anvil.getSlot(2)
            .getStack()), "1 cardboard_chestplate gasto 0");
        anvil.getSlot(2)
            .onPickupFromSlot(player, anvil.getSlot(2)
                .getStack());
        Prova.igual(kind + "material gasto no conserto", describe(anvil.getSlot(1)
            .getStack()), describe(repair(2)));
        Prova.igual(kind + "peça consumida", describe(anvil.getSlot(0)
            .getStack()), "nada");

        anvil.getSlot(0)
            .putStack(damaged("cardboard_chestplate", 40));
        anvil.getSlot(1)
            .putStack(new ItemStack(Items.iron_ingot));
        Prova.igual(kind + "material errado", describe(anvil.getSlot(2)
            .getStack()), "nada");

        // Duas peças iguais: somam o que resta, mais 12% do total.
        anvil.getSlot(1)
            .putStack(damaged("cardboard_chestplate", 40));
        Prova.igual(kind + "juntar duas peças", describe(anvil.getSlot(2)
            .getStack()), "1 cardboard_chestplate gasto " + (max - 24 - 24 - max * 12 / 100));

        anvil.getSlot(0)
            .putStack(ItemChecks.stack("cardboard_sword"));
        anvil.getSlot(1)
            .putStack(Items.enchanted_book.getEnchantedItemStack(new EnchantmentData(Enchantment.knockback, 2)));
        anvil.updateItemName("Papelada");
        Prova.igual(kind + "livro e nome", describe(anvil.getSlot(2)
            .getStack()), "1 cardboard_sword chamado Papelada encantado {" + Enchantment.knockback.effectId + "=2}");
        anvil.getSlot(1)
            .putStack(Items.enchanted_book.getEnchantedItemStack(new EnchantmentData(Enchantment.efficiency, 2)));
        anvil.updateItemName("");
        Prova.igual(kind + "livro que não serve", describe(anvil.getSlot(2)
            .getStack()), "nada");
    }

    private static void smithing(WorldServer world, EntityPlayer player) {
        Item netherite = (Item) Item.itemRegistry.getObject("etfuturum:netherite_ingot");
        if (netherite == null) {
            System.out.println("CREATEDEV ferraria: não conferida, falta o Et Futurum");
            return;
        }
        Container table;
        try {
            table = (Container) Class.forName("ganymedes01.etfuturum.inventory.ContainerSmithingTable")
                .getConstructors()[0].newInstance(player.inventory, world);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        for (String part : List.of("backtank", "diving_helmet", "diving_boots")) {
            ItemStack base = ItemChecks.stack("copper_" + part);
            base.setTagCompound(new NBTTagCompound());
            base.getTagCompound()
                .setInteger("Air", 123);
            base.addEnchantment(Enchantment.unbreaking, 2);
            base.setStackDisplayName("Velho");
            ItemStack[] in = { base, new ItemStack(netherite, 3) };
            // As duas entradas são as primeiras casas que não são do jogador nem a do resultado.
            int result = -1, filled = 0;
            for (int i = 0; i < table.inventorySlots.size(); i++) {
                if (table.getSlot(i).inventory == player.inventory) continue;
                if (!table.getSlot(i)
                    .getClass()
                    .getName()
                    .contains("Craft") && table.getSlot(i)
                        .isItemValid(in[Math.min(filled, 1)])
                    && filled < 2) table.getSlot(i)
                        .putStack(in[filled++]);
                else result = i;
            }
            ItemStack out = result < 0 ? null
                : table.getSlot(result)
                    .getStack();
            Prova.igual(
                "ferraria: " + part,
                describe(out) + (out == null || !out.hasTagCompound() ? "" : " ar " + out.getTagCompound()
                    .getInteger("Air")),
                "1 netherite_" + part
                    + (out != null && out.isItemStackDamageable() ? " gasto 0" : "")
                    + " chamado Velho encantado {"
                    + Enchantment.unbreaking.effectId
                    + "=2} ar 123");
            if (out == null) continue;
            table.getSlot(result)
                .onPickupFromSlot(player, out);
            StringBuilder left = new StringBuilder();
            for (int i = 0; i < table.inventorySlots.size(); i++) {
                if (table.getSlot(i).inventory == player.inventory || i == result) continue;
                left.append(describe(table.getSlot(i)
                    .getStack()))
                    .append(", ");
                table.getSlot(i)
                    .putStack(null);
            }
            Prova.igual("sobra na ferraria: " + part, left.toString(), "nada, 2 netherite_ingot, ");
        }
    }

    private static ItemStack enchanted(Item item, Enchantment enchantment, int level) {
        ItemStack stack = new ItemStack(item);
        stack.addEnchantment(enchantment, level);
        return stack;
    }

    /** Quebra pelo mesmo caminho do jogador e junta o que caiu. */
    private static String mine(WorldServer world, EntityPlayerMP player, String block, int meta, ItemStack tool) {
        world.setBlock(0, 200, 0, (Block) Block.blockRegistry.getObject("create:" + block), meta, 2);
        player.inventory.setInventorySlotContents(player.inventory.currentItem, tool);
        player.theItemInWorldManager.tryHarvestBlock(0, 200, 0);
        TreeMap<String, Integer> drops = new TreeMap<>();
        for (Object o : world
            .getEntitiesWithinAABB(EntityItem.class, AxisAlignedBB.getBoundingBox(-2, 198, -2, 3, 203, 3))) {
            ItemStack stack = ((EntityItem) o).getEntityItem();
            String name = Item.itemRegistry.getNameForObject(stack.getItem());
            drops.merge(name.substring(name.indexOf(':') + 1), stack.stackSize, Integer::sum);
            ((EntityItem) o).setDead();
        }
        world.updateEntities();
        return drops + (world.isAirBlock(0, 200, 0) ? "" : " e não quebrou");
    }

    private static void breaking(WorldServer world, EntityPlayerMP player) {
        ItemStack sword = ItemChecks.stack("cardboard_sword");
        mine(world, player, "cogwheel", 0, sword);
        Prova.igual("a espada de papelão não gasta", sword.getItemDamage() + "/" + sword.stackSize, "0/1");
        // As propriedades vêm do andesito, que pede ferramenta; as etiquetas do Create aceitam machado e picareta.
        Prova.igual("engrenagem com a mão", mine(world, player, "cogwheel", 0, null), "{}");
        for (Item tool : List.of(Items.wooden_axe, Items.wooden_pickaxe)) Prova.igual(
            "engrenagem com " + tool.getUnlocalizedName(),
            mine(world, player, "cogwheel", 0, new ItemStack(tool)),
            "{cogwheel=1}");
        Prova.igual(
            "engrenagem com pá",
            mine(world, player, "cogwheel", 0, new ItemStack(Items.iron_shovel)),
            "{}");
        Prova.igual("bloco que não pede ferramenta", mine(world, player, RealItemCheck.REAL ? "brown_toolbox" : "andesite_casing", 0, null),
            RealItemCheck.REAL ? "{brown_toolbox=1}" : "{andesite_casing=1}");
        Prova.igual("quebrar minério com a mão", mine(world, player, "zinc_ore", 0, null), "{}");
        Prova.igual(
            "quebrar minério com madeira",
            mine(world, player, "zinc_ore", 0, new ItemStack(Items.wooden_pickaxe)),
            "{}");
        Prova.igual(
            "quebrar minério com ferro",
            mine(world, player, "zinc_ore", 0, new ItemStack(Items.iron_pickaxe)),
            "{raw_zinc=1}");
        Prova.igual(
            "quebrar minério com toque de seda",
            mine(world, player, "zinc_ore", 0, enchanted(Items.iron_pickaxe, Enchantment.silkTouch, 1)),
            "{zinc_ore=1}");
        int[] seen = new int[5];
        for (int i = 0; i < 200; i++) {
            String drops = mine(world, player, "zinc_ore", 0, enchanted(Items.iron_pickaxe, Enchantment.fortune, 3));
            seen[drops.matches("\\{raw_zinc=[1-4]}") ? drops.charAt(10) - '0' : 0]++;
        }
        Prova.igual("sorte: só de 1 a 4", seen[0], 0);
        // Com sorte 3 sai 1 em dois de cada cinco e 2, 3 ou 4 em um de cada cinco.
        Prova.igual(
            "sorte: proporção " + java.util.Arrays.toString(seen),
            seen[1] > 50 && seen[1] < 110 && seen[2] > 15 && seen[3] > 15 && seen[4] > 15,
            true);
        player.theItemInWorldManager.setGameType(GameType.CREATIVE);
        Prova.igual("no criativo nada cai", mine(world, player, "cogwheel", 0, null), "{}");
        player.theItemInWorldManager.setGameType(GameType.SURVIVAL);
    }

    private static String describeBox(ItemStack stack) {
        return describe(stack) + " " + stack.get(TestToolbox.ID) + " " + stack.get(TestToolbox.CONTENTS)
            + (stack.getOrDefault(DataComponents.LORE, ItemLore.EMPTY)
                .lines()
                .isEmpty() ? "" : " com descrição");
    }

    /** O que está no item passa para o bloco, sobrevive ao mundo salvo e volta para o item, uma vez só. */
    private static void carriedData(WorldServer world, EntityPlayerMP player) {
        for (String how : List.of("quebrado", "no criativo", "explodido")) {
            world.setBlock(0, 199, 0, Blocks.stone, 0, 2);
            world.setBlock(0, 200, 0, Blocks.air, 0, 2);
            ItemStack box = ItemChecks.stack(TestToolbox.NAME);
            box.set(TestToolbox.ID, "id-7");
            box.set(TestToolbox.CONTENTS, "64 engrenagens");
            box.set(DataComponents.CUSTOM_NAME, Component.literal("Minha caixa"));
            box.set(DataComponents.LORE, new ItemLore(List.of(Component.literal("Velha"))));
            player.setPosition(0.5, 203, 3.5);
            player.inventory.setInventorySlotContents(player.inventory.currentItem, box);
            player.theItemInWorldManager.activateBlockOrUseItem(player, world, box, 0, 199, 0, 1, 0.5F, 1, 0.5F);
            if (!(world.getTileEntity(0, 200, 0) instanceof TestToolbox.Entity placed)) {
                Prova.igual("pôr o bloco que guarda dados", Block.blockRegistry.getNameForObject(world.getBlock(0, 200, 0)), "create:brown_toolbox");
                return;
            }
            Prova.igual("dados no bloco posto", placed.id + " " + placed.contents, "id-7 64 engrenagens");
            Prova.igual("o que o bloco não usa fica guardado", placed.components().has(DataComponents.LORE), true);
            Prova.igual("o que o bloco usa não fica em dobro", placed.components().has(TestToolbox.CONTENTS), false);
            // Quem passa o nome para o bloco é o código da caixa, e não o jogo.
            placed.setCustomName(box.get(DataComponents.CUSTOM_NAME));

            NBTTagCompound saved = new NBTTagCompound();
            placed.writeToNBT(saved);
            world.setTileEntity(0, 200, 0, TileEntity.createAndLoadEntity(saved));
            TestToolbox.Entity loaded = (TestToolbox.Entity) world.getTileEntity(0, 200, 0);
            Prova.igual("a entidade foi mesmo recriada", loaded != placed, true);
            Prova.igual("descrição depois de salvar", loaded.components().has(DataComponents.LORE), true);

            boolean creative = how.equals("no criativo");
            player.theItemInWorldManager.setGameType(creative ? GameType.CREATIVE : GameType.SURVIVAL);
            player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
            if (how.equals("explodido")) world.createExplosion(null, 0.5, 201.2, 0.5, 1, true);
            else player.theItemInWorldManager.tryHarvestBlock(0, 200, 0);
            Prova.igual("bloco com dados " + how, world.isAirBlock(0, 200, 0), true);
            List<String> drops = new ArrayList<>();
            for (Object o : world
                .getEntitiesWithinAABB(EntityItem.class, AxisAlignedBB.getBoundingBox(-3, 195, -3, 4, 206, 4))) {
                ItemStack stack = ((EntityItem) o).getEntityItem();
                if (Item.itemRegistry.getNameForObject(stack.getItem())
                    .equals("create:brown_toolbox")) drops.add(describeBox(stack));
                ((EntityItem) o).setDead();
            }
            world.updateEntities();
            String whole = "1 brown_toolbox chamado Minha caixa id-7 64 engrenagens";
            // A tabela dela só deixa a caixa cair se resistir à explosão, então pode cair uma ou nenhuma.
            if (how.equals("explodido")) Prova.igual(
                "caixa explodida " + drops,
                drops.isEmpty() || drops.equals(List.of(whole)),
                true);
            else Prova.igual("caixa " + how, drops, creative ? List.of() : List.of(whole));
        }
        world.setBlock(0, 199, 0, Blocks.air, 0, 2);
        player.theItemInWorldManager.setGameType(GameType.SURVIVAL);
    }
}
