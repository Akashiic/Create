package createdev;

import java.io.File;
import java.util.List;
import java.util.stream.IntStream;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiIngameMenu;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.ScreenShotHelper;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;

import org.lwjgl.input.Mouse;

import com.akashic.modern.client.gui.GuiGraphics;
import com.akashic.modern.client.gui.HudLayers;
import com.akashic.modern.client.gui.ItemDecorations;
import com.akashic.modern.client.gui.components.AbstractWidget;
import com.akashic.modern.client.gui.components.Button;
import com.akashic.modern.client.gui.components.EditBox;
import com.akashic.modern.client.gui.components.ObjectSelectionList;
import com.akashic.modern.client.gui.components.Tooltip;
import com.akashic.modern.client.gui.screens.ConfirmLinkScreen;
import com.akashic.modern.client.gui.screens.ModernScreen;
import com.akashic.modern.client.gui.screens.inventory.InventoryScreen;
import com.akashic.modern.neoforge.client.event.ScreenEvent;
import com.akashic.modern.neoforge.client.gui.VanillaGuiLayers;
import com.akashic.modern.neoforge.common.NeoForge;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.network.chat.Style;
import com.akashic.modern.world.ScreenTitles;
import com.akashic.modern.world.SimpleMenuProvider;
import com.akashic.modern.world.inventory.ChestMenu;
import com.akashic.modern.world.inventory.DispenserMenu;
import com.akashic.modern.world.inventory.MenuType;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** Abre as telas da camada uma por uma, mexe nelas, tira fotos e fecha o jogo. */
public class ScreenScene {

    private static final InventoryBasic CHEST = new InventoryBasic("teste", false, 27);

    private int waited;
    private int ticks = -1;

    public ScreenScene() {
        NeoForge.EVENT_BUS.addListener(ScreenEvent.Init.Post.class, ScreenScene::addButton);
        HudLayers.registerAbove(
            VanillaGuiLayers.AIR_LEVEL,
            new ResourceLocation("createdev", "teste"),
            (graphics, delta) -> {
                graphics.fill(4, 4, 124, 30, 0x80000000);
                graphics.drawString(Minecraft.getMinecraft().fontRenderer, "Camada do HUD", 26, 13, 0xFFD060);
                graphics.renderItem(item("create:cogwheel"), 6, 9);
            });
        ItemDecorations.register(Items.diamond_sword, (graphics, font, stack, x, y) -> {
            graphics.fill(x, y, x + 5, y + 5, 0xFFFF00FF);
            return true;
        });
    }

    private static ItemStack item(String name) {
        return new ItemStack((Item) Item.itemRegistry.getObject(name));
    }

    /** Como o botão de configuração do Create: ao lado do botão que tem um certo nome. */
    private static void addButton(ScreenEvent.Init.Post event) {
        String key = event.getScreen() instanceof GuiMainMenu ? "fml.menu.mods"
            : event.getScreen() instanceof GuiIngameMenu ? "menu.shareToLan" : null;
        if (key == null) return;
        String wanted = Component.translatable(key)
            .getString();
        event.getListenersList()
            .stream()
            .map(AbstractWidget.class::cast)
            .filter(
                w -> w.getMessage()
                    .getString()
                    .equals(wanted))
            .findFirst()
            .ifPresent(w -> event.addListener(new ItemButton(w.getX() - 24, w.getY())));
    }

    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (ticks < 0) {
            if (!(mc.currentScreen instanceof GuiMainMenu)) return;
            if (++waited == 40) shot("tela-de-titulo");
            if (waited < 45) return;
            ticks = 0;
            mc.gameSettings.pauseOnLostFocus = false;
            mc.gameSettings.renderDistanceChunks = 4;
            WorldSettings settings = new WorldSettings(1, WorldSettings.GameType.SURVIVAL, false, false, WorldType.FLAT);
            settings.enableCommands();
            mc.launchIntegratedServer("telas" + System.currentTimeMillis(), "telas", settings);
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
        if (tick == 30) server().inventory.addItemStackToInventory(new ItemStack(Items.diamond_sword));
        if (tick == 31) server().inventory.addItemStackToInventory(new ItemStack(item("create:shaft").getItem(), 40));
        if (tick == 45) shot("hud");
        if (tick == 46) mc.displayGuiScreen(new GuiInventory(mc.thePlayer));
        if (tick == 55) shot("inventario-com-enfeite");
        if (tick == 56) mc.displayGuiScreen(new Demo());
        if (tick == 60) ((Demo) mc.currentScreen).use();
        if (tick == 70) shot("componentes");
        if (tick == 71) mc.displayGuiScreen(new ConfirmLinkScreen(yes -> {}, "https://wiki.createmod.net", true));
        if (tick == 80) shot("abrir-endereco");
        if (tick == 81) mc.displayGuiScreen(new GuiIngameMenu());
        if (tick == 90) shot("menu-do-jogo");
        if (tick == 91) mc.displayGuiScreen(null);
        if (tick == 95) {
            CHEST.setInventorySlotContents(0, new ItemStack(Items.apple, 10));
            CHEST.setInventorySlotContents(13, item("create:cogwheel"));
            server().openMenu(
                new SimpleMenuProvider(
                    (id, inventory, player) -> new ChestMenu(MenuType.GENERIC_9x3, id, inventory, CHEST, 3),
                    Component.literal("Baú de teste")));
        }
        if (tick == 105) hover(mc, 176, 168, 80, 36);
        if (tick == 110) shot("bau");
        // Clique normal nas maçãs, solta no quinto espaço, e manda a engrenagem para o inventário com Shift.
        if (tick == 111) click(mc, 0, 0, 0);
        if (tick == 113) click(mc, 4, 1, 0);
        if (tick == 115) click(mc, 13, 0, 1);
        if (tick == 130) {
            shot("bau-depois");
            System.out.println("CREATEDEV baú no servidor: " + contents(CHEST));
            System.out.println("CREATEDEV baú no cliente: " + mc.thePlayer.openContainer.getInventory());
            System.out.println("CREATEDEV mão do servidor: " + server().inventory.getItemStack());
        }
        if (tick == 131) server().openMenu(
            new SimpleMenuProvider(
                (id, inventory, player) -> new DispenserMenu(id, inventory),
                Component.translatable("container.dispenser")));
        if (tick == 145) shot("ejetor");
        if (tick == 146) server().displayClientMessage(
            Component.literal("Mensagem na barra")
                .withStyle(EnumChatFormatting.GREEN),
            true);
        if (tick == 147) mc.thePlayer.closeScreen();
        if (tick == 155) {
            shot("mensagem");
            System.out.println("CREATEDEV nível de comandos 2: " + mc.thePlayer.hasPermissions(2));
            System.out.println("CREATEDEV menu do servidor depois de fechar: " + server().openContainer);
        }
        if (tick == 156) {
            ScreenTitles.send(server(), new ScreenTitles.Times(5, 40, 5));
            ScreenTitles.send(server(), new ScreenTitles.Subtitle(Component.literal("Subtítulo menor").withStyle(EnumChatFormatting.GRAY)));
            ScreenTitles.send(server(), new ScreenTitles.Title(Component.literal("Título grande")));
        }
        if (tick == 175) shot("titulo");
        if (tick == 215) shot("titulo-sumiu");
        if (tick == 220) FMLCommonHandler.instance()
            .exitJava(0, false);
    }

    /** Leva o mouse até um ponto de uma janela centralizada, para a dica do item aparecer. */
    private static void hover(Minecraft mc, int width, int height, int x, int y) {
        ScaledResolution size = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight);
        int left = (size.getScaledWidth() - width) / 2 + x + 8;
        int top = (size.getScaledHeight() - height) / 2 + y + 8;
        // No lwjgl3ify a altura aqui é contada de cima para baixo, ao contrário do Mouse.getY.
        Mouse.setCursorPosition(left * size.getScaleFactor(), top * size.getScaleFactor());
    }

    private static void click(Minecraft mc, int slot, int button, int mode) {
        mc.playerController.windowClick(mc.thePlayer.openContainer.windowId, slot, button, mode, mc.thePlayer);
    }

    private static List<String> contents(InventoryBasic inventory) {
        return IntStream.range(0, inventory.getSizeInventory())
            .filter(i -> inventory.getStackInSlot(i) != null)
            .mapToObj(i -> i + "=" + inventory.getStackInSlot(i))
            .toList();
    }

    private static EntityPlayerMP server() {
        return (EntityPlayerMP) MinecraftServer.getServer()
            .getConfigurationManager().playerEntityList.get(0);
    }

    private static void shot(String name) {
        Minecraft mc = Minecraft.getMinecraft();
        GuiScreen screen = mc.currentScreen;
        ScreenShotHelper.saveScreenshot(new File("."), name + ".png", mc.displayWidth, mc.displayHeight, mc.getFramebuffer());
        System.out.println(
            "CREATEDEV foto " + name
                + ": "
                + (screen == null ? "sem tela"
                    : screen.getClass()
                        .getName()));
    }

    private static final class ItemButton extends Button {

        ItemButton(int x, int y) {
            super(x, y, 20, 20, Component.literal(""), b -> System.out.println("CREATEDEV botão"), DEFAULT_NARRATION);
        }

        @Override
        protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            super.renderWidget(graphics, mouseX, mouseY, partialTick);
            graphics.renderItem(item("create:cogwheel"), getX() + 2, getY() + 2);
        }
    }

    /** Um pouco de cada componente. */
    private static final class Demo extends ModernScreen {

        private EditBox box;
        private Lines lines;

        Demo() {
            super(Component.literal("Tela de teste"));
        }

        @Override
        protected void init() {
            box = addRenderableWidget(new EditBox(font, 20, 40, 150, 18, Component.literal("texto")));
            addRenderableWidget(
                Button.builder(Component.literal("Botão"), b -> b.setMessage(Component.literal("Clicado")))
                    .bounds(20, 64, 72, 20)
                    .build());
            Button off = addRenderableWidget(
                Button.builder(Component.literal("Desligado"), b -> {})
                    .bounds(98, 64, 72, 20)
                    .build());
            off.active = false;
            addRenderableWidget(
                Button.builder(Component.literal("Com dica"), b -> {})
                    .bounds(20, 88, 150, 20)
                    .tooltip(Tooltip.create(Component.literal("Uma dica comprida o bastante para quebrar em duas linhas na tela")))
                    .build());
            lines = addRenderableWidget(new Lines(minecraft, 150, 90, 114));
        }

        /** Usa os componentes pelos mesmos métodos que o mouse e o teclado chamam. */
        void use() {
            mouseClicked(30.0, 45.0, 0);
            System.out.println("CREATEDEV foco: " + getFocused() + ", caixa " + box.isFocused());
            for (char c : "engrenagem ção".toCharArray()) charTyped(c, 0);
            mouseClicked(40.0, 70.0, 0);
            mouseReleased(40.0, 70.0, 0);
            setFocused(box);
            mouseScrolled(60, 140, 0, -2);
            System.out.println("CREATEDEV texto digitado: " + box.getValue());
        }

        @Override
        public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            super.render(graphics, mouseX, mouseY, partialTick);
            graphics.drawCenteredString(font, title, width / 2, 12, 0xFFFFFF);
            int x = 185, y = 40;
            graphics.drawString(
                font,
                Component.literal("Negrito ")
                    .withStyle(EnumChatFormatting.BOLD)
                    .append(
                        Component.literal("itálico ")
                            .withStyle(s -> Style.EMPTY.withItalic(true)))
                    .append(
                        Component.literal("cor #C87D3F")
                            .withStyle(s -> Style.EMPTY.withColor(0xC87D3F))),
                x,
                y,
                0xFFFFFF);
            graphics.drawString(font, "sem sombra", x, y + 12, 0x80FFFF, false);
            graphics.fillGradient(x, y + 26, x + 60, y + 44, 0xFFFF0000, 0xFF0000FF);
            graphics.renderOutline(x + 66, y + 26, 60, 18, 0xFFFFFFFF);
            graphics.enableScissor(x + 70, y + 30, x + 110, y + 40);
            graphics.fill(x, y, x + 200, y + 100, 0xFF00A000);
            graphics.disableScissor();

            List<ItemStack> stacks = List.of(
                item("create:shaft"),
                item("create:cogwheel"),
                new ItemStack(Items.diamond, 12),
                new ItemStack(Items.iron_pickaxe, 1, 100),
                new ItemStack(Items.diamond_sword));
            for (int i = 0; i < stacks.size(); i++) {
                graphics.renderItem(stacks.get(i), x + i * 20, y + 52);
                graphics.renderItemDecorations(font, stacks.get(i), x + i * 20, y + 52);
            }
            graphics.pose()
                .pushPose();
            graphics.pose()
                .translate(x, y + 74, 0);
            graphics.pose()
                .scale(3, 3, 3);
            graphics.renderItem(item("create:cogwheel"), 0, 0);
            graphics.pose()
                .popPose();
            graphics.fill(x + 60, y + 74, x + 110, y + 144, 0xFF000000);
            InventoryScreen.renderEntityInInventoryFollowsMouse(
                graphics,
                x + 60,
                y + 74,
                x + 110,
                y + 144,
                30,
                0.0625F,
                x + 200,
                y + 60,
                minecraft.thePlayer);
            graphics.renderTooltip(font, item("create:cogwheel"), x + 112, y + 90);
        }
    }

    private static final class Lines extends ObjectSelectionList<Line> {

        Lines(Minecraft minecraft, int width, int height, int y) {
            super(minecraft, width, height, y, 16);
            setX(20);
            for (int i = 1; i <= 12; i++) addEntry(new Line("Linha " + i));
            setSelected(children().get(2));
        }

        @Override
        public int getRowWidth() {
            return 120;
        }
    }

    private static final class Line extends ObjectSelectionList.Entry<Line> {

        private final String text;

        Line(String text) {
            this.text = text;
        }

        @Override
        public Component getNarration() {
            return Component.literal(text);
        }

        @Override
        public void render(GuiGraphics graphics, int index, int top, int left, int width, int height, int mouseX,
            int mouseY, boolean hovered, float partialTick) {
            graphics.drawString(Minecraft.getMinecraft().fontRenderer, text, left + 3, top + 2, 0xFFFFFF);
        }
    }
}
