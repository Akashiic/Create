package net.createmod.ponder.api.scene;

import net.createmod.ponder.api.ParticleEmitter;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.particles.ParticleOptions;
import com.akashic.modern.world.phys.Vec3;

public interface EffectInstructions {
	void emitParticles(Vec3 location, ParticleEmitter emitter, float amountPerCycle, int cycles);

	<T extends ParticleOptions> ParticleEmitter simpleParticleEmitter(T data, Vec3 motion);

	<T extends ParticleOptions> ParticleEmitter particleEmitterWithinBlockSpace(T data, Vec3 motion);

	void indicateRedstone(BlockPos pos);

	void indicateSuccess(BlockPos pos);

	void createRedstoneParticles(BlockPos pos, int color, int amount);
}
