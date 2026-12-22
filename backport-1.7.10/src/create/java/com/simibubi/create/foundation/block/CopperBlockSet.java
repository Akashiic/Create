package com.simibubi.create.foundation.block;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;

import org.apache.commons.lang3.ArrayUtils;

import com.simibubi.create.foundation.data.TagGen;
import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.builders.BlockBuilder;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import com.tterrag.registrate.util.nullness.NonNullFunction;

import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.lang.Lang;
import com.akashic.modern.tags.BlockTags;
import net.minecraft.block.Block;
import com.akashic.modern.world.level.block.Blocks;
import com.akashic.modern.world.level.block.SlabBlock;
import com.akashic.modern.world.level.block.StairBlock;
import com.akashic.modern.world.level.block.WeatheringCopper.WeatherState;
import com.akashic.modern.world.level.block.WeatheringCopperFullBlock;
import com.akashic.modern.world.level.block.WeatheringCopperSlabBlock;
import com.akashic.modern.world.level.block.ModernBlock.Properties;
import com.akashic.modern.world.level.block.ModernBlock;


public class CopperBlockSet {
	protected static final WeatherState[] WEATHER_STATES = WeatherState.values();
	protected static final int WEATHER_STATE_COUNT = WEATHER_STATES.length;

	protected static final Map<WeatherState, Supplier<Block>> BASE_BLOCKS = new EnumMap<>(WeatherState.class);

	static {
		BASE_BLOCKS.put(WeatherState.UNAFFECTED, () -> Blocks.COPPER_BLOCK);
		BASE_BLOCKS.put(WeatherState.EXPOSED, () -> Blocks.EXPOSED_COPPER);
		BASE_BLOCKS.put(WeatherState.WEATHERED, () -> Blocks.WEATHERED_COPPER);
		BASE_BLOCKS.put(WeatherState.OXIDIZED, () -> Blocks.OXIDIZED_COPPER);
	}

	public static final Variant<?>[] DEFAULT_VARIANTS =
		new Variant<?>[]{BlockVariant.INSTANCE, SlabVariant.INSTANCE, StairVariant.INSTANCE};

	protected final String name;
	protected final String generalDirectory; // Leave empty for root folder
	protected final Variant<?>[] variants;
	protected final Map<Variant<?>, BlockEntry<?>[]> entries = new HashMap<>();
	protected final String endTextureName;
	protected final NonNullBiConsumer<WeatherState, Block> onRegister;

	public CopperBlockSet(AbstractRegistrate<?> registrate, String name, String endTextureName, Variant<?>[] variants) {
		this(registrate, name, endTextureName, variants, "copper/", NonNullBiConsumer.noop());
	}

	public CopperBlockSet(AbstractRegistrate<?> registrate, String name, String endTextureName, Variant<?>[] variants, String generalDirectory) {
		this(registrate, name, endTextureName, variants, generalDirectory, NonNullBiConsumer.noop());
	}

	public CopperBlockSet(AbstractRegistrate<?> registrate, String name, String endTextureName, Variant<?>[] variants, NonNullBiConsumer<WeatherState, Block> onRegister) {
		this(registrate, name, endTextureName, variants, "copper/", onRegister);
	}

	public CopperBlockSet(AbstractRegistrate<?> registrate, String name, String endTextureName, Variant<?>[] variants,
						  String generalDirectory, NonNullBiConsumer<WeatherState, Block> onRegister) {
		this.name = name;
		this.generalDirectory = generalDirectory;
		this.endTextureName = endTextureName;
		this.variants = variants;
		this.onRegister = onRegister;

		for (boolean waxed : Iterate.falseAndTrue) {
			for (Variant<?> variant : this.variants) {
				BlockEntry<?>[] entries =
					waxed ? this.entries.get(variant) : new BlockEntry<?>[WEATHER_STATE_COUNT * 2];
				for (WeatherState state : WEATHER_STATES) {
					int index = getIndex(state, waxed);
					BlockEntry<?> entry = createEntry(registrate, variant, state, waxed);
					entries[index] = entry;

					if (waxed) {
						CopperRegistries.addWaxable(entries[getIndex(state, false)], entry);
					} else if (state != WeatherState.UNAFFECTED) {
						CopperRegistries.addWeathering(entries[getIndex(WEATHER_STATES[state.ordinal() - 1], false)], entry);
					}
				}
				if (!waxed)
					this.entries.put(variant, entries);
			}
		}
	}

	protected <T extends Block> BlockEntry<?> createEntry(AbstractRegistrate<?> registrate, Variant<T> variant,
														  WeatherState state, boolean waxed) {
		String name = "";
		if (waxed) {
			name += "waxed_";
		}
		name += getWeatherStatePrefix(state);
		name += this.name;

		String suffix = variant.getSuffix();
		if (!suffix.equals(""))
			name = Lang.nonPluralId(name);

		name += suffix;

		Supplier<Block> baseBlock = BASE_BLOCKS.get(state);
		BlockBuilder<T, ?> builder = registrate.block(name, variant.getFactory(this, state, waxed))
			.initialProperties(() -> baseBlock.get())
			.transform(TagGen.pickaxeOnly())
			.onRegister(block -> onRegister.accept(state, block))
			.tag(BlockTags.NEEDS_STONE_TOOL)
			.simpleItem();

		if (variant == BlockVariant.INSTANCE && state == WeatherState.UNAFFECTED && !waxed) {
		} else {
		}

		if (variant == StairVariant.INSTANCE)
			builder.tag(BlockTags.STAIRS);

		if (variant == SlabVariant.INSTANCE)
			builder.tag(BlockTags.SLABS);

		return builder.register();
	}

	protected int getIndex(WeatherState state, boolean waxed) {
		return state.ordinal() + (waxed ? WEATHER_STATE_COUNT : 0);
	}

	public String getName() {
		return name;
	}

	public String getEndTextureName() {
		return endTextureName;
	}

	public Variant<?>[] getVariants() {
		return variants;
	}

	public boolean hasVariant(Variant<?> variant) {
		return ArrayUtils.contains(variants, variant);
	}

	public BlockEntry<?> get(Variant<?> variant, WeatherState state, boolean waxed) {
		BlockEntry<?>[] entries = this.entries.get(variant);
		if (entries != null) {
			return entries[getIndex(state, waxed)];
		}
		return null;
	}

	public BlockEntry<?> getStandard() {
		return get(BlockVariant.INSTANCE, WeatherState.UNAFFECTED, false);
	}

	public static String getWeatherStatePrefix(WeatherState state) {
		if (state != WeatherState.UNAFFECTED) {
			return state.name()
				.toLowerCase(Locale.ROOT) + "_";
		}
		return "";
	}

	public interface Variant<T extends Block> {
		String getSuffix();

		NonNullFunction<Properties, T> getFactory(CopperBlockSet blocks, WeatherState state, boolean waxed);



	}

	public static class BlockVariant implements Variant<Block> {
		public static final BlockVariant INSTANCE = new BlockVariant();

		protected BlockVariant() {
		}

		@Override
		public String getSuffix() {
			return "";
		}

		@Override
		public NonNullFunction<Properties, Block> getFactory(CopperBlockSet blocks, WeatherState state, boolean waxed) {
			if (waxed) {
				return ModernBlock::new;
			} else {
				return p -> new WeatheringCopperFullBlock(state, p);
			}
		}



	}

	public static class SlabVariant implements Variant<SlabBlock> {
		public static final SlabVariant INSTANCE = new SlabVariant();

		protected SlabVariant() {
		}

		@Override
		public String getSuffix() {
			return "_slab";
		}

		@Override
		public NonNullFunction<Properties, SlabBlock> getFactory(CopperBlockSet blocks, WeatherState state,
																 boolean waxed) {
			if (waxed) {
				return SlabBlock::new;
			} else {
				return p -> new WeatheringCopperSlabBlock(state, p);
			}
		}



	}

	public static class StairVariant implements Variant<StairBlock> {
		public static final StairVariant INSTANCE = new StairVariant(BlockVariant.INSTANCE);

		protected final Variant<?> parent;

		protected StairVariant(Variant<?> parent) {
			this.parent = parent;
		}

		@Override
		public String getSuffix() {
			return "_stairs";
		}

		@Override
		public NonNullFunction<Properties, StairBlock> getFactory(CopperBlockSet blocks, WeatherState state,
																  boolean waxed) {
			if (!blocks.hasVariant(parent)) {
				throw new IllegalStateException(
						"Cannot add StairVariant '" + this + "' without parent Variant '" + parent.toString() + "'!");
			}
			if (waxed) {
				return CreateCopperStairBlock::new;
			} else {
				return p -> new CreateWeatheringCopperStairBlock(state, p);
			}
		}


	}
}
