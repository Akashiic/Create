package com.akashic.modern.client.gui.screens.inventory;

import java.util.List;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.input.Keyboard;

import com.akashic.modern.client.gui.GuiGraphics;
import com.akashic.modern.client.gui.components.Button;
import com.akashic.modern.client.gui.screens.ModernScreen;
import com.akashic.modern.core.component.DataComponents;
import com.akashic.modern.network.chat.CommonComponents;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.world.inventory.LecternMenu;
import com.akashic.modern.world.item.component.WritableBookContent;
import com.akashic.modern.world.item.component.WrittenBookContent;

/**
 * O livro aberto no atril. Virar a página muda a de todos os leitores, e quem não pode mexer no mundo não leva o livro.
 */
public class LecternScreen extends ModernScreen implements MenuAccess<LecternMenu> {

    private static final ResourceLocation BOOK = new ResourceLocation("textures/gui/book.png");
    private static final int SIZE = 192;
    private static final int TOP = 2;
    private static final int TEXT_X = 36;
    private static final int TEXT_Y = 32;
    private static final int TEXT_WIDTH = 114;
    private static final int BUTTONS_Y = 196;

    private final LecternMenu menu;
    private PageButton forward;
    private PageButton back;

    public LecternScreen(LecternMenu menu, InventoryPlayer inventory, Component title) {
        super(title);
        this.menu = menu;
    }

    @Override
    public LecternMenu getMenu() {
        return menu;
    }

    @Override
    protected void init() {
        if (minecraft.thePlayer.mayBuild()) {
            addRenderableWidget(
                Button.builder(CommonComponents.GUI_DONE, b -> onClose())
                    .bounds(width / 2 - 100, BUTTONS_Y, 98, 20)
                    .build());
            addRenderableWidget(
                Button.builder(Component.translatable("lectern.take_book"), b -> {
                    press(LecternMenu.BUTTON_TAKE_BOOK);
                    onClose();
                })
                    .bounds(width / 2 + 2, BUTTONS_Y, 98, 20)
                    .build());
        } else addRenderableWidget(
            Button.builder(CommonComponents.GUI_DONE, b -> onClose())
                .bounds(width / 2 - 100, BUTTONS_Y, 200, 20)
                .build());
        int left = (width - SIZE) / 2;
        forward = addRenderableWidget(
            new PageButton(left + 116, TOP + 157, true, b -> press(LecternMenu.BUTTON_NEXT_PAGE), true));
        back = addRenderableWidget(
            new PageButton(left + 43, TOP + 157, false, b -> press(LecternMenu.BUTTON_PREV_PAGE), true));
        updateButtons();
    }

    private void press(int button) {
        minecraft.playerController.sendEnchantPacket(menu.windowId, button);
    }

    private List<Component> pages() {
        WrittenBookContent written = menu.getBook()
            .get(DataComponents.WRITTEN_BOOK_CONTENT);
        if (written != null) return written.getPages(false);
        WritableBookContent draft = menu.getBook()
            .get(DataComponents.WRITABLE_BOOK_CONTENT);
        return draft == null ? List.of()
            : draft.getPages(false)
                .<Component>map(Component::literal)
                .toList();
    }

    private void updateButtons() {
        forward.visible = menu.getPage() < pages().size() - 1;
        back.visible = menu.getPage() > 0;
    }

    @Override
    public void tick() {
        updateButtons();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (super.keyPressed(keyCode, scanCode, modifiers)) return true;
        PageButton turn = keyCode == Keyboard.KEY_PRIOR ? back : keyCode == Keyboard.KEY_NEXT ? forward : null;
        if (turn == null) return false;
        if (turn.visible) turn.onPress();
        return true;
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderTransparentBackground(graphics);
        graphics.setColor(1, 1, 1, 1);
        graphics.blit(BOOK, (width - SIZE) / 2, TOP, 0, 0, SIZE, SIZE);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        List<Component> pages = pages();
        int left = (width - SIZE) / 2;
        int page = Math.min(menu.getPage(), Math.max(0, pages.size() - 1));
        Component number = Component.translatable("book.pageIndicator", page + 1, Math.max(pages.size(), 1));
        graphics.drawString(font, number, left + SIZE - 44 - font.width(number), TOP + 16, 0, false);
        if (!pages.isEmpty()) graphics.drawWordWrap(font, pages.get(page), left + TEXT_X, TOP + TEXT_Y - 2, TEXT_WIDTH, 0);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        minecraft.thePlayer.closeScreen();
    }
}
