package com.akashic.modern.neoforged.fml.config;

import java.nio.file.Path;

import com.akashic.modern.neoforged.fml.event.config.ModConfigEvent;
import com.electronwill.nightconfig.core.CommentedConfig;

/** Valores em uso e o arquivo deles, que é {@code null} quando vieram do servidor. */
record LoadedConfig(CommentedConfig config, Path path, ModConfig modConfig) implements IConfigSpec.ILoadedConfig {

    @Override
    public void save() {
        modConfig.lock.lock();
        try {
            if (path != null) ConfigTracker.write(path, config);
            modConfig.postConfigEvent(ModConfigEvent.Reloading::new);
        } finally {
            modConfig.lock.unlock();
        }
    }
}
