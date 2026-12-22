package net.createmod.ponder;

import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.config.ui.BaseConfigScreen;
import net.createmod.catnip.data.Couple;
import net.createmod.catnip.levelWrappers.WrappedClientLevel;
import net.createmod.catnip.placement.PlacementClient;
import net.createmod.catnip.render.StitchedSprite;
import net.createmod.catnip.theme.Color;
import net.createmod.ponder.enums.PonderConfig;
import net.createmod.ponder.enums.PonderKeybinds;
import net.createmod.ponder.foundation.PonderTooltipHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.world.World;
import cpw.mods.fml.relauncher.Side;
import com.akashic.modern.neoforged.bus.api.IEventBus;
import com.akashic.modern.neoforged.bus.api.SubscribeEvent;
import com.akashic.modern.neoforged.fml.ModContainer;
import com.akashic.modern.neoforged.fml.ModList;
import com.akashic.modern.neoforged.fml.common.EventBusSubscriber;
import com.akashic.modern.neoforged.fml.common.EventBusSubscriber.Bus;
import com.akashic.modern.neoforged.fml.common.Mod;
import com.akashic.modern.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import com.akashic.modern.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import com.akashic.modern.neoforge.client.event.ClientTickEvent;
import com.akashic.modern.neoforge.client.event.RegisterClientReloadListenersEvent;
import com.akashic.modern.neoforge.client.event.RegisterKeyMappingsEvent;
import com.akashic.modern.neoforge.client.event.RenderGuiLayerEvent;
import com.akashic.modern.neoforge.client.event.RenderLevelStageEvent;
import com.akashic.modern.neoforge.client.event.RenderTooltipEvent;
import com.akashic.modern.neoforge.client.event.TextureAtlasStitchedEvent;
import com.akashic.modern.neoforge.client.gui.IConfigScreenFactory;
import com.akashic.modern.neoforge.client.gui.VanillaGuiLayers;
import com.akashic.modern.neoforge.event.entity.player.ItemTooltipEvent;
import com.akashic.modern.neoforge.event.level.LevelEvent;

import java.util.Optional;
import java.util.function.Supplier;

@Mod(value = Ponder.MOD_ID, dist = Side.CLIENT)
public class NeoForgePonderClient {
	public NeoForgePonderClient(IEventBus modEventBus) {
		modEventBus.addListener(NeoForgePonderClient::init);
	}

	public static void init(final FMLClientSetupEvent event) {
		PonderClient.init();
	}

	@EventBusSubscriber(Side.CLIENT)
	public static class ClientEvents {
		@SubscribeEvent
		public static void onTickPre(ClientTickEvent.Pre event) {
			PonderClient.onTick();
			PonderTooltipHandler.tick();
		}

		@SubscribeEvent
		public static void onRenderWorld(RenderLevelStageEvent event) {
			if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES)
				return;

			PonderClient.onRenderWorld(event.getPoseStack());
		}

		@SubscribeEvent
		public static void onLoadWorld(LevelEvent.Load event) {
			World level = event.getLevel();

			if (!level.isRemote)
				return;

			if (level instanceof WorldClient && !(level instanceof WrappedClientLevel)) {
				PonderClient.invalidateRenderers();
				AnimationTickHolder.reset();
			}
		}

		@SubscribeEvent
		public static void onUnloadWorld(LevelEvent.Unload event) {
			if (!event.getLevel().isRemote)
				return;

			PonderClient.invalidateRenderers();
			AnimationTickHolder.reset();
		}

		@SubscribeEvent
		public static void afterRenderOverlayLayer(RenderGuiLayerEvent.Post event) {
			if (event.getName() != VanillaGuiLayers.CROSSHAIR)
				return;

			PlacementClient.onRenderCrosshairOverlay(event.getGuiGraphics(), AnimationTickHolder.getPartialTicksUI());
		}

		@SubscribeEvent
		public static void onRenderTooltipColor(RenderTooltipEvent.Color event) {
			Optional<Couple<Color>> colors = PonderTooltipHandler.handleTooltipColor(event.getItemStack());
			if (colors.isEmpty())
				return;

			event.setBorderStart(colors.get().getFirst().getRGB());
			event.setBorderEnd(colors.get().getSecond().getRGB());
		}

		@SubscribeEvent
		public static void onItemTooltip(ItemTooltipEvent event) {
			PonderTooltipHandler.addToTooltip(event.getToolTip(), event.getItemStack());
		}
	}

	@EventBusSubscriber(value = Side.CLIENT, bus = Bus.MOD)
	public static class ModBusClientEvents {
		@SubscribeEvent
		public static void loadCompleted(FMLLoadCompleteEvent event) {
			PonderClient.modLoadCompleted();

			ModContainer modContainer = ModList.get()
					.getModContainerById(Ponder.MOD_ID)
					.orElseThrow(() -> new IllegalStateException("Ponder Mod Container missing after loadCompleted"));

			Supplier<IConfigScreenFactory> configScreen = () ->
				(mc, previousScreen) -> new BaseConfigScreen(previousScreen, Ponder.MOD_ID);
			modContainer.registerExtensionPoint(IConfigScreenFactory.class, configScreen);

			BaseConfigScreen.setDefaultActionFor(Ponder.MOD_ID, base -> base
					.withButtonLabels("Client Settings", null, null)
					.withSpecs(PonderConfig.client().specification, null, null)
			);
		}

		@SubscribeEvent
		public static void registerClientReloadListeners(RegisterClientReloadListenersEvent event) {
			event.registerReloadListener(PonderClient.RESOURCE_RELOAD_LISTENER);
		}

		@SubscribeEvent
		public static void onTextureStitchPost(TextureAtlasStitchedEvent event) {
			StitchedSprite.onTextureStitchPost(event.getAtlas());
		}

		@SubscribeEvent
		public static void register(RegisterKeyMappingsEvent event) {
			PonderKeybinds.register(event::register);
		}
	}

}
