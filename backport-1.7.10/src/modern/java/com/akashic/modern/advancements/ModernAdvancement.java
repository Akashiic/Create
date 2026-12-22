package com.akashic.modern.advancements;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.Achievement;
import net.minecraft.stats.StatFileWriter;
import net.minecraft.stats.StatisticsFile;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.JsonSerializableSet;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraftforge.common.util.FakePlayer;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Progresso do jogo moderno em cima das conquistas do 1.7.10. Muda o que as duas têm de diferente: não é preciso ter a
 * anterior para ganhar uma, o aviso na tela e o do chat são opcionais, há as secretas, e uma pode pedir vários itens.
 */
public class ModernAdvancement extends Achievement {

    /** Como o progresso aparece para os jogadores. */
    public record Display(boolean goal, boolean toast, boolean announce, boolean hidden) {}

    private static final List<ModernAdvancement> COLLECTED = new ArrayList<>();

    private final String titleKey;
    private final Display display;
    private final List<Predicate<ItemStack>> items;
    private final ModernAdvancement parent;
    private final List<ModernAdvancement> children = new ArrayList<>();

    /**
     * @param items os itens que o jogador precisa juntar, todos; vazia se quem dá o progresso é o código do mod
     */
    public ModernAdvancement(ResourceLocation id, String titleKey, int column, int row, ItemStack icon,
        ModernAdvancement parent, Display display, List<Predicate<ItemStack>> items) {
        super(id.toString(), id.toString(), column, row, icon, parent);
        this.titleKey = titleKey;
        this.display = display;
        this.items = List.copyOf(items);
        this.parent = parent;
        if (parent != null) parent.children.add(this);
        if (display.goal) setSpecial();
        if (!this.items.isEmpty()) COLLECTED.add(this);
        // Os itens já juntados ficam no arquivo de estatísticas do jogador.
        func_150953_b(JsonSerializableSet.class);
    }

    public Display display() {
        return display;
    }

    // Quem ganha

    public boolean isAwardedTo(EntityPlayerMP player) {
        return player.func_147099_x()
            .hasAchievementUnlocked(this);
    }

    public void award(EntityPlayerMP player) {
        if (player instanceof FakePlayer) return;
        StatisticsFile stats = player.func_147099_x();
        if (!stats.hasAchievementUnlocked(this)) stats.func_150873_a(player, this, 1);
    }

    /** O jogador passou a ter {@code stack} num espaço do inventário. */
    public static void onItemCollected(EntityPlayerMP player, ItemStack stack) {
        if (player instanceof FakePlayer) return;
        for (ModernAdvancement advancement : COLLECTED) advancement.collect(player, stack);
    }

    private void collect(EntityPlayerMP player, ItemStack stack) {
        StatisticsFile stats = player.func_147099_x();
        if (stats.hasAchievementUnlocked(this)) return;
        if (items.size() == 1) {
            if (items.getFirst()
                .test(stack)) award(player);
            return;
        }
        for (int i = 0; i < items.size(); i++) {
            if (!items.get(i)
                .test(stack)) continue;
            JsonSerializableSet done = (JsonSerializableSet) stats.func_150870_b(this);
            if (done == null) done = (JsonSerializableSet) stats.func_150872_a(this, new JsonSerializableSet());
            done.add(String.valueOf(i));
            if (done.size() == items.size()) award(player);
        }
    }

    // Como aparece

    /** Se a tela de conquistas mostra este progresso para quem tem {@code stats}. */
    public boolean isVisible(StatFileWriter stats) {
        if (isReached(stats)) return true;
        // Aparece quando está a até dois passos de um já ganho, sem passar por um secreto.
        ModernAdvancement at = this;
        for (int i = 0; i <= 2 && at != null; i++) {
            if (stats.hasAchievementUnlocked(at)) return true;
            if (at.display.hidden) return false;
            at = at.parent;
        }
        return false;
    }

    private boolean isReached(StatFileWriter stats) {
        if (stats.hasAchievementUnlocked(this)) return true;
        for (ModernAdvancement child : children) if (child.isReached(stats)) return true;
        return false;
    }

    @Override
    public IChatComponent func_150951_e() {
        IChatComponent title = new ChatComponentTranslation(titleKey);
        title.getChatStyle()
            .setColor(EnumChatFormatting.GREEN)
            .setChatHoverEvent(
                new net.minecraft.event.HoverEvent(
                    net.minecraft.event.HoverEvent.Action.SHOW_ACHIEVEMENT,
                    new net.minecraft.util.ChatComponentText(statId)));
        return title;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public String getDescription() {
        return EnumChatFormatting.GOLD + StatCollector.translateToLocal(titleKey + ".desc")
            .replace("\n", "\n" + EnumChatFormatting.GOLD);
    }
}
