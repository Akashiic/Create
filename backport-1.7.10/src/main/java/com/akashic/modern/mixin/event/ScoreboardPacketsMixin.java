package com.akashic.modern.mixin.event;

import net.minecraft.network.play.server.S3BPacketScoreboardObjective;
import net.minecraft.network.play.server.S3CPacketUpdateScore;
import net.minecraft.network.play.server.S3DPacketDisplayScoreboard;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** O 1.7.10 derruba quem recebe um placar de nome com mais de 16 letras, e os do Create passam disso. */
@Mixin({ S3BPacketScoreboardObjective.class, S3CPacketUpdateScore.class, S3DPacketDisplayScoreboard.class })
public abstract class ScoreboardPacketsMixin {

    @ModifyConstant(method = "readPacketData", constant = { @Constant(intValue = 16), @Constant(intValue = 32) }, require = 1)
    private int modern$acceptLongNames(int limit) {
        return Short.MAX_VALUE;
    }
}
