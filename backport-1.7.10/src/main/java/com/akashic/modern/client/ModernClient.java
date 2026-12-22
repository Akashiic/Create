package com.akashic.modern.client;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.common.MinecraftForge;

import com.akashic.modern.client.assets.ModernAssetPack;
import com.akashic.modern.client.assets.OfficialAssetPack;
import com.akashic.modern.client.assets.OfficialJar;
import com.akashic.modern.client.model.BlockModelRenderer;
import com.akashic.modern.client.model.ItemModelRenderer;
import com.akashic.modern.client.model.LegacyBlockCapture;
import com.akashic.modern.client.model.ModelManager;
import com.akashic.modern.client.model.RenderBlocksCapture;
import com.akashic.modern.client.model.LiquidRenderer;
import com.akashic.modern.client.renderer.FluidTextures;
import com.akashic.modern.client.renderer.blockentity.BlockEntityRenderers;
import com.akashic.modern.client.renderer.entity.EntityRenderers;
import com.akashic.modern.client.renderer.entity.ParrotRenderer;
import com.akashic.modern.client.particle.ClientParticleSpawner;
import com.akashic.modern.client.particle.ParticleEngine;
import com.akashic.modern.client.sounds.ClientSoundPlayer;
import com.akashic.modern.core.particles.ParticleSpawner;
import com.akashic.modern.neoforge.internal.ClientBridge;
import com.akashic.modern.sounds.SoundPlayer;
import com.akashic.modern.world.entity.EntityState;
import com.akashic.modern.world.entity.EntityType;
import com.akashic.modern.world.entity.ModernEntity;
import com.akashic.modern.world.entity.ModernLivingEntity;
import com.akashic.modern.world.level.block.ModernBlock;
import com.akashic.modern.world.level.block.ModernLiquidBlock;

import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.ObfuscationReflectionHelper;

/** Liga ao cliente do 1.7.10 tudo que lê e desenha os modelos do port. */
public final class ModernClient {

    private static OfficialJar jar;

    private ModernClient() {}

    /** Chame no preInit, antes de registrar blocos. */
    public static void preInit() {
        jar = OfficialJar.find(Minecraft.getMinecraft().mcDataDir);
        List<IResourcePack> packs = ObfuscationReflectionHelper
            .getPrivateValue(Minecraft.class, Minecraft.getMinecraft(), "defaultResourcePacks", "field_110449_ao");
        packs.add(new ModernAssetPack());
        if (jar != null) packs.add(new OfficialAssetPack(jar));
        ModernBlock.modelRenderId = RenderingRegistry.getNextAvailableRenderId();
        RenderingRegistry.registerBlockHandler(new BlockModelRenderer(ModernBlock.modelRenderId));
        LegacyBlockCapture.install(new RenderBlocksCapture());
        ModernLiquidBlock.liquidRenderId = RenderingRegistry.getNextAvailableRenderId();
        RenderingRegistry.registerBlockHandler(new LiquidRenderer(ModernLiquidBlock.liquidRenderId));
        BlockEntityRenderers.init();
        EntityRenderers.init(ModernEntity.class, ModernLivingEntity.class);
        EntityRenderers.register(EntityType.PARROT, ParrotRenderer::new);
        SoundPlayer.install(new ClientSoundPlayer());
        ParticleSpawner.install(new ClientParticleSpawner());
        MinecraftForge.EVENT_BUS.register(ParticleEngine.INSTANCE);
        MinecraftForge.EVENT_BUS.register(EntityOutline.INSTANCE);
        EntityState.mounted = ModernClient::showDismountHint;
        AngelicaBounds.init();
        MinecraftForge.EVENT_BUS.register(ModelManager.INSTANCE);
        MinecraftForge.EVENT_BUS.register(new FluidTextures());
    }

    /** O 1.7.10 mostra a dica quando o veículo já é conhecido; esta vale para quem entra no mundo montado. */
    private static void showDismountHint(Entity rider) {
        Minecraft mc = Minecraft.getMinecraft();
        if (rider == mc.thePlayer) mc.ingameGUI.func_110326_a(
            I18n.format("mount.onboard", GameSettings.getKeyDisplayString(mc.gameSettings.keyBindSneak.getKeyCode())),
            false);
    }

    /** Chame depois de registrar todos os itens. */
    public static void registerItemRenderers() {
        ClientBridge.registerExtensions();
        for (Object o : Item.itemRegistry) {
            Item item = (Item) o;
            if (ModelManager.itemModelId(item)
                .startsWith("create:")) MinecraftForgeClient.registerItemRenderer(item, ItemModelRenderer.INSTANCE);
        }
    }

    /** O jar oficial em uso, ou {@code null} se o jogador ainda não o colocou na pasta. */
    public static OfficialJar officialJar() {
        return jar;
    }
}
