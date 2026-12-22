package com.simibubi.create.infrastructure.command;

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.contraptions.actors.seat.SeatBlock;
import com.simibubi.create.content.logistics.stockTicker.StockTickerBlock;

import com.akashic.modern.commands.CommandSourceStack;
import com.akashic.modern.commands.Commands;
import com.akashic.modern.commands.arguments.coordinates.BlockPosArgument;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.network.chat.Component;
import net.minecraft.world.WorldServer;
import net.minecraft.entity.Entity;
import com.akashic.modern.world.entity.EntityType;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EntityLiving;
import com.akashic.modern.world.item.DyeColor;

public class DebugHatsCommand {
	public static ArgumentBuilder<CommandSourceStack, ?> register() {
		return Commands.literal("debugHats")
			.requires(cs -> cs.hasPermission(4))
			.then(Commands.argument("pos", BlockPosArgument.blockPos())
				.executes((ctx) -> {
					BlockPos origin = BlockPosArgument.getLoadedBlockPos(ctx, "pos");
					BlockPos.MutableBlockPos pos = origin.mutable();
					for (EntityType<?> entityType : BuiltInRegistries.ENTITY_TYPE) {
						WorldServer level = ctx.getSource().getLevel();

						Entity entity = entityType.create(level);
						if (entity instanceof EntityLivingBase) {
							level.setBlockAndUpdate(pos, AllBlocks.SEATS.get(DyeColor.RED).getDefaultState());
							level.setBlockAndUpdate(pos.east(), AllBlocks.STOCK_TICKER.getDefaultState().setValue(StockTickerBlock.FACING, Direction.EAST));

							entity.moveTo(pos.getCenter());

							if (entity instanceof EntityLiving mob)
								mob.setNoAi(true);

							entity.setInvulnerable(true);
							entity.setSilent(true);

							level.tryAddFreshEntityWithPassengers(entity);

							SeatBlock.sitDown(level, pos, entity);

							pos.move(0, 0, 2);
						}
					}

					ctx.getSource().sendSuccess(() -> Component.literal("Placed entities"), true);
					return 1;
				}));

	}
}
