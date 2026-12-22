package com.akashic.modern.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;

import com.akashic.modern.client.DeltaTracker;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.util.FastColor;
import com.akashic.modern.util.Mth;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** O título e o subtítulo grandes no meio da tela, que o 1.7.10 não tem. */
public final class Titles {

    static final Titles INSTANCE = new Titles();

    /** Menos que isso é tão transparente que o jogo desenharia o texto opaco. */
    private static final int LOWEST_ALPHA = 8;

    private int fadeIn = 10;
    private int stay = 70;
    private int fadeOut = 20;
    /** Quanto falta para sumir, em ticks. */
    private int left;
    private Component title;
    private Component subtitle;

    private Titles() {}

    void setTimes(int fadeIn, int stay, int fadeOut) {
        if (fadeIn >= 0) this.fadeIn = fadeIn;
        if (stay >= 0) this.stay = stay;
        if (fadeOut >= 0) this.fadeOut = fadeOut;
        if (left > 0) left = total();
    }

    /** O subtítulo só aparece junto com o próximo título. */
    void setSubtitle(Component text) {
        subtitle = text;
    }

    void setTitle(Component text) {
        title = text;
        left = total();
    }

    void clear() {
        title = null;
        subtitle = null;
        left = 0;
    }

    private int total() {
        return fadeIn + stay + fadeOut;
    }

    @SubscribeEvent
    public void afterTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || left == 0) return;
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft.theWorld == null) clear();
        else if (!minecraft.isGamePaused() && --left == 0) clear();
    }

    void render(GuiGraphics graphics, DeltaTracker delta) {
        if (title == null || left <= 0) return;
        float remaining = left - delta.getGameTimeDeltaPartialTick(false);
        float visible = 1;
        if (left > fadeOut + stay) visible = (total() - remaining) / fadeIn;
        else if (left <= fadeOut) visible = remaining / fadeOut;
        int alpha = Mth.clamp((int) (visible * 255), 0, 255);
        if (alpha <= LOWEST_ALPHA) return;

        int color = FastColor.ARGB32.color(alpha, 0xFFFFFF);
        line(graphics, title, 4, -10, color);
        if (subtitle != null) line(graphics, subtitle, 2, 5, color);
    }

    private static void line(GuiGraphics graphics, Component text, float scale, int y, int color) {
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        graphics.pose()
            .pushPose();
        graphics.pose()
            .translate(graphics.guiWidth() / 2, graphics.guiHeight() / 2, 0);
        graphics.pose()
            .scale(scale, scale, scale);
        graphics.drawCenteredString(font, text, 0, y, color);
        graphics.pose()
            .popPose();
    }
}
