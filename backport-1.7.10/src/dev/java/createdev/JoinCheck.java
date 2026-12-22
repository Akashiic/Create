package createdev;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;

import com.akashic.modern.core.component.DataComponents;
import com.akashic.modern.core.component.ItemComponents;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;

/** O lado do servidor dedicado de {@link JoinScene}: dá os itens a quem entra e confere o que o cliente fez com eles. */
public class JoinCheck {

    static final int BENCH = 40;
    static final int END = 260;

    private EntityPlayer last;
    private int ticks;

    static void give(InventoryPlayer inventory) {
        ItemStack sword = ItemChecks.stack("cardboard_sword");
        sword.addEnchantment(Enchantment.knockback, 2);
        sword.setStackDisplayName("Papelada");
        ItemStack armor = ItemChecks.stack("cardboard_chestplate");
        armor.setItemDamage(20);
        ItemStack changed = ItemChecks.stack("brass_ingot");
        ItemComponents.set(changed, DataComponents.MAX_STACK_SIZE, 3);
        changed.stackSize = 3;
        ItemStack[] stacks = { ItemChecks.stack("andesite_alloy"), sword, armor, ItemChecks.stack("builders_tea"),
            changed };
        stacks[0].stackSize = 4;
        stacks[3].stackSize = 2;
        for (int i = 0; i < stacks.length; i++) inventory.setInventorySlotContents(i, stacks[i]);
    }

    /** Tudo o que o jogador tem, para comparar os dois lados. */
    static String describe(EntityPlayer player) {
        StringBuilder all = new StringBuilder();
        for (int i = 0; i < player.inventory.getSizeInventory(); i++) {
            ItemStack stack = player.inventory.getStackInSlot(i);
            if (stack != null) all.append(i)
                .append(": ")
                .append(stack.stackSize)
                .append(' ')
                .append(Item.itemRegistry.getNameForObject(stack.getItem()))
                .append('/')
                .append(stack.getItemDamage())
                .append(" até ")
                .append(stack.getMaxStackSize())
                .append(' ')
                .append(stack.hasTagCompound() ? stack.getTagCompound() : "")
                .append("; ");
        }
        return all.toString();
    }

    static int count(EntityPlayer player, String item) {
        int count = 0;
        for (int i = 0; i < player.inventory.getSizeInventory(); i++) {
            ItemStack stack = player.inventory.getStackInSlot(i);
            if (stack != null && item.equals(Item.itemRegistry.getNameForObject(stack.getItem()))) count += stack.stackSize;
        }
        return count;
    }

    @SubscribeEvent
    public void tick(TickEvent.PlayerTickEvent event) {
        if (event.side != Side.SERVER || event.phase != TickEvent.Phase.END) return;
        EntityPlayerMP player = (EntityPlayerMP) event.player;
        // O contador de tiques do jogador anda mais do que ele é atualizado, e pularia passos.
        if (player != last) ticks = 0;
        last = player;
        int tick = ++ticks;
        if (tick == 5) {
            // Os slimes do mundo plano gastavam a armadura.
            player.worldObj.getGameRules()
                .setOrCreateGameRule("doMobSpawning", "false");
            for (Object entity : player.worldObj.loadedEntityList)
                if (entity instanceof IMob) ((Entity) entity).setDead();
            player.inventory.clearInventory(null, -1);
            player.clearActivePotions();
            give(player.inventory);
            // Com fome, para o chá contar.
            player.getFoodStats()
                .addExhaustion(40);
        }
        if (tick == BENCH) {
            int x = (int) Math.floor(player.posX), y = (int) player.posY, z = (int) Math.floor(player.posZ);
            player.worldObj.setBlock(x + 1, y, z, Blocks.crafting_table);
            player.displayGUIWorkbench(x + 1, y, z);
        }
        if (tick != END) return;
        System.out.println("CREATEDEV servidor vê " + describe(player));
        Prova.igual("eixos feitos", count(player, "create:shaft"), 8);
        Prova.igual("liga que sobrou", count(player, "create:andesite_alloy"), 2);
        Prova.igual("peitoral vestido", player.inventory.armorInventory[2] == null ? "nada"
            : Item.itemRegistry.getNameForObject(player.inventory.armorInventory[2].getItem()) + "/"
                + player.inventory.armorInventory[2].getItemDamage(), "create:cardboard_chestplate/20");
        Prova.igual("chá que sobrou", count(player, "create:builders_tea"), 1);
        Prova.igual("garrafa devolvida", count(player, "minecraft:glass_bottle"), 1);
        Prova.igual("pressa do chá", player.isPotionActive(Potion.digSpeed), true);
        Prova.resumo("itens com cliente ligado");
    }
}
