// Escrito à mão: as estatísticas do 1.7.10 têm outras classes.
package com.simibubi.create.content.redstone.displayLink.source;

import com.simibubi.create.foundation.utility.CreateLang;

import com.akashic.modern.network.chat.Component;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.stats.StatList;

public class DeathCounterDisplaySource extends StatTrackingDisplaySource {

	@Override
	protected int updatedScoreOf(EntityPlayerMP player) {
		return player.func_147099_x()
			.writeStat(StatList.deathsStat);
	}

	@Override
	protected String getTranslationKey() {
		return "player_deaths";
	}

	@Override
	protected String getObjectiveName() {
		return "deaths";
	}

	@Override
	protected Component getObjectiveDisplayName() {
		return CreateLang.translateDirect("display_source.scoreboard.objective.deaths");
	}

}
