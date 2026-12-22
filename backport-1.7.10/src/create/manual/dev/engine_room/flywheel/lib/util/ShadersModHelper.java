package dev.engine_room.flywheel.lib.util;

import net.irisshaders.iris.api.v0.IrisApi;

import cpw.mods.fml.common.Loader;

/** Diz se há um pacote de shaders ligado, caso em que é ele que sombreia as máquinas. */
public final class ShadersModHelper {

    private static final boolean ANGELICA = Loader.isModLoaded("angelica");

    private ShadersModHelper() {}

    public static boolean isShaderPackInUse() {
        return ANGELICA && Iris.active();
    }

    /** Separada para a classe da Angelica só ser carregada quando ela existe. */
    private static final class Iris {

        static boolean active() {
            return IrisApi.getInstance().isShaderPackInUse();
        }
    }
}
