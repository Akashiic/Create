package com.simibubi.create.content.trains.bogey;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Stream;

import javax.annotation.Nullable;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllBogeyStyles;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.content.trains.bogey.BogeySizes.BogeySize;
import com.simibubi.create.foundation.utility.CreateLang;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import net.createmod.catnip.platform.CatnipServices;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.core.particles.ParticleOptions;
import com.akashic.modern.core.particles.ParticleTypes;
import net.minecraft.nbt.NBTTagCompound;
import com.akashic.modern.network.chat.Component;
import net.minecraft.util.ResourceLocation;
import com.akashic.modern.sounds.SoundEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class BogeyStyle {
	public final ResourceLocation id;
	public final ResourceLocation cycleGroup;
	public final Component displayName;
	public final Supplier<SoundEvent> soundEvent;
	public final ParticleOptions contactParticle;
	public final ParticleOptions smokeParticle;
	public final NBTTagCompound defaultData;
	private final Map<BogeySizes.BogeySize, Supplier<? extends AbstractBogeyBlock<?>>> sizes;

	@SideOnly(Side.CLIENT)
	private Map<BogeySizes.BogeySize, SizeRenderer> sizeRenderers;

	public BogeyStyle(ResourceLocation id, ResourceLocation cycleGroup, Component displayName,
		Supplier<SoundEvent> soundEvent, ParticleOptions contactParticle, ParticleOptions smokeParticle,
		NBTTagCompound defaultData, Map<BogeySizes.BogeySize, Supplier<? extends AbstractBogeyBlock<?>>> sizes,
		Map<BogeySizes.BogeySize, Supplier<Supplier<? extends SizeRenderer>>> sizeRenderers) {

		this.id = id;
		this.cycleGroup = cycleGroup;
		this.displayName = displayName;
		this.soundEvent = soundEvent;
		this.contactParticle = contactParticle;
		this.smokeParticle = smokeParticle;
		this.defaultData = defaultData;
		this.sizes = sizes;

		CatnipServices.PLATFORM.executeOnClientOnly(() -> () -> {
			this.sizeRenderers = new HashMap<>();
			sizeRenderers.forEach((k, v) -> this.sizeRenderers.put(k, v.get()
				.get()));
		});
	}

	public Map<ResourceLocation, BogeyStyle> getCycleGroup() {
		return AllBogeyStyles.getCycleGroup(cycleGroup);
	}

	public Set<BogeySizes.BogeySize> validSizes() {
		return sizes.keySet();
	}

	public AbstractBogeyBlock<?> getBlockForSize(BogeySizes.BogeySize size) {
		return sizes.get(size).get();
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	public AbstractBogeyBlock<?> getNextBlock(BogeySizes.BogeySize currentSize) {
		return Stream.iterate(currentSize.nextBySize(), BogeySizes.BogeySize::nextBySize)
				.filter(sizes::containsKey)
				.findFirst()
				.map(this::getBlockForSize)
				.orElse((AbstractBogeyBlock) getBlockForSize(currentSize));
	}

	@SideOnly(Side.CLIENT)
	public void render(BogeySize size, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay, float wheelAngle, @Nullable NBTTagCompound bogeyData, boolean inContraption) {
		if (bogeyData == null)
			bogeyData = new NBTTagCompound();

		poseStack.translate(0, -1.5 - 1 / 128f, 0);

		SizeRenderer renderer = sizeRenderers.get(size);
		if (renderer != null) {
			renderer.renderer.render(bogeyData, wheelAngle, partialTick, poseStack, buffers, light, overlay, inContraption);
		}
	}

	@SideOnly(Side.CLIENT)
	@Nullable
	public BogeyVisual createVisual(BogeySize size, VisualizationContext ctx, float partialTick, boolean inContraption) {
		SizeRenderer renderer = sizeRenderers.get(size);
		if (renderer != null) {
			return renderer.visualizer.createVisual(ctx, partialTick, inContraption);
		}
		return null;
	}

	@SideOnly(Side.CLIENT)
	public record SizeRenderer(BogeyRenderer renderer, BogeyVisualizer visualizer) {
	}

	public static class Builder {
		protected final ResourceLocation id;
		protected final ResourceLocation cycleGroup;
		protected final Map<BogeySizes.BogeySize, Supplier<? extends AbstractBogeyBlock<?>>> sizes = new HashMap<>();

		protected Component displayName = CreateLang.translateDirect("bogey.style.invalid");
		protected Supplier<SoundEvent> soundEvent = AllSoundEvents.TRAIN2::getMainEvent;
		protected ParticleOptions contactParticle = ParticleTypes.CRIT;
		protected ParticleOptions smokeParticle = ParticleTypes.POOF;
		protected NBTTagCompound defaultData = new NBTTagCompound();

		protected final Map<BogeySizes.BogeySize, Supplier<Supplier<? extends SizeRenderer>>> sizeRenderers =
			new HashMap<>();

		public Builder(ResourceLocation id, ResourceLocation cycleGroup) {
			this.id = id;
			this.cycleGroup = cycleGroup;
		}

		public Builder displayName(Component displayName) {
			this.displayName = displayName;
			return this;
		}

		public Builder soundEvent(Supplier<SoundEvent> soundEvent) {
			this.soundEvent = soundEvent;
			return this;
		}

		public Builder contactParticle(ParticleOptions contactParticle) {
			this.contactParticle = contactParticle;
			return this;
		}

		public Builder smokeParticle(ParticleOptions smokeParticle) {
			this.smokeParticle = smokeParticle;
			return this;
		}

		public Builder defaultData(NBTTagCompound defaultData) {
			this.defaultData = defaultData;
			return this;
		}

		public Builder size(BogeySizes.BogeySize size, Supplier<? extends AbstractBogeyBlock<?>> block,
			 Supplier<Supplier<? extends SizeRenderer>> renderer) {
			this.sizes.put(size, block);
			CatnipServices.PLATFORM.executeOnClientOnly(() -> () -> {
				this.sizeRenderers.put(size, renderer);
			});
			return this;
		}

		public BogeyStyle build() {
			BogeyStyle entry = new BogeyStyle(id, cycleGroup, displayName, soundEvent, contactParticle, smokeParticle,
				defaultData, sizes, sizeRenderers);
			AllBogeyStyles.BOGEY_STYLES.put(id, entry);
			AllBogeyStyles.CYCLE_GROUPS.computeIfAbsent(cycleGroup, l -> new HashMap<>())
				.put(id, entry);
			return entry;
		}
	}
}
