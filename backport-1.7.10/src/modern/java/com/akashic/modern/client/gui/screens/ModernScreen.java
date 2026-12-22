package com.akashic.modern.client.gui.screens;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.input.Keyboard;

import com.akashic.modern.blaze3d.platform.InputConstants;
import com.akashic.modern.client.gui.GuiFrame;
import com.akashic.modern.client.gui.GuiGraphics;
import com.akashic.modern.client.gui.components.Renderable;
import com.akashic.modern.client.gui.components.events.ContainerEventHandler;
import com.akashic.modern.client.gui.components.events.GuiEventListener;
import com.akashic.modern.client.gui.narration.NarratableEntry;
import com.akashic.modern.client.renderer.CubeMap;
import com.akashic.modern.client.renderer.PanoramaRenderer;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.util.FormattedCharSequence;

/** Tela com os métodos do jogo moderno. O que o 1.7.10 chama é traduzido para eles. */
public abstract class ModernScreen extends GuiScreen implements ContainerEventHandler {

    public static final CubeMap CUBE_MAP = new CubeMap(new ResourceLocation("textures/gui/title/background/panorama"));
    public static final PanoramaRenderer PANORAMA = new PanoramaRenderer(CUBE_MAP);

    /** Os dois tons do véu que o 1.7.10 põe atrás das telas. */
    static final int VEIL_TOP = 0xC0101010;
    static final int VEIL_BOTTOM = 0xD0101010;
    /** O véu das telas do jogo moderno, bem mais leve. */
    private static final int MENU_BACKGROUND = 0x40000000;

    protected final Component title;
    protected Minecraft minecraft;
    protected FontRenderer font;
    private final ScreenWidgets widgets = new ScreenWidgets();
    public final List<Renderable> renderables = widgets.renderables;
    private final ScreenInput input = new ScreenInput();
    private boolean initialized;
    private boolean open;

    protected ModernScreen(Component title) {
        this.title = title;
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
        if (initialized) {
            repositionElements();
            return;
        }
        initialized = true;
        init();
        setInitialFocus();
    }

    protected void init() {}

    protected void repositionElements() {
        rebuildWidgets();
    }

    protected void rebuildWidgets() {
        clearWidgets();
        setFocused(null);
        init();
        setInitialFocus();
    }

    protected void setInitialFocus() {}

    protected void setInitialFocus(GuiEventListener child) {
        setFocused(child);
    }

    @Override
    public final void updateScreen() {
        tick();
    }

    @Override
    public void tick() {}

    @Override
    public final void onGuiClosed() {
        open = false;
        Keyboard.enableRepeatEvents(false);
        removed();
    }

    @Override
    public void removed() {}

    @Override
    public void onClose() {
        minecraft.displayGuiScreen(null);
    }

    public boolean shouldCloseOnEsc() {
        return true;
    }

    @Override
    public final boolean doesGuiPauseGame() {
        return isPauseScreen();
    }

    @Override
    public boolean isPauseScreen() {
        return true;
    }

    // Componentes

    protected <T extends GuiEventListener & Renderable & NarratableEntry> T addRenderableWidget(T widget) {
        return widgets.add(widget, true);
    }

    protected <T extends Renderable> T addRenderableOnly(T renderable) {
        renderables.add(renderable);
        return renderable;
    }

    protected <T extends GuiEventListener & NarratableEntry> T addWidget(T widget) {
        return widgets.add(widget, false);
    }

    protected void removeWidget(GuiEventListener widget) {
        widgets.remove(widget);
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
        GuiGraphics graphics = GuiFrame.begin();
        try {
            render(graphics, mouseX, mouseY, partialTick);
            TooltipPass.render(graphics, mouseX, mouseY);
        } finally {
            GuiFrame.end();
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        for (Renderable renderable : renderables) renderable.render(graphics, mouseX, mouseY, partialTick);
    }

    /** O jogo moderno também desfoca o mundo atrás; ver as divergências do port. */
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (minecraft.theWorld == null) renderPanorama(graphics, partialTick);
        renderMenuBackground(graphics);
    }

    protected void renderPanorama(GuiGraphics graphics, float partialTick) {
        PANORAMA.render(graphics, width, height, 1, partialTick);
    }

    protected void renderMenuBackground(GuiGraphics graphics) {
        renderMenuBackground(graphics, 0, 0, width, height);
    }

    protected void renderMenuBackground(GuiGraphics graphics, int x, int y, int width, int height) {
        graphics.fill(x, y, x + width, y + height, MENU_BACKGROUND);
    }

    public void renderTransparentBackground(GuiGraphics graphics) {
        graphics.fillGradient(0, 0, width, height, VEIL_TOP, VEIL_BOTTOM);
    }

    public void setTooltipForNextRenderPass(List<FormattedCharSequence> lines) {
        TooltipPass.set(lines);
    }

    public void setTooltipForNextRenderPass(Component text) {
        TooltipPass.set(font.split(text, 170));
    }

    // Mouse e teclado. O 1.7.10 lê um evento do LWJGL por vez.

    @Override
    public final void handleMouseInput() {
        double wheel = input.readMouse(this);
        double x = input.mouseX, y = input.mouseY;
        if (input.dragX != 0 || input.dragY != 0) mouseMoved(x, y);
        if (wheel != 0) mouseScrolled(x, y, 0, wheel);
        super.handleMouseInput();
    }

    @Override
    protected final void mouseClicked(int x, int y, int button) {
        mouseClicked(input.mouseX, input.mouseY, button);
    }

    @Override
    protected final void mouseMovedOrUp(int x, int y, int button) {
        mouseReleased(input.mouseX, input.mouseY, button);
    }

    @Override
    protected final void mouseClickMove(int x, int y, int button, long time) {
        mouseDragged(input.mouseX, input.mouseY, button, input.dragX, input.dragY);
    }

    @Override
    public final void handleKeyboardInput() {
        ScreenInput.handleReleased(this);
        super.handleKeyboardInput();
    }

    @Override
    protected final void keyTyped(char c, int key) {
        if (key != 0) keyPressed(ScreenInput.keyCode(key), key, ScreenInput.modifiers());
        if (ScreenInput.isPrintable(c) && (open || minecraft.currentScreen == this))
            charTyped(c, ScreenInput.modifiers());
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == InputConstants.KEY_ESCAPE && shouldCloseOnEsc()) {
            onClose();
            return true;
        }
        if (ContainerEventHandler.super.keyPressed(keyCode, scanCode, modifiers)) return true;
        return keyCode == InputConstants.KEY_TAB && !hasControlDown() && moveFocus(!hasShiftDown());
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return true;
    }

    // Teclas de apoio

    public static boolean hasShiftDown() {
        return isShiftKeyDown();
    }

    /** No Mac é a tecla Command. */
    public static boolean hasControlDown() {
        return isCtrlKeyDown();
    }

    public static boolean hasAltDown() {
        return Keyboard.isKeyDown(Keyboard.KEY_LMENU) || Keyboard.isKeyDown(Keyboard.KEY_RMENU);
    }

    private static boolean onlyControl(int keyCode, int wanted) {
        return keyCode == wanted && hasControlDown() && !hasShiftDown() && !hasAltDown();
    }

    public static boolean isCut(int keyCode) {
        return onlyControl(keyCode, InputConstants.KEY_X);
    }

    public static boolean isPaste(int keyCode) {
        return onlyControl(keyCode, InputConstants.KEY_V);
    }

    public static boolean isCopy(int keyCode) {
        return onlyControl(keyCode, InputConstants.KEY_C);
    }

    public static boolean isSelectAll(int keyCode) {
        return onlyControl(keyCode, InputConstants.KEY_A);
    }
}
