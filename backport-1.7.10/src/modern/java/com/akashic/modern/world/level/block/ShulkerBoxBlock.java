package com.akashic.modern.world.level.block;

import net.minecraft.util.ResourceLocation;

/** Caixa de shulker. O 1.7.10 não tem; vale para a do Et Futurum. */
public interface ShulkerBoxBlock {

    /** Nome com que as tabelas de saque pedem o conteúdo do bloco. */
    ResourceLocation CONTENTS = new ResourceLocation("minecraft", "contents");
}
