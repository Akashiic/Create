package createdev;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.ItemStack;

import com.akashic.modern.network.chat.Component;
import com.akashic.modern.world.ScreenTitles;
import com.akashic.modern.world.SimpleMenuProvider;
import com.akashic.modern.world.inventory.ChestMenu;
import com.akashic.modern.world.inventory.MenuType;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** Abre um baú para quem entra no servidor dedicado e mostra como ele ficou. O outro lado é o {@link RemoteMenusClient}. */
public class RemoteMenus {

    private final InventoryBasic chest = new InventoryBasic("teste", false, 27);
    private EntityPlayerMP player;
    private int ticks;

    static void register() {
        FMLCommonHandler.instance()
            .bus()
            .register(new RemoteMenus());
    }

    @SubscribeEvent
    public void joined(PlayerEvent.PlayerLoggedInEvent event) {
        player = (EntityPlayerMP) event.player;
    }

    @SubscribeEvent
    public void tick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || player == null) return;
        ticks++;
        if (ticks == 60) {
            player.inventory.clearInventory(null, -1);
            chest.setInventorySlotContents(0, new ItemStack(Items.apple, 10));
            chest.setInventorySlotContents(13, new ItemStack(Items.diamond, 3));
            player.openMenu(
                new SimpleMenuProvider(
                    (id, inventory, who) -> new ChestMenu(MenuType.GENERIC_9x3, id, inventory, chest, 3),
                    Component.literal("Baú do servidor")));
        }
        if (ticks == 140) {
            for (int i = 0; i < 27; i++) if (chest.getStackInSlot(i) != null)
                ServerChecks.say("baú, espaço %d: %s", i, chest.getStackInSlot(i));
            ServerChecks.say("na mão: %s", player.inventory.getItemStack());
            for (ItemStack stack : player.inventory.mainInventory)
                if (stack != null) ServerChecks.say("no inventário: %s", stack);
            ServerChecks.say("menu aberto: %s", player.openContainer.getClass());
            ScreenTitles.send(player, new ScreenTitles.Times(5, 60, 5));
            ScreenTitles.send(player, new ScreenTitles.Title(Component.literal("Do servidor")));
        }
        if (ticks == 170) ServerChecks.say("depois de fechar: %s", player.openContainer.getClass());
    }
}
