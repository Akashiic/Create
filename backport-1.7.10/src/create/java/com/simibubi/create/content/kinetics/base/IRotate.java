package com.simibubi.create.content.kinetics.base;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.item.TooltipHelper;
import com.simibubi.create.foundation.utility.CreateLang;
import com.simibubi.create.infrastructure.config.AllConfigs;

import net.createmod.catnip.lang.Lang;
import net.createmod.catnip.lang.LangBuilder;
import net.minecraft.util.EnumChatFormatting;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.core.Direction.Axis;
import net.minecraft.world.World;
import com.akashic.modern.world.level.block.state.BlockState;

public interface IRotate extends IWrenchable {

	enum SpeedLevel {
		NONE(EnumChatFormatting.DARK_GRAY, 0x000000, 0),
		SLOW(EnumChatFormatting.GREEN, 0x22FF22, 10),
		MEDIUM(EnumChatFormatting.AQUA, 0x0084FF, 20),
		FAST(EnumChatFormatting.LIGHT_PURPLE, 0xFF55FF, 30);

		private final EnumChatFormatting textColor;
		private final int color;
		private final int particleSpeed;

		SpeedLevel(EnumChatFormatting textColor, int color, int particleSpeed) {
			this.textColor = textColor;
			this.color = color;
			this.particleSpeed = particleSpeed;
		}

		public EnumChatFormatting getTextColor() {
			return textColor;
		}

		public int getColor() {
			return color;
		}

		public int getParticleSpeed() {
			return particleSpeed;
		}

		public float getSpeedValue() {
			switch (this) {
			case FAST:
				return AllConfigs.server().kinetics.fastSpeed.get()
					.floatValue();
			case MEDIUM:
				return AllConfigs.server().kinetics.mediumSpeed.get()
					.floatValue();
			case SLOW:
				return 1;
			case NONE:
			default:
				return 0;
			}
		}

		public static SpeedLevel of(float speed) {
			speed = Math.abs(speed);

			if (speed >= AllConfigs.server().kinetics.fastSpeed.get())
				return FAST;
			if (speed >= AllConfigs.server().kinetics.mediumSpeed.get())
				return MEDIUM;
			if (speed >= 1)
				return SLOW;
			return NONE;
		}

		public static LangBuilder getFormattedSpeedText(float speed, boolean overstressed) {
			SpeedLevel speedLevel = of(speed);
			LangBuilder builder = CreateLang.text(TooltipHelper.makeProgressBar(3, speedLevel.ordinal()));

			builder.translate("tooltip.speedRequirement." + Lang.asId(speedLevel.name()))
				.space()
				.text("(")
				.add(CreateLang.number(Math.abs(speed)))
				.space()
				.translate("generic.unit.rpm")
				.text(")")
				.space();

			if (overstressed)
				builder.style(EnumChatFormatting.DARK_GRAY)
					.style(EnumChatFormatting.STRIKETHROUGH);
			else
				builder.style(speedLevel.getTextColor());

			return builder;
		}

	}

	enum StressImpact {
		LOW(EnumChatFormatting.YELLOW, EnumChatFormatting.GREEN),
		MEDIUM(EnumChatFormatting.GOLD, EnumChatFormatting.YELLOW),
		HIGH(EnumChatFormatting.RED, EnumChatFormatting.GOLD),
		OVERSTRESSED(EnumChatFormatting.RED, EnumChatFormatting.RED);

		private final EnumChatFormatting absoluteColor;
		private final EnumChatFormatting relativeColor;

		StressImpact(EnumChatFormatting absoluteColor, EnumChatFormatting relativeColor) {
			this.absoluteColor = absoluteColor;
			this.relativeColor = relativeColor;
		}

		public EnumChatFormatting getAbsoluteColor() {
			return absoluteColor;
		}

		public EnumChatFormatting getRelativeColor() {
			return relativeColor;
		}

		public static StressImpact of(double stressPercent) {
			if (stressPercent > 1)
				return StressImpact.OVERSTRESSED;
			if (stressPercent > .75d)
				return StressImpact.HIGH;
			if (stressPercent > .5d)
				return StressImpact.MEDIUM;
			return StressImpact.LOW;
		}

		public static boolean isEnabled() {
			return !AllConfigs.server().kinetics.disableStress.get();
		}

		public static LangBuilder getFormattedStressText(double stressPercent) {
			StressImpact stressLevel = of(stressPercent);
			return CreateLang.text(TooltipHelper.makeProgressBar(3, Math.min(stressLevel.ordinal() + 1, 3)))
				.translate("tooltip.stressImpact." + Lang.asId(stressLevel.name()))
				.text(String.format(" (%s%%) ", (int) (stressPercent * 100)))
				.style(stressLevel.getRelativeColor());
		}
	}

	public boolean hasShaftTowards(World world, BlockPos pos, BlockState state, Direction face);

	public Axis getRotationAxis(BlockState state);

	public default SpeedLevel getMinimumRequiredSpeedLevel() {
		return SpeedLevel.NONE;
	}

	public default boolean hideStressImpact() {
		return false;
	}

	public default boolean showCapacityWithAnnotation() {
		return false;
	}

}
