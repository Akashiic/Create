package createdev;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.ScreenShotHelper;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.akashic.modern.blaze3d.platform.Lighting;
import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.client.gui.Gui;
import com.akashic.modern.client.gui.GuiGraphics;
import com.akashic.modern.client.model.ModelManager;
import com.akashic.modern.client.renderer.GuiBufferSource;
import com.akashic.modern.client.renderer.LightTexture;
import com.akashic.modern.client.renderer.entity.ItemRenderer;
import com.akashic.modern.client.renderer.texture.OverlayTexture;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.neoforge.client.extensions.common.IClientItemExtensions;
import com.akashic.modern.world.item.ItemDisplayContext;
import com.akashic.modern.world.level.block.LevelEvent;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.ReflectionHelper;

/** Fotografa os itens do port nas telas, na mão, no corpo, no chão e na moldura. */
public class ItemScene {

    private int ticks = -1;

    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (ticks < 0) {
            if (!(mc.currentScreen instanceof GuiMainMenu)) return;
            ticks = 0;
            mc.gameSettings.pauseOnLostFocus = false;
            mc.gameSettings.renderDistanceChunks = 4;
            WorldSettings settings = new WorldSettings(1, WorldSettings.GameType.CREATIVE, false, false, WorldType.FLAT);
            mc.launchIntegratedServer("itens" + System.currentTimeMillis(), "itens", settings);
            return;
        }
        if (mc.theWorld == null || mc.thePlayer == null) return;
        try {
            step(mc, ++ticks);
        } catch (Throwable e) {
            e.printStackTrace(System.out);
            FMLCommonHandler.instance()
                .exitJava(1, false);
        }
    }

    private static void step(Minecraft mc, int tick) {
        // Os avisos do canto taparam as fotos.
        mc.guiAchievement.func_146257_b();
        if (tick == 20) build();
        if (tick == 60) shot("chao-e-molduras");
        // Na mão: plano, plano encantado, com volume e comida.
        String[] hands = { "bar_of_chocolate", "cardboard_sword", "extendo_grip", "andesite_ladder", "brass_ingot" };
        for (int i = 0; i < hands.length; i++) {
            if (tick == 61 + i * 24) hold(ItemChecks.stack(hands[i]), hands[i].equals("brass_ingot"));
            if (tick == 72 + i * 24) shot("mao-" + hands[i]);
            if (tick == 73 + i * 24) mc.gameSettings.thirdPersonView = 2;
            if (tick == 80 + i * 24) shot("corpo-" + hands[i]);
            if (tick == 81 + i * 24) mc.gameSettings.thirdPersonView = 0;
        }
        int next = 61 + hands.length * 24;
        if (tick == next) IClientItemExtensions.register(new Blur(), ItemChecks.stack("cardboard_helmet")
            .getItem());
        if (tick == next + 4) shot("capacete");
        if (tick == next + 5) {
            IClientItemExtensions.REGISTERED.remove(
                ItemChecks.stack("cardboard_helmet")
                    .getItem());
            server().theItemInWorldManager.setGameType(WorldSettings.GameType.SURVIVAL);
            mc.playerController.setGameType(WorldSettings.GameType.SURVIVAL);
            server().getFoodStats()
                .setFoodLevel(5);
            hold(ItemChecks.stack("bar_of_chocolate"), false);
        }
        if (tick == next + 20) mc.gameSettings.thirdPersonView = 2;
        if (tick > next + 20 && tick < next + 42)
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindUseItem.getKeyCode(), true);
        if (tick == next + 41) shot("migalhas");
        if (tick == next + 42) {
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindUseItem.getKeyCode(), false);
            mc.gameSettings.thirdPersonView = 0;
            server().theItemInWorldManager.setGameType(WorldSettings.GameType.CREATIVE);
            mc.playerController.setGameType(WorldSettings.GameType.CREATIVE);
        }
        if (tick == next + 50) copper(false);
        if (tick == next + 60) copper(true);
        if (tick == next + 64) shot("cera-e-raspagem");
        next += 66;
        List<ItemStack> all = new ArrayList<>(TestItems.all());
        int pages = (all.size() + Grid.PAGE - 1) / Grid.PAGE;
        for (int page = 0; page < pages; page++) {
            if (tick == next + page * 6) mc.displayGuiScreen(
                new Grid(all.subList(page * Grid.PAGE, Math.min(all.size(), (page + 1) * Grid.PAGE)), false));
            if (tick == next + page * 6 + 5) shot("itens-" + (page + 1));
        }
        next += pages * 6;
        if (tick == next) mc.displayGuiScreen(new Grid(worn(), false));
        if (tick == next + 5) shot("gastos-e-encantados");
        next += 6;
        if (tick == next) mc.displayGuiScreen(new Grid(worn(), true));
        if (tick == next + 5) shot("encantados-desenho-moderno");
        if (tick == next + 6) {
            ReflectionHelper.setPrivateValue(GuiContainerCreative.class, null, tab(), "selectedTabIndex", "field_147058_w");
            mc.displayGuiScreen(new GuiContainerCreative(mc.thePlayer));
        }
        if (tick == next + 14) shot("aba-do-criativo");
        if (tick == next + 15) {
            for (ItemStack stack : all) if (ModelManager.INSTANCE.getItemModel(stack) == null)
                System.out.println("CREATEDEV item sem modelo: " + stack.getItem()
                    .getUnlocalizedName());
            FMLCommonHandler.instance()
                .exitJava(0, false);
        }
    }

    /** Da esquerda para a direita: encerar, tirar a cera e raspar. */
    private static void copper(boolean effects) {
        EntityPlayerMP player = server();
        int[] events = { LevelEvent.PARTICLES_AND_SOUND_WAX_ON, LevelEvent.PARTICLES_WAX_OFF, LevelEvent.PARTICLES_SCRAPE };
        for (int i = 0; i < events.length; i++) {
            BlockPos pos = new BlockPos(
                (int) Math.floor(player.posX) - 2 + i * 2,
                5,
                (int) Math.floor(player.posZ) - 3);
            if (effects) player.worldObj.levelEvent(null, events[i], pos, 0);
            else player.worldObj.setBlock(
                pos.getX(),
                pos.getY(),
                pos.getZ(),
                (Block) Block.blockRegistry.getObject("create:copper_shingles"));
        }
    }

    /** Cobre a tela com a textura que o capacete de papelão do Create usa. */
    private static final class Blur extends Gui implements IClientItemExtensions {

        Blur() {
            super(Minecraft.getMinecraft());
        }

        @Override
        public void renderHelmetOverlay(ItemStack stack, EntityPlayer player, int width, int height, float partialTick) {
            Minecraft mc = Minecraft.getMinecraft();
            renderTextureOverlay(
                new GuiGraphics(
                    mc,
                    mc.renderBuffers()
                        .bufferSource()),
                new ResourceLocation("create", "textures/misc/package_blur.png"),
                1);
        }
    }

    private static int tab() {
        for (CreativeTabs tab : CreativeTabs.creativeTabArray)
            if (tab != null && tab.getIconItemStack() != null && tab.getClass()
                .getName()
                .startsWith("com.akashic")) return tab.getTabIndex();
        throw new IllegalStateException("A aba não existe");
    }

    private static List<ItemStack> worn() {
        List<ItemStack> list = new ArrayList<>();
        for (String name : new String[] { "cardboard_helmet", "cardboard_chestplate", "potato_cannon", "extendo_grip",
            "netherite_diving_boots", "sand_paper" }) for (int i = 0; i < 4; i++) {
                ItemStack stack = ItemChecks.stack(name);
                if (i > 0) stack.setItemDamage(stack.getMaxDamage() * i / 4);
                if (i % 2 == 1) stack.addEnchantment(Enchantment.unbreaking, 1);
                list.add(stack);
            }
        ItemStack sword = new ItemStack(Items.diamond_sword);
        sword.setItemDamage(800);
        sword.addEnchantment(Enchantment.sharpness, 1);
        list.add(sword);
        return list;
    }

    private static EntityPlayerMP server() {
        return (EntityPlayerMP) MinecraftServer.getServer()
            .getConfigurationManager().playerEntityList.get(0);
    }

    private static void hold(ItemStack stack, boolean enchanted) {
        if (enchanted) stack.addEnchantment(Enchantment.unbreaking, 1);
        server().inventory.setInventorySlotContents(server().inventory.currentItem, stack);
    }

    private static void build() {
        EntityPlayerMP player = server();
        WorldServer world = player.getServerForPlayer();
        world.setWorldTime(6000);
        int x = (int) Math.floor(player.posX), z = (int) Math.floor(player.posZ);
        String[] ground = { "brass_ingot", "cardboard_sword", "andesite_ladder", "extendo_grip", "cogwheel",
            "bar_of_chocolate" };
        for (int i = 0; i < ground.length; i++) {
            EntityItem item = new EntityItem(world, x - 2.5 + i, 4.3, z - 3.5, ItemChecks.stack(ground[i]));
            item.motionX = item.motionY = item.motionZ = 0;
            item.delayBeforeCanPickup = 32767;
            world.spawnEntityInWorld(item);
            world.setBlock(x - 3 + i, 5, z - 6, Blocks.stone);
            world.setBlock(x - 3 + i, 6, z - 6, Blocks.stone);
            EntityItemFrame frame = new EntityItemFrame(world, x - 3 + i, 5, z - 6, 0);
            frame.setDisplayedItem(ItemChecks.stack(ground[i]));
            world.spawnEntityInWorld(frame);
        }
        for (int i = 0; i < 2; i++) {
            EntityZombie zombie = new EntityZombie(world);
            zombie.setLocationAndAngles(x - 4.5 + i * 9, 4, z - 5, 0, 0);
            zombie.rotationYawHead = zombie.renderYawOffset = 0;
            zombie.getEntityAttribute(net.minecraft.entity.SharedMonsterAttributes.movementSpeed)
                .setBaseValue(0);
            String[] parts = i == 0
                ? new String[] { "cardboard_boots", "cardboard_leggings", "cardboard_chestplate", "cardboard_helmet" }
                : new String[] { "netherite_diving_boots", null, "netherite_backtank", "netherite_diving_helmet" };
            for (int p = 0; p < 4; p++)
                if (parts[p] != null) zombie.setCurrentItemOrArmor(p + 1, ItemChecks.stack(parts[p]));
            // O da esquerda usa o brilho do próprio 1.7.10, para comparar.
            zombie.getEquipmentInSlot(3)
                .addEnchantment(Enchantment.protection, 1);
            zombie.setCurrentItemOrArmor(0, ItemChecks.stack("cardboard_sword"));
            world.spawnEntityInWorld(zombie);
        }
        String[] parts = { "boots", "leggings", "chestplate", "helmet" };
        for (int i = 0; i < 4; i++) player.inventory.armorInventory[i] = ItemChecks.stack("cardboard_" + parts[i]);
        player.playerNetServerHandler.setPlayerLocation(x + 0.5, 4, z + 0.5, 180, 8);
    }

    private static void shot(String name) {
        Minecraft mc = Minecraft.getMinecraft();
        ScreenShotHelper.saveScreenshot(new File("."), name + ".png", mc.displayWidth, mc.displayHeight, mc.getFramebuffer());
        System.out.println("CREATEDEV foto " + name);
    }

    /** Desenha uma lista de itens pelo mesmo caminho dos inventários do 1.7.10. */
    private static final class Grid extends GuiScreen {

        private static final int COLUMNS = 23, PAGE = COLUMNS * 13;

        private final List<ItemStack> items;

        private final boolean modern;

        /** @param modern desenha pelo ItemRenderer da camada, que é o que o código do Create chama */
        Grid(List<ItemStack> items, boolean modern) {
            this.items = items;
            this.modern = modern;
        }

        private static void drawModern(ItemStack stack, int x, int y) {
            GuiBufferSource buffer = new GuiBufferSource();
            Lighting.setupForFlatItems();
            PoseStack pose = new PoseStack();
            pose.translate(x + 8, y + 8, 100);
            pose.scale(16, -16, 16);
            ItemRenderer.INSTANCE.renderStatic(
                stack,
                ItemDisplayContext.GUI,
                LightTexture.FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY,
                pose,
                buffer,
                null,
                0);
            buffer.endBatch();
            Lighting.setupFor3DItems();
        }

        @Override
        public void drawScreen(int mouseX, int mouseY, float partial) {
            drawRect(0, 0, width, height, 0xFF8B8B8B);
            RenderHelper.enableGUIStandardItemLighting();
            GL11.glEnable(GL12.GL_RESCALE_NORMAL);
            for (int i = 0; i < items.size(); i++) {
                int x = 2 + i % COLUMNS * 18, y = 2 + i / COLUMNS * 18;
                if (modern) {
                    drawModern(items.get(i), x, y);
                    continue;
                }
                RenderItem.getInstance()
                    .renderItemAndEffectIntoGUI(fontRendererObj, mc.getTextureManager(), items.get(i), x, y);
                RenderItem.getInstance()
                    .renderItemOverlayIntoGUI(fontRendererObj, mc.getTextureManager(), items.get(i), x, y);
            }
            RenderHelper.disableStandardItemLighting();
        }
    }
}
