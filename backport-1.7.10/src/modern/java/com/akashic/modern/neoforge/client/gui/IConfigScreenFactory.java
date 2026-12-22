package com.akashic.modern.neoforge.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

import com.akashic.modern.neoforged.fml.IExtensionPoint;

/** Tela de configuração que um mod oferece à lista de mods. */
@FunctionalInterface
public interface IConfigScreenFactory extends IExtensionPoint {

    GuiScreen createScreen(Minecraft minecraft, GuiScreen parent);
}
