package com.simibubi.create;

import com.akashic.modern.blaze3d.platform.GlStateManager;
import com.akashic.modern.blaze3d.systems.RenderSystem;
import com.simibubi.create.content.contraptions.glue.SuperGlueSelectionHandler;
import com.simibubi.create.content.contraptions.render.ContraptionEntityRenderer;
import com.simibubi.create.content.decoration.encasing.CasingConnectivity;
import com.simibubi.create.content.equipment.bell.SoulPulseEffectHandler;
import com.simibubi.create.content.equipment.potatoCannon.PotatoCannonRenderHandler;
import com.simibubi.create.content.equipment.zapper.ZapperRenderHandler;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.simpleRelays.CogWheelBlock;
import com.simibubi.create.content.kinetics.waterwheel.WaterWheelRenderer;
import com.simibubi.create.content.schematics.client.ClientSchematicLoader;
import com.simibubi.create.content.schematics.client.SchematicAndQuillHandler;
import com.simibubi.create.content.schematics.client.SchematicHandler;
import com.simibubi.create.content.trains.GlobalRailwayManager;
import com.simibubi.create.foundation.ClientResourceReloadListener;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsClient;
import com.simibubi.create.foundation.model.ModelSwapper;
import com.simibubi.create.foundation.ponder.CreatePonderPlugin;
import com.simibubi.create.infrastructure.config.AllConfigs;
import com.simibubi.create.infrastructure.gui.CreateMainMenuScreen;

import net.createmod.catnip.config.ui.BaseConfigScreen;
import net.createmod.catnip.config.ui.ConfigScreen;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBufferCache;
import net.createmod.ponder.foundation.PonderIndex;
import net.minecraft.util.EnumChatFormatting;
import com.akashic.modern.client.GraphicsStatus;
import net.minecraft.client.Minecraft;
import com.akashic.modern.core.Direction;
import com.akashic.modern.network.chat.ClickEvent;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.network.chat.ComponentUtils;
import com.akashic.modern.network.chat.HoverEvent;
import com.akashic.modern.network.chat.MutableComponent;

import cpw.mods.fml.relauncher.Side;
import com.akashic.modern.neoforged.bus.api.IEventBus;
import com.akashic.modern.neoforged.fml.common.Mod;
import com.akashic.modern.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import com.akashic.modern.neoforge.common.NeoForge;

@Mod(value = Create.ID, dist = Side.CLIENT)
public class CreateClient {

	public static final ModelSwapper MODEL_SWAPPER = new ModelSwapper();
	public static final CasingConnectivity CASING_CONNECTIVITY = new CasingConnectivity();

	public static final ClientSchematicLoader SCHEMATIC_SENDER = new ClientSchematicLoader();
	public static final SchematicHandler SCHEMATIC_HANDLER = new SchematicHandler();
	public static final SchematicAndQuillHandler SCHEMATIC_AND_QUILL_HANDLER = new SchematicAndQuillHandler();
	public static final SuperGlueSelectionHandler GLUE_HANDLER = new SuperGlueSelectionHandler();

	public static final ZapperRenderHandler ZAPPER_RENDER_HANDLER = new ZapperRenderHandler();
	public static final PotatoCannonRenderHandler POTATO_CANNON_RENDER_HANDLER = new PotatoCannonRenderHandler();
	public static final SoulPulseEffectHandler SOUL_PULSE_EFFECT_HANDLER = new SoulPulseEffectHandler();
	public static final GlobalRailwayManager RAILWAYS = new GlobalRailwayManager();
	public static final ValueSettingsClient VALUE_SETTINGS_HANDLER = new ValueSettingsClient();

	public static final ClientResourceReloadListener RESOURCE_RELOAD_LISTENER = new ClientResourceReloadListener();

	public CreateClient(IEventBus modEventBus) {
		onCtorClient(modEventBus);
	}

	public static void onCtorClient(IEventBus modEventBus) {
		IEventBus neoEventBus = NeoForge.EVENT_BUS;

		com.simibubi.create.port.Steps.run("CreateClient::clientInit", () -> modEventBus.addListener(CreateClient::clientInit));
		com.simibubi.create.port.Steps.run("AllParticleTypes::registerFactories", () -> modEventBus.addListener(AllParticleTypes::registerFactories));


		com.simibubi.create.port.Steps.run("MODEL_SWAPPER.registerListeners", () -> MODEL_SWAPPER.registerListeners(modEventBus));

		com.simibubi.create.port.Steps.run("ZAPPER_RENDER_HANDLER.registerListeners", () -> ZAPPER_RENDER_HANDLER.registerListeners(neoEventBus));
		com.simibubi.create.port.Steps.run("POTATO_CANNON_RENDER_HANDLER.registerListeners", () -> POTATO_CANNON_RENDER_HANDLER.registerListeners(neoEventBus));

	}

	public static void clientInit(final FMLClientSetupEvent event) {
		//BUFFER_CACHE.registerCompartment(CachedBufferer.GENERIC_BLOCK);
		//BUFFER_CACHE.registerCompartment(CachedPartialBuffers.partial);
		//BUFFER_CACHE.registerCompartment(CachedBufferer.DIRECTIONAL_PARTIAL);
		//BUFFER_CACHE.registerCompartment(KineticBlockEntityRenderer.KINETIC_BLOCK);
		//BUFFER_CACHE.registerCompartment(WaterWheelRenderer.WATER_WHEEL);
		//BUFFER_CACHE.registerCompartment(ContraptionRenderInfo.CONTRAPTION, 20);
		//BUFFER_CACHE.registerCompartment(WorldSectionElement.DOC_WORLD_SECTION, 20);

		com.simibubi.create.port.Steps.run("SuperByteBufferCache.getInstance", () -> SuperByteBufferCache.getInstance().registerCompartment(CachedBuffers.PARTIAL));
		com.simibubi.create.port.Steps.run("SuperByteBufferCache.getInstance", () -> SuperByteBufferCache.getInstance().registerCompartment(CachedBuffers.DIRECTIONAL_PARTIAL));
		com.simibubi.create.port.Steps.run("SuperByteBufferCache.getInstance", () -> SuperByteBufferCache.getInstance().registerCompartment(KineticBlockEntityRenderer.KINETIC_BLOCK));
		com.simibubi.create.port.Steps.run("SuperByteBufferCache.getInstance", () -> SuperByteBufferCache.getInstance().registerCompartment(WaterWheelRenderer.WATER_WHEEL));
		com.simibubi.create.port.Steps.run("SuperByteBufferCache.getInstance", () -> SuperByteBufferCache.getInstance().registerCompartment(ContraptionEntityRenderer.CONTRAPTION, 20));

		com.simibubi.create.port.Steps.run("AllPartialModels.init", () -> AllPartialModels.init());


		//AllPonderTags.register();
		//PonderIndex.register();
		com.simibubi.create.port.Steps.run("PonderIndex.addPlugin", () -> PonderIndex.addPlugin(new CreatePonderPlugin()));

		com.simibubi.create.port.Steps.run("setupConfigUIBackground", () -> setupConfigUIBackground());
	}

	private static void setupConfigUIBackground() {
		ConfigScreen.backgrounds.put(Create.ID, (screen, graphics, partialTicks) -> {
			CreateMainMenuScreen.PANORAMA.render(graphics, screen.width, screen.height, 1, partialTicks);

			//RenderSystem.setShaderTexture(0, CreateMainMenuScreen.PANORAMA_OVERLAY_TEXTURES);
			RenderSystem.enableBlend();
			RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
			graphics.blit(CreateMainMenuScreen.PANORAMA_OVERLAY_TEXTURES, 0, 0, screen.width, screen.height, 0.0F, 0.0F, 16, 128, 16, 128);

			graphics.fill(0, 0, screen.width, screen.height, 0x90_282c34);
		});

		ConfigScreen.shadowState = AllBlocks.LARGE_COGWHEEL.getDefaultState().setValue(CogWheelBlock.AXIS, Direction.Axis.Y);

		BaseConfigScreen.setDefaultActionFor(Create.ID, base -> base
				.withButtonLabels("Client Settings", "World Generation Settings", "Gameplay Settings")
				.withSpecs(AllConfigs.client().specification, AllConfigs.common().specification, AllConfigs.server().specification)
		);
	}

	public static void invalidateRenderers() {
		SCHEMATIC_HANDLER.updateRenderers();
	}

	public static void checkGraphicsFanciness() {
		Minecraft mc = Minecraft.getMinecraft();
		if (mc.thePlayer == null)
			return;

		if (mc.gameSettings.graphicsMode().get() != GraphicsStatus.FABULOUS)
			return;

		if (AllConfigs.client().ignoreFabulousWarning.get())
			return;

        MutableComponent text = ComponentUtils.wrapInSquareBrackets(Component.literal("WARN"))
			.withStyle(EnumChatFormatting.GOLD)
			.append(Component.literal(" Some of Create's visual features will not be available while Fabulous graphics are enabled!"))
			.withStyle(style -> {
                return style
                    .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/create dismissFabulousWarning"))
                    .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                            Component.literal("Click here to disable this warning")));
            });

		mc.thePlayer.displayClientMessage(text, false);
	}

}
