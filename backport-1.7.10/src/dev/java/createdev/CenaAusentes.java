package createdev;

import java.io.File;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ScreenShotHelper;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.core.Flattening;
import com.akashic.modern.core.component.DataComponents;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.server.network.Filterable;
import com.akashic.modern.world.inventory.LecternMenu;
import com.akashic.modern.world.item.component.WrittenBookContent;
import com.akashic.modern.world.level.block.BellBlock;
import com.akashic.modern.world.level.block.CampfireBlock;
import com.akashic.modern.world.level.block.LecternBlock;
import com.akashic.modern.world.level.block.ScaffoldingBlock;
import com.akashic.modern.world.level.block.entity.CampfireBlockEntity;
import com.akashic.modern.world.level.block.entity.LecternBlockEntity;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.BellAttachType;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** Fotos da fogueira, do sino, do atril e do andaime, com o que cada um mostra em uso. */
public class CenaAusentes {

    private static final int Y = 4;

    private int ticks = -1;
    private BlockPos lectern;
    private BlockPos bell;

    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (ticks < 0) {
            if (!(mc.currentScreen instanceof GuiMainMenu)) return;
            ticks = 0;
            mc.gameSettings.pauseOnLostFocus = false;
            mc.gameSettings.renderDistanceChunks = 4;
            mc.launchIntegratedServer(
                "ausentes" + System.currentTimeMillis(),
                "ausentes",
                new WorldSettings(1, WorldSettings.GameType.CREATIVE, false, false, WorldType.FLAT));
            return;
        }
        if (mc.theWorld == null || mc.thePlayer == null) return;
        ticks++;
        if (ticks == 20) build();
        if (ticks == 150) ((BellBlock) Flattening.block("bell")).attemptToRing(world(), bell, Direction.NORTH);
        if (ticks == 153) shot("ausentes");
        // O atril só atende quem está perto.
        if (ticks == 155) player().playerNetServerHandler
            .setPlayerLocation(lectern.getX() + 1, Y, lectern.getZ() + 3, 180, 20);
        if (ticks == 160) player().openMenu((LecternBlockEntity) world().getBlockEntity(lectern));
        if (ticks == 170) shot("atril-1");
        if (ticks == 171) mc.playerController.sendEnchantPacket(mc.thePlayer.openContainer.windowId, LecternMenu.BUTTON_NEXT_PAGE);
        if (ticks == 180) shot("atril-2");
        if (ticks == 190) FMLCommonHandler.instance()
            .exitJava(0, false);
    }

    private static WorldServer world() {
        return MinecraftServer.getServer().worldServers[0];
    }

    private static EntityPlayerMP player() {
        return (EntityPlayerMP) world().playerEntities.get(0);
    }

    private void build() {
        WorldServer world = world();
        EntityPlayerMP player = player();
        world.setWorldTime(6000);
        int x = (int) player.posX, z = (int) player.posZ - 7;

        Block fire = Flattening.block("campfire");
        for (int i = 0; i < 3; i++) {
            BlockPos pos = new BlockPos(x + i * 2, Y, z);
            BlockState state = (i == 1 ? Flattening.block("soul_campfire") : fire).defaultBlockState();
            world.setBlock(pos, state.setValue(CampfireBlock.LIT, i < 2), 3);
            CampfireBlockEntity be = (CampfireBlockEntity) world.getBlockEntity(pos);
            be.placeFood(null, new ItemStack(Items.beef), 600);
            be.placeFood(null, new ItemStack(Items.potato), 600);
            be.placeFood(null, new ItemStack(Items.fish), 600);
        }

        BlockState ringer = Flattening.block("bell")
            .defaultBlockState();
        bell = new BlockPos(x + 6, Y, z);
        world.setBlock(bell, ringer, 3);
        world.setBlock(x + 8, Y + 2, z, Blocks.stone);
        world.setBlock(new BlockPos(x + 8, Y + 1, z), ringer.setValue(BellBlock.ATTACHMENT, BellAttachType.CEILING), 3);

        lectern = new BlockPos(x + 10, Y, z);
        BlockState desk = Flattening.block("lectern")
            .defaultBlockState()
            .setValue(LecternBlock.FACING, Direction.SOUTH);
        world.setBlock(lectern, desk, 3);
        world.setBlock(lectern.east(), desk, 3);
        ItemStack book = new ItemStack(Items.written_book);
        book.set(
            DataComponents.WRITTEN_BOOK_CONTENT,
            new WrittenBookContent(
                Filterable.passThrough("Livro"),
                "Alguém",
                0,
                List.of(
                    Filterable.passThrough(Component.literal("A primeira página do livro, com um texto que passa de uma linha.")),
                    Filterable.passThrough(Component.literal("A segunda página."))),
                true));
        LecternBlock.tryPlaceBook(null, world, lectern, desk, book);

        BlockState scaffolding = Flattening.block("scaffolding")
            .defaultBlockState();
        for (int i = 0; i < 3; i++) world
            .setBlock(new BlockPos(x + 14, Y + i, z), scaffolding.setValue(ScaffoldingBlock.DISTANCE, 0), 3);
        world.setBlock(
            new BlockPos(x + 15, Y + 2, z),
            scaffolding.setValue(ScaffoldingBlock.DISTANCE, 1)
                .setValue(ScaffoldingBlock.BOTTOM, true),
            3);

        String[] items = { "campfire", "soul_campfire", "bell", "lectern", "scaffolding", "lightning_rod" };
        for (int i = 0; i < items.length; i++) player.inventory.setInventorySlotContents(i, new ItemStack(Flattening.block(items[i])));
        player.capabilities.isFlying = true;
        player.sendPlayerAbilities();
        player.playerNetServerHandler.setPlayerLocation(x + 7.5, Y + 2, z + 8, 180, 15);
    }

    private static void shot(String name) {
        Minecraft mc = Minecraft.getMinecraft();
        ScreenShotHelper.saveScreenshot(new File("."), name + ".png", mc.displayWidth, mc.displayHeight, mc.getFramebuffer());
        System.out.println("CREATEDEV foto " + name);
    }
}
