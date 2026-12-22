package com.simibubi.create.foundation.utility;

import java.util.function.Supplier;

import javax.annotation.Nullable;

import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetHandlerPlayClient;
import com.akashic.modern.core.RegistryAccess;
import net.minecraft.server.MinecraftServer;

import com.akashic.modern.neoforge.server.ServerLifecycleHooks;

public final class GlobalRegistryAccess {
	private static Supplier<RegistryAccess> supplier;

	static {
		CatnipServices.PLATFORM.executeOnClientOnly(() -> () -> supplier = () -> {
			NetHandlerPlayClient packetListener = Minecraft.getMinecraft().getConnection();
			if (packetListener == null) {
				return null;
			}
			return packetListener.registryAccess();
		});

		if (supplier == null) {
			supplier = () -> {
				MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
				if (server == null) {
					return null;
				}
				return server.registryAccess();
			};
		}
	}

	@Nullable
	public static RegistryAccess get() {
		return supplier.get();
	}

	public static RegistryAccess getOrThrow() {
		if (registryAccess == null) {
			throw new IllegalStateException("Could not get RegistryAccess");
		}
		return registryAccess;
	}
}
