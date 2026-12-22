package com.simibubi.create;

import java.util.Random;

import org.apache.logging.log4j.Logger;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.apache.logging.log4j.LogManager;
import com.simibubi.create.api.registrate.CreateRegistrateRegistrationCallback;
import com.simibubi.create.compat.computercraft.ComputerCraftProxy;
import com.simibubi.create.content.decoration.palettes.AllPaletteBlocks;
import com.simibubi.create.content.equipment.armor.AllArmorMaterials;
import com.simibubi.create.content.equipment.potatoCannon.AllPotatoProjectileBlockHitActions;
import com.simibubi.create.content.equipment.potatoCannon.AllPotatoProjectileEntityHitActions;
import com.simibubi.create.content.equipment.potatoCannon.AllPotatoProjectileRenderModes;
import com.simibubi.create.content.fluids.tank.BoilerHeaters;
import com.simibubi.create.content.kinetics.TorquePropagator;
import com.simibubi.create.content.kinetics.fan.processing.AllFanProcessingTypes;
import com.simibubi.create.content.kinetics.mechanicalArm.AllArmInteractionPointTypes;
import com.simibubi.create.content.logistics.item.filter.attribute.AllItemAttributeTypes;
import com.simibubi.create.content.logistics.packagePort.AllPackagePortTargetTypes;
import com.simibubi.create.content.logistics.packager.AllInventoryIdentifiers;
import com.simibubi.create.content.logistics.packager.AllUnpackingHandlers;
import com.simibubi.create.content.logistics.packagerLink.GlobalLogisticsManager;
import com.simibubi.create.content.redstone.link.RedstoneLinkNetworkHandler;
import com.simibubi.create.content.schematics.ServerSchematicLoader;
import com.simibubi.create.content.trains.GlobalRailwayManager;
import com.simibubi.create.content.trains.bogey.BogeySizes;
import com.simibubi.create.content.trains.track.AllPortalTracks;
import com.simibubi.create.foundation.CreateNBTProcessors;
import com.simibubi.create.foundation.advancement.AllAdvancements;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.simibubi.create.foundation.item.ItemDescription;
import com.simibubi.create.foundation.item.KineticStats;
import com.simibubi.create.foundation.item.TooltipModifier;
import com.simibubi.create.foundation.recipe.AllIngredients;
import com.simibubi.create.infrastructure.command.ServerLagger;
import com.simibubi.create.infrastructure.config.AllConfigs;
import com.simibubi.create.infrastructure.worldgen.AllFeatures;
import com.simibubi.create.infrastructure.worldgen.AllPlacementModifiers;

import net.createmod.catnip.lang.FontHelper;
import net.createmod.catnip.lang.LangBuilder;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.resources.ResourceKey;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.Entity;
import com.akashic.modern.world.item.CreativeModeTab;
import net.minecraft.world.World;

import com.akashic.modern.neoforged.bus.api.IEventBus;
import com.akashic.modern.neoforged.fml.ModContainer;
import com.akashic.modern.neoforged.fml.ModLoadingContext;
import com.akashic.modern.neoforged.fml.common.Mod;
import com.akashic.modern.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import com.akashic.modern.neoforge.common.NeoForgeMod;
import com.akashic.modern.neoforge.registries.RegisterEvent;

@Mod(Create.ID)
public class Create {
	public static final String ID = "create";
	public static final String NAME = "Create";

	public static final Logger LOGGER = LogManager.getLogger();

	private static final StackWalker STACK_WALKER = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);

	public static final Gson GSON = new GsonBuilder().setPrettyPrinting()
		.disableHtmlEscaping()
		.create();

	/**
	 * Use the {@link Random} of a local {@link World} or {@link Entity} or create one
	 */
	@Deprecated
	public static final Random RANDOM = new Random();

	/**
	 * <b>Other mods should not use this field!</b> If you are an addon developer, create your own instance of
	 * {@link CreateRegistrate}.
	 * <p>
	 * If you were using this instance to register a callback listener use {@link CreateRegistrateRegistrationCallback#register} instead.
	 */
	private static final CreateRegistrate REGISTRATE = CreateRegistrate.create(ID)
		.defaultCreativeTab((ResourceKey<CreativeModeTab>) null)
		.setTooltipModifierFactory(item ->
			new ItemDescription.Modifier(item, FontHelper.Palette.STANDARD_CREATE)
				.andThen(TooltipModifier.mapNull(KineticStats.create(item)))
		);

	public static final ServerSchematicLoader SCHEMATIC_RECEIVER = new ServerSchematicLoader();
	public static final RedstoneLinkNetworkHandler REDSTONE_LINK_NETWORK_HANDLER = new RedstoneLinkNetworkHandler();
	public static final TorquePropagator TORQUE_PROPAGATOR = new TorquePropagator();
	public static final GlobalRailwayManager RAILWAYS = new GlobalRailwayManager();
	public static final GlobalLogisticsManager LOGISTICS = new GlobalLogisticsManager();
	public static final ServerLagger LAGGER = new ServerLagger();

	public Create(IEventBus eventBus, ModContainer modContainer) {
		onCtor(eventBus, modContainer);
	}

	public static void onCtor(IEventBus modEventBus, ModContainer modContainer) {
		LOGGER.info("{} {} initializing! Commit hash: {}", NAME, CreateBuildInfo.VERSION, CreateBuildInfo.GIT_COMMIT);
		ModLoadingContext modLoadingContext = ModLoadingContext.get();

		com.simibubi.create.port.Steps.run("REGISTRATE.registerEventListeners", () -> REGISTRATE.registerEventListeners(modEventBus));

		com.simibubi.create.port.Steps.run("AllSoundEvents.prepare", () -> AllSoundEvents.prepare());
		com.simibubi.create.port.Steps.run("AllCreativeModeTabs.register", () -> AllCreativeModeTabs.register(modEventBus));
		com.simibubi.create.port.Steps.run("AllArmorMaterials.register", () -> AllArmorMaterials.register(modEventBus));
		com.simibubi.create.port.Steps.run("AllDisplaySources.register", () -> AllDisplaySources.register());
		com.simibubi.create.port.Steps.run("AllDisplayTargets.register", () -> AllDisplayTargets.register());
		com.simibubi.create.port.Steps.run("AllBlocks.register", () -> AllBlocks.register());
		com.simibubi.create.port.Steps.run("AllItems.register", () -> AllItems.register());
		com.simibubi.create.port.Steps.run("AllFluids.register", () -> AllFluids.register());
		com.simibubi.create.port.Steps.run("AllPaletteBlocks.register", () -> AllPaletteBlocks.register());
		com.simibubi.create.port.Steps.run("AllMenuTypes.register", () -> AllMenuTypes.register());
		com.simibubi.create.port.Steps.run("AllEntityTypes.register", () -> AllEntityTypes.register());
		com.simibubi.create.port.Steps.run("AllBlockEntityTypes.register", () -> AllBlockEntityTypes.register());
		com.simibubi.create.port.Steps.run("AllRecipeTypes.register", () -> AllRecipeTypes.register(modEventBus));
		com.simibubi.create.port.Steps.run("AllParticleTypes.register", () -> AllParticleTypes.register(modEventBus));
		com.simibubi.create.port.Steps.run("AllStructureProcessorTypes.register", () -> AllStructureProcessorTypes.register(modEventBus));
		com.simibubi.create.port.Steps.run("AllEntityDataSerializers.register", () -> AllEntityDataSerializers.register(modEventBus));
		com.simibubi.create.port.Steps.run("AllPackets.register", () -> AllPackets.register());
		com.simibubi.create.port.Steps.run("AllFeatures.register", () -> AllFeatures.register(modEventBus));
		com.simibubi.create.port.Steps.run("AllPlacementModifiers.register", () -> AllPlacementModifiers.register(modEventBus));
		com.simibubi.create.port.Steps.run("AllIngredients.register", () -> AllIngredients.register(modEventBus));
		com.simibubi.create.port.Steps.run("AllAttachmentTypes.register", () -> AllAttachmentTypes.register(modEventBus));
		com.simibubi.create.port.Steps.run("AllDataComponents.register", () -> AllDataComponents.register(modEventBus));
		com.simibubi.create.port.Steps.run("AllMapDecorationTypes.register", () -> AllMapDecorationTypes.register(modEventBus));
		com.simibubi.create.port.Steps.run("AllMountedStorageTypes.register", () -> AllMountedStorageTypes.register());

		com.simibubi.create.port.Steps.run("AllConfigs.register", () -> AllConfigs.register(modLoadingContext, modContainer));

		// TODO - Make these use Registry.register and move them into the RegisterEvent
		com.simibubi.create.port.Steps.run("AllPackagePortTargetTypes.register", () -> AllPackagePortTargetTypes.register(modEventBus));

		com.simibubi.create.port.Steps.run("AllSchematicStateFilters.registerDefaults", () -> AllSchematicStateFilters.registerDefaults());

		// FIXME: some of these registrations are not thread-safe
		com.simibubi.create.port.Steps.run("BogeySizes.init", () -> BogeySizes.init());
		com.simibubi.create.port.Steps.run("AllBogeyStyles.init", () -> AllBogeyStyles.init());
		// ----

		com.simibubi.create.port.Steps.run("ComputerCraftProxy.register", () -> ComputerCraftProxy.register());

		com.simibubi.create.port.Steps.run("NeoForgeMod.enableMilkFluid", () -> NeoForgeMod.enableMilkFluid());

		com.simibubi.create.port.Steps.run("Create::init", () -> modEventBus.addListener(Create::init));
		com.simibubi.create.port.Steps.run("Create::onRegister", () -> modEventBus.addListener(Create::onRegister));
		com.simibubi.create.port.Steps.run("AllEntityTypes::registerEntityAttributes", () -> modEventBus.addListener(AllEntityTypes::registerEntityAttributes));
		com.simibubi.create.port.Steps.run("AllSoundEvents::register", () -> modEventBus.addListener(AllSoundEvents::register));

		// FIXME: this is not thread-safe
	}

	public static void init(final FMLCommonSetupEvent event) {
		com.simibubi.create.port.Steps.run("AllFluids.registerFluidInteractions", () -> AllFluids.registerFluidInteractions());
		com.simibubi.create.port.Steps.run("CreateNBTProcessors.register", () -> CreateNBTProcessors.register());

		event.enqueueWork(() -> {
			// TODO: custom registration should all happen in one place
			// Most registration happens in the constructor.
			// These registrations use Create's registered objects directly so they must run after registration has finished.
			com.simibubi.create.port.Steps.run("BoilerHeaters.registerDefaults", () -> BoilerHeaters.registerDefaults());
			com.simibubi.create.port.Steps.run("AllPortalTracks.registerDefaults", () -> AllPortalTracks.registerDefaults());
			com.simibubi.create.port.Steps.run("AllBlockSpoutingBehaviours.registerDefaults", () -> AllBlockSpoutingBehaviours.registerDefaults());
			com.simibubi.create.port.Steps.run("AllMovementBehaviours.registerDefaults", () -> AllMovementBehaviours.registerDefaults());
			com.simibubi.create.port.Steps.run("AllInteractionBehaviours.registerDefaults", () -> AllInteractionBehaviours.registerDefaults());
			com.simibubi.create.port.Steps.run("AllContraptionMovementSettings.registerDefaults", () -> AllContraptionMovementSettings.registerDefaults());
			com.simibubi.create.port.Steps.run("AllOpenPipeEffectHandlers.registerDefaults", () -> AllOpenPipeEffectHandlers.registerDefaults());
			com.simibubi.create.port.Steps.run("AllMountedDispenseItemBehaviors.registerDefaults", () -> AllMountedDispenseItemBehaviors.registerDefaults());
			com.simibubi.create.port.Steps.run("AllUnpackingHandlers.registerDefaults", () -> AllUnpackingHandlers.registerDefaults());
			com.simibubi.create.port.Steps.run("AllInventoryIdentifiers.registerDefaults", () -> AllInventoryIdentifiers.registerDefaults());
			// --
		});
	}

	public static void onRegister(final RegisterEvent event) {
		com.simibubi.create.port.Steps.run("AllArmInteractionPointTypes.init", () -> AllArmInteractionPointTypes.init());
		com.simibubi.create.port.Steps.run("AllFanProcessingTypes.init", () -> AllFanProcessingTypes.init());
		com.simibubi.create.port.Steps.run("AllItemAttributeTypes.init", () -> AllItemAttributeTypes.init());
		com.simibubi.create.port.Steps.run("AllContraptionTypes.init", () -> AllContraptionTypes.init());
		com.simibubi.create.port.Steps.run("AllPotatoProjectileRenderModes.init", () -> AllPotatoProjectileRenderModes.init());
		com.simibubi.create.port.Steps.run("AllPotatoProjectileEntityHitActions.init", () -> AllPotatoProjectileEntityHitActions.init());
		com.simibubi.create.port.Steps.run("AllPotatoProjectileBlockHitActions.init", () -> AllPotatoProjectileBlockHitActions.init());

		if (event.getRegistry() == BuiltInRegistries.TRIGGER_TYPES) {
			com.simibubi.create.port.Steps.run("AllAdvancements.register", () -> AllAdvancements.register());
		}
	}

	public static LangBuilder lang() {
		return new LangBuilder(ID);
	}

	public static ResourceLocation asResource(String path) {
		return new ResourceLocation(ID, path);
	}

	public static CreateRegistrate registrate() {
		if (!STACK_WALKER.getCallerClass().getPackageName().startsWith("com.simibubi.create"))
			throw new UnsupportedOperationException("Other mods are not permitted to use create's registrate instance.");
		return REGISTRATE;
	}
}
