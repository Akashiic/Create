package com.akashic.modern.client.gui.screens.inventory;

import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;

import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

import com.akashic.modern.blaze3d.platform.InputConstants;
import com.akashic.modern.client.gui.GuiFrame;
import com.akashic.modern.client.gui.GuiGraphics;
import com.akashic.modern.client.gui.components.Renderable;
import com.akashic.modern.client.gui.components.events.ContainerEventHandler;
import com.akashic.modern.client.gui.components.events.GuiEventListener;
import com.akashic.modern.client.gui.narration.NarratableEntry;
import com.akashic.modern.client.gui.screens.ModernScreen;
import com.akashic.modern.client.gui.screens.ScreenInput;
import com.akashic.modern.client.gui.screens.ScreenWidgets;
import com.akashic.modern.client.gui.screens.TooltipPass;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.world.inventory.ClickType;
import com.akashic.modern.world.inventory.Slot;

/**
 * Tela de inventário com os métodos do jogo moderno. Os espaços continuam a cargo do {@link GuiContainer}, para que o NEI
 * e os outros mods que mexem nele funcionem nas telas do port.
 */
public abstract class AbstractContainerScreen<T extends Container> extends GuiContainer
    implements ContainerEventHandler, MenuAccess<T> {

    private static final int VEIL_TOP = 0xC0101010;
    private static final int VEIL_BOTTOM = 0xD0101010;
    private static final int LABEL_COLOR = 0x404040;
    private static final int SLOT_COLOR = 0x80FFFFFF;

    /** De onde vêm as linhas da dica de um item. O NEI, quando presente, acrescenta as dele. */
    private static BiFunction<GuiContainer, ItemStack, List<Component>> tooltipLines = (screen, stack) -> GuiGraphics
        .getTooltipFromItem(Minecraft.getMinecraft(), stack);

    protected final T menu;
    protected final Component title;
    protected final Component playerInventoryTitle;
    protected Minecraft minecraft;
    protected FontRenderer font;
    protected int imageWidth = 176;
    protected int imageHeight = 166;
    protected int leftPos;
    protected int topPos;
    protected int titleLabelX = 8;
    protected int titleLabelY = 6;
    protected int inventoryLabelX = 8;
    protected int inventoryLabelY;
    /** O espaço sob o mouse, ou {@code null}. */
    protected Slot hoveredSlot;

    private final ScreenWidgets widgets = new ScreenWidgets();
    public final List<Renderable> renderables = widgets.renderables;
    private final ScreenInput input = new ScreenInput();
    private GuiGraphics graphics;
    private float partialTick;
    private boolean initialized;
    private boolean open;
    private char typedChar;
    private int typedKey;
    /** Há quanto tempo o botão do mouse está apertado. */
    private long heldTime;

    public AbstractContainerScreen(T menu, InventoryPlayer inventory, Component title) {
        super(menu);
        this.menu = menu;
        this.title = title;
        playerInventoryTitle = Component.translatable(inventory.getInventoryName());
        inventoryLabelY = imageHeight - 94;
    }

    public static void setTooltipLines(BiFunction<GuiContainer, ItemStack, List<Component>> lines) {
        tooltipLines = lines;
    }

    public static boolean hasShiftDown() {
        return isShiftKeyDown();
    }

    public static boolean hasControlDown() {
        return isCtrlKeyDown();
    }

    public static boolean hasAltDown() {
        return ModernScreen.hasAltDown();
    }

    @Override
    public T getMenu() {
        return menu;
    }

    @Override
    public Component getTitle() {
        return title;
    }

    // Ciclo de vida

    @Override
    public final void setWorldAndResolution(Minecraft mc, int width, int height) {
        minecraft = mc;
        font = mc.fontRenderer;
        if (open) resize(mc, width, height);
        else {
            open = true;
            Keyboard.enableRepeatEvents(true);
            super.setWorldAndResolution(mc, width, height);
        }
    }

    @Override
    public void resize(Minecraft minecraft, int width, int height) {
        super.setWorldAndResolution(minecraft, width, height);
    }

    @Override
    public final void initGui() {
        pushLayout();
        super.initGui();
        if (initialized) repositionElements();
        else {
            initialized = true;
            init();
        }
        pushLayout();
    }

    protected void init() {
        leftPos = (width - imageWidth) / 2;
        topPos = (height - imageHeight) / 2;
    }

    protected void repositionElements() {
        rebuildWidgets();
    }

    protected void rebuildWidgets() {
        clearWidgets();
        setFocused(null);
        init();
    }

    /** Conta ao 1.7.10 onde está a janela, porque o código moderno muda os campos direto. */
    private void pushLayout() {
        xSize = imageWidth;
        ySize = imageHeight;
        guiLeft = leftPos;
        guiTop = topPos;
    }

    @Override
    public final void updateScreen() {
        tick();
    }

    @Override
    public final void tick() {
        super.updateScreen();
        if (minecraft.thePlayer != null && minecraft.thePlayer.isEntityAlive() && !minecraft.thePlayer.isDead) containerTick();
    }

    protected void containerTick() {}

    @Override
    public final void onGuiClosed() {
        open = false;
        Keyboard.enableRepeatEvents(false);
        removed();
    }

    @Override
    public void removed() {
        super.onGuiClosed();
    }

    @Override
    public void onClose() {
        minecraft.thePlayer.closeScreen();
    }

    @Override
    public final boolean doesGuiPauseGame() {
        return isPauseScreen();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    // Componentes

    protected <W extends GuiEventListener & Renderable & NarratableEntry> W addRenderableWidget(W widget) {
        return widgets.add(widget, true);
    }

    protected <W extends Renderable> W addRenderableOnly(W renderable) {
        renderables.add(renderable);
        return renderable;
    }

    protected <W extends GuiEventListener & NarratableEntry> W addWidget(W widget) {
        return widgets.add(widget, false);
    }

    protected void removeWidget(GuiEventListener widget) {
        widgets.remove(widget);
    }

    /** Para quem põe componentes de fora da tela. */
    public final ScreenWidgets widgets() {
        return widgets;
    }

    protected void clearWidgets() {
        widgets.clear();
    }

    @Override
    public List<? extends GuiEventListener> children() {
        return widgets.children();
    }

    @Override
    public GuiEventListener getFocused() {
        return widgets.getFocused();
    }

    @Override
    public void setFocused(GuiEventListener child) {
        widgets.setFocused(child);
    }

    @Override
    public final boolean isDragging() {
        return widgets.isDragging();
    }

    @Override
    public final void setDragging(boolean dragging) {
        widgets.setDragging(dragging);
    }

    // Desenho

    @Override
    public final void drawScreen(int mouseX, int mouseY, float partialTick) {
        pushLayout();
        graphics = GuiFrame.begin();
        try {
            render(graphics, mouseX, mouseY, partialTick);
            TooltipPass.render(graphics, mouseX, mouseY);
        } finally {
            GuiFrame.end();
        }
    }

    /** Fundo, componentes, espaços, textos e o item na mão do mouse. */
    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.graphics = graphics;
        this.partialTick = partialTick;
        // Quem desenha os espaços é o 1.7.10. Ele chama de volta os métodos logo abaixo.
        super.drawScreen(mouseX, mouseY, partialTick);
        GuiFrame.resetState();
        hoveredSlot = modern$getHoveredSlot() instanceof Slot slot ? slot : null;
    }

    @Override
    public final void drawDefaultBackground() {
        renderBackground(graphics, mouseX(), mouseY(), partialTick);
    }

    @Override
    protected final void drawGuiContainerBackgroundLayer(float partialTick, int mouseX, int mouseY) {
        for (Renderable renderable : renderables) renderable.render(graphics, mouseX, mouseY, partialTick);
        graphics.flush();
        // Daqui para a frente o 1.7.10 desenha os espaços, com o corte de transparência dele.
        GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glColor4f(1, 1, 1, 1);
    }

    @Override
    protected final void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        hoveredSlot = modern$getHoveredSlot() instanceof Slot slot ? slot : null;
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_LIGHTING_BIT);
        RenderHelper.disableStandardItemLighting();
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glAlphaFunc(GL11.GL_GREATER, 0);
        renderLabels(graphics, mouseX, mouseY);
        graphics.flush();
        GL11.glPopAttrib();
        GL11.glColor4f(1, 1, 1, 1);
    }

    /** A dica do item sob o mouse sai por {@link #renderTooltip}. */
    @Override
    protected final void renderToolTip(ItemStack stack, int x, int y) {}

    private int mouseX() {
        return (int) (minecraft.mouseHandler()
            .xpos() * width / minecraft.displayWidth);
    }

    private int mouseY() {
        return (int) (minecraft.mouseHandler()
            .ypos() * height / minecraft.displayHeight);
    }

    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderTransparentBackground(graphics);
        renderBg(graphics, partialTick, mouseX, mouseY);
    }

    public void renderTransparentBackground(GuiGraphics graphics) {
        graphics.fillGradient(0, 0, width, height, VEIL_TOP, VEIL_BOTTOM);
    }

    /** A cor do véu sobre o espaço sob o mouse. */
    public int getSlotColor(int slot) {
        return SLOT_COLOR;
    }

    protected abstract void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY);

    /** Desenhado com a origem no canto da janela. */
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, LABEL_COLOR, false);
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, LABEL_COLOR, false);
    }

    protected void renderTooltip(GuiGraphics graphics, int x, int y) {
        if (minecraft.thePlayer.inventory.getItemStack() != null || hoveredSlot == null || !hoveredSlot.hasItem()) return;
        ItemStack stack = hoveredSlot.getItem();
        graphics.renderTooltip(font, getTooltipFromContainerItem(stack), Optional.empty(), stack, x, y);
    }

    protected List<Component> getTooltipFromContainerItem(ItemStack stack) {
        return tooltipLines.apply(this, stack);
    }

    // Mouse e teclado. Passam primeiro pelos componentes e depois pelos espaços do 1.7.10.

    @Override
    public final void handleMouseInput() {
        double wheel = input.readMouse(this);
        if (input.dragX != 0 || input.dragY != 0) mouseMoved(input.mouseX, input.mouseY);
        // O NEI lê a roda em super; não chega lá se um componente já a usou.
        if (wheel != 0 && mouseScrolled(input.mouseX, input.mouseY, 0, wheel)) return;
        super.handleMouseInput();
    }

    @Override
    protected final void mouseClicked(int x, int y, int button) {
        mouseClicked(input.mouseX, input.mouseY, button);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (ContainerEventHandler.super.mouseClicked(mouseX, mouseY, button)) return true;
        pushLayout();
        super.mouseClicked((int) mouseX, (int) mouseY, button);
        return true;
    }

    @Override
    protected final void mouseMovedOrUp(int x, int y, int button) {
        mouseReleased(input.mouseX, input.mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        ContainerEventHandler.super.mouseReleased(mouseX, mouseY, button);
        super.mouseMovedOrUp((int) mouseX, (int) mouseY, button);
        return true;
    }

    @Override
    protected final void mouseClickMove(int x, int y, int button, long time) {
        heldTime = time;
        mouseDragged(input.mouseX, input.mouseY, button, input.dragX, input.dragY);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (ContainerEventHandler.super.mouseDragged(mouseX, mouseY, button, dragX, dragY)) return true;
        super.mouseClickMove((int) mouseX, (int) mouseY, button, heldTime);
        return true;
    }

    @Override
    public final void handleKeyboardInput() {
        ScreenInput.handleReleased(this);
        super.handleKeyboardInput();
    }

    /** O NEI chama isto depois de ver se a tecla era para ele. */
    @Override
    protected final void keyTyped(char c, int key) {
        typedChar = c;
        typedKey = key;
        if (key != 0) keyPressed(ScreenInput.keyCode(key), key, ScreenInput.modifiers());
        if (ScreenInput.isPrintable(c) && open) charTyped(c, ScreenInput.modifiers());
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == InputConstants.KEY_ESCAPE) {
            onClose();
            return true;
        }
        if (ContainerEventHandler.super.keyPressed(keyCode, scanCode, modifiers)) return true;
        if (keyCode == InputConstants.KEY_TAB && moveFocus(!isShiftKeyDown())) return true;
        if (scanCode == minecraft.gameSettings.keyBindInventory.getKeyCode()) {
            onClose();
            return true;
        }
        // Barra de itens, copiar e soltar.
        if (scanCode == typedKey) super.keyTyped(typedChar, typedKey);
        return true;
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return true;
    }

    // Espaços

    /** Coordenadas a partir do canto da janela. */
    protected boolean isHovering(int x, int y, int width, int height, double mouseX, double mouseY) {
        return func_146978_c(x, y, width, height, (int) mouseX, (int) mouseY);
    }

    protected void slotClicked(Slot slot, int slotId, int button, ClickType type) {
        handleMouseClick(slot, slotId, button, type.ordinal());
    }

    public Slot getSlotUnderMouse() {
        return hoveredSlot;
    }

    public int getGuiLeft() {
        return leftPos;
    }

    public int getGuiTop() {
        return topPos;
    }

    public int getXSize() {
        return imageWidth;
    }

    public int getYSize() {
        return imageHeight;
    }
}
