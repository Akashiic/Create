package net.createmod.ponder.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.tree.CommandNode;

import com.akashic.modern.commands.CommandSourceStack;

public class PonderCommands {

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		CommandNode<CommandSourceStack> ponderRoot = PonderCommand.register().build();

		dispatcher.getRoot().addChild(ponderRoot);
	}

}
