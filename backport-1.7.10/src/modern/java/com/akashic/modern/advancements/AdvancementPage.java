package com.akashic.modern.advancements;

import java.util.List;

import net.minecraft.stats.Achievement;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.AchievementPage;

/** Página da tela de conquistas com fundo próprio. */
public class AdvancementPage extends AchievementPage {

    private final ResourceLocation background;

    public AdvancementPage(String name, ResourceLocation background, List<ModernAdvancement> advancements) {
        super(name, advancements.toArray(Achievement[]::new));
        this.background = background;
    }

    public ResourceLocation background() {
        return background;
    }
}
