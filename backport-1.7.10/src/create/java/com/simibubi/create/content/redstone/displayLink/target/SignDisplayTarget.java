package com.simibubi.create.content.redstone.displayLink.target;

import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplayTarget;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;

import net.createmod.catnip.data.Couple;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.network.chat.MutableComponent;
import net.minecraft.tileentity.TileEntity;
import com.akashic.modern.world.level.block.entity.SignBlockEntity;
import com.akashic.modern.world.level.block.entity.SignText;

public class SignDisplayTarget extends DisplayTarget {

	@Override
	public void acceptText(int line, List<MutableComponent> text, DisplayLinkContext context) {
		TileEntity be = context.getTargetBlockEntity();
		if (!(be instanceof SignBlockEntity sign))
			return;

		boolean changed = false;
		Couple<SignText> signText = Couple.createWithContext(sign::getText);
		for (int i = 0; i < text.size() && i + line < 4; i++) {
			if (i == 0)
				reserve(i + line, sign, context);
			if (i > 0 && isReserved(i + line, sign, context))
				break;

			final int iFinal = i;
			String content = text.get(iFinal).getString(sign.getMaxTextLineWidth());
			signText = signText.map(st -> st.setMessage(iFinal + line, Component.literal(content)));
			changed = true;
		}

		if (changed) {
			signText.forEachWithContext(sign::setText);
			context.level()
				.sendBlockUpdated(context.getTargetPos(), sign.getBlockState(), sign.getBlockState(), 2);
		}
	}

	@Override
	public DisplayTargetStats provideStats(DisplayLinkContext context) {
		return new DisplayTargetStats(4, 15, this);
	}

	@Override
	public boolean requiresComponentSanitization() {
		return true;
	}

}
