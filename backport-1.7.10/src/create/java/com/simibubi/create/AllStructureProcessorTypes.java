package com.simibubi.create;

import com.simibubi.create.content.schematics.SchematicProcessor;

import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import com.akashic.modern.neoforged.bus.api.IEventBus;
import com.akashic.modern.neoforge.registries.DeferredHolder;
import com.akashic.modern.neoforge.registries.DeferredRegister;


public class AllStructureProcessorTypes {
	private static final DeferredRegister<StructureProcessorType<?>> REGISTER = DeferredRegister.create(Registries.STRUCTURE_PROCESSOR, Create.ID);

	public static final DeferredHolder<StructureProcessorType<?>, StructureProcessorType<SchematicProcessor>> SCHEMATIC = REGISTER.register("schematic", () -> () -> SchematicProcessor.CODEC);
	public static void register(IEventBus modEventBus) {
		REGISTER.register(modEventBus);
	}
}
