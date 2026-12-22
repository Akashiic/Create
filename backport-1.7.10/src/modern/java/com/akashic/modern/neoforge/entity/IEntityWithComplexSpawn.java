package com.akashic.modern.neoforge.entity;

import com.akashic.modern.network.RegistryFriendlyByteBuf;

/** Entidade com dados próprios na mensagem que a cria no cliente. */
public interface IEntityWithComplexSpawn {

    void writeSpawnData(RegistryFriendlyByteBuf buffer);

    void readSpawnData(RegistryFriendlyByteBuf buffer);
}
