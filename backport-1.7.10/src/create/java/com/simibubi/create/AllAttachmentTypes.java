package com.simibubi.create;

import java.util.function.Supplier;

import com.simibubi.create.content.contraptions.minecart.capability.MinecartController;

import com.akashic.modern.neoforged.bus.api.IEventBus;
import com.akashic.modern.neoforge.attachment.AttachmentType;
import com.akashic.modern.neoforge.registries.DeferredRegister;
import com.akashic.modern.neoforge.registries.NeoForgeRegistries;

public class AllAttachmentTypes {
	private static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, Create.ID);

	public static final Supplier<AttachmentType<MinecartController>> MINECART_CONTROLLER = ATTACHMENT_TYPES.register(
		"minecart_controller", () -> AttachmentType.builder(() -> MinecartController.EMPTY).serialize(MinecartController.SERIALIZER).build()
	);
	public static void register(IEventBus modEventBus) {
		ATTACHMENT_TYPES.register(modEventBus);
	}
}
