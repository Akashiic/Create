package com.simibubi.create.foundation.data;

import java.util.function.Supplier;

import com.simibubi.create.AllTags.AllBlockTags;
import com.simibubi.create.Create;
import com.tterrag.registrate.util.DataIngredient;
import com.tterrag.registrate.util.entry.BlockEntry;

import com.akashic.modern.client.renderer.RenderType;
import com.akashic.modern.world.level.block.Blocks;
import com.akashic.modern.world.level.block.IronBarsBlock;
import com.akashic.modern.world.level.block.SoundType;
import com.akashic.modern.world.level.material.MapColor;
import com.akashic.modern.world.level.block.BlockTemplates;


public class MetalBarsGen {



	public static BlockEntry<IronBarsBlock> createBars(String name, boolean specialEdge,
													   Supplier<DataIngredient> ingredient, net.minecraft.block.material.MapColor color) {
		return Create.registrate().block(name + "_bars", IronBarsBlock::new)
			.addLayer(() -> RenderType::cutoutMipped)
			.initialProperties(() -> BlockTemplates.IRON_BARS)
			.properties(p -> p.sound(com.akashic.modern.world.level.block.SoundType.COPPER)
				.mapColor(color))
			.tag(AllBlockTags.WRENCH_PICKUP.tag)
			.tag(AllBlockTags.FAN_TRANSPARENT.tag)
			.transform(TagGen.pickaxeOnly())
			.item()
			.build()
			.register();
	}

}
