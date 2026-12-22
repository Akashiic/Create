package com.akashic.modern.network;

import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;

import com.akashic.modern.core.particles.ParticlePacket;
import com.akashic.modern.sounds.SoundPacket;
import com.akashic.modern.world.entity.EntityPackets;

/** Pacotes da própria camada: o que o jogo moderno manda e o 1.7.10 não tem como mandar. */
public final class LayerNetwork {

    public static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel("create_layer");

    private LayerNetwork() {}

    /** Chame no preInit, nos dois lados. */
    public static void init() {
        CHANNEL.registerMessage(SoundPacket.Handler.class, SoundPacket.class, 0, Side.CLIENT);
        CHANNEL.registerMessage(ParticlePacket.Handler.class, ParticlePacket.class, 1, Side.CLIENT);
        CHANNEL.registerMessage(EntityPackets.Passengers.Receiver.class, EntityPackets.Passengers.class, 2, Side.CLIENT);
        CHANNEL.registerMessage(EntityPackets.Move.Receiver.class, EntityPackets.Move.class, 3, Side.CLIENT);
        CHANNEL.registerMessage(EntityPackets.Data.Receiver.class, EntityPackets.Data.class, 4, Side.CLIENT);
    }
}
