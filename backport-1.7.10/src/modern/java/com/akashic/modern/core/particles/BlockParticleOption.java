package com.akashic.modern.core.particles;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.nbt.NbtCodec;
import com.akashic.modern.nbt.NbtUtils;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import com.akashic.modern.world.level.block.BlockLogic;
import com.akashic.modern.world.level.block.state.BlockState;
import com.mojang.serialization.MapCodec;

import net.minecraft.nbt.NBTTagCompound;

/** Pedaços de um bloco. */
public class BlockParticleOption implements ParticleOptions {

    private final ParticleType<BlockParticleOption> type;
    private final BlockState state;
    /** Bloco de onde saíram, para a textura e a cor dependerem do lugar. */
    private BlockPos pos;

    public BlockParticleOption(ParticleType<BlockParticleOption> type, BlockState state) {
        this.type = type;
        this.state = state;
    }

    public BlockParticleOption(ParticleType<BlockParticleOption> type, BlockState state, BlockPos pos) {
        this(type, state);
        this.pos = pos;
    }

    public static MapCodec<BlockParticleOption> codec(ParticleType<BlockParticleOption> type) {
        return NbtCodec
            .of(tag -> NbtUtils.readBlockState((NBTTagCompound) tag), (BlockState s) -> NbtUtils.writeBlockState(s))
            .xmap(state -> new BlockParticleOption(type, state), BlockParticleOption::getState)
            .fieldOf("block_state");
    }

    public static StreamCodec<? super RegistryFriendlyByteBuf, BlockParticleOption> streamCodec(
        ParticleType<BlockParticleOption> type) {
        return ByteBufCodecs.VAR_INT.map(
            id -> new BlockParticleOption(type, BlockLogic.stateById(id)),
            option -> BlockLogic.getId(option.state));
    }

    @Override
    public ParticleType<BlockParticleOption> getType() {
        return type;
    }

    public BlockState getState() {
        return state;
    }

    public BlockParticleOption setPos(BlockPos pos) {
        this.pos = pos;
        return this;
    }

    /** @return {@code null} se quem criou não disse, ou se a partícula veio pela rede */
    public BlockPos getPos() {
        return pos;
    }
}
