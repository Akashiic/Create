package com.simibubi.create.infrastructure.debugInfo.element;

import java.util.function.Consumer;

import javax.annotation.Nullable;
import com.akashic.modern.network.FriendlyByteBuf;
import net.minecraft.entity.player.EntityPlayer;

public sealed interface InfoElement permits DebugInfoSection, InfoEntry {
	void print(int depth, @Nullable EntityPlayer player, Consumer<String> lineConsumer);

	default void print(@Nullable EntityPlayer player, Consumer<String> lineConsumer) {
		print(0, player, lineConsumer);
	}
}
