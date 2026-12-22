package com.akashic.modern.neoforge.registries;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.Registry;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.neoforge.attachment.AttachmentType;
import com.akashic.modern.resources.ResourceKey;

/** Registros que o NeoForge acrescenta aos do jogo. */
public final class NeoForgeRegistries {

    public static final Registry<AttachmentType<?>> ATTACHMENT_TYPES = create(Keys.ATTACHMENT_TYPES);

    private NeoForgeRegistries() {}

    private static <T> Registry<T> create(ResourceKey<Registry<T>> key) {
        return BuiltInRegistries.register(new RegistryBuilder<>(key).create());
    }

    public static final class Keys {

        public static final ResourceKey<Registry<AttachmentType<?>>> ATTACHMENT_TYPES = key("attachment_types");

        private Keys() {}

        private static <T> ResourceKey<Registry<T>> key(String name) {
            return ResourceKey.createRegistryKey(new ResourceLocation("neoforge", name));
        }
    }
}
