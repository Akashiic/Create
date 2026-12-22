package com.akashic.modern.neoforged.fml.loading;

import java.nio.file.Path;

import cpw.mods.fml.common.Loader;

/** Pastas do jogo. */
public enum FMLPaths {

    GAMEDIR(""),
    MODSDIR("mods"),
    CONFIGDIR("config");

    private final String relative;

    FMLPaths(String relative) {
        this.relative = relative;
    }

    public Path relative() {
        return Path.of(relative);
    }

    public Path get() {
        // A pasta de configuração sempre fica dentro da pasta do jogo no 1.7.10.
        Path game = Loader.instance()
            .getConfigDir()
            .toPath()
            .toAbsolutePath()
            .normalize()
            .getParent();
        return relative.isEmpty() ? game : game.resolve(relative);
    }
}
