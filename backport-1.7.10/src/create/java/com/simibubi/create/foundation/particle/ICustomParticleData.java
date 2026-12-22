package com.simibubi.create.foundation.particle;

import com.mojang.serialization.MapCodec;

import com.akashic.modern.client.particle.ParticleProvider;
import com.akashic.modern.core.particles.ParticleOptions;
import com.akashic.modern.core.particles.ParticleType;

import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.StreamCodec;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import com.akashic.modern.neoforge.client.event.RegisterParticleProvidersEvent;


public interface ICustomParticleData<T extends ParticleOptions> {

	MapCodec<T> getCodec(ParticleType<T> type);

	StreamCodec<? super RegistryFriendlyByteBuf, T> getStreamCodec();

	default ParticleType<T> createType() {
		return new ParticleType<>(false) {

			@Override
			public MapCodec<T> codec() {
				return ICustomParticleData.this.getCodec(this);
			}

			@Override
			public StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec() {
				return ICustomParticleData.this.getStreamCodec();
			}
		};
	}

	@SideOnly(Side.CLIENT)
	public ParticleProvider<T> getFactory();

	@SideOnly(Side.CLIENT)
	public default void register(ParticleType<T> type, RegisterParticleProvidersEvent event) {
		event.registerSpecial(type, getFactory());
	}

}
