package com.akashic.modern.client.model;

import net.minecraft.client.renderer.Tessellator;

import com.gtnewhorizon.gtnhlib.client.renderer.TessellatorManager;
import com.gtnewhorizons.angelica.rendering.StateAwareTessellator;

import cpw.mods.fml.common.Loader;

/** Conversa com a Angelica, que calcula a luz suave por conta própria se for avisada de cada quad. */
final class SmoothLight {

    static final boolean AVAILABLE = Loader.isModLoaded("angelica");
    private static final boolean MANAGED = Loader.isModLoaded("gtnhlib");

    private SmoothLight() {}

    /** O tessellator da thread atual. */
    static Tessellator tessellator() {
        return MANAGED ? Managed.get() : Tessellator.instance;
    }

    static void quad(Tessellator t, boolean ao, boolean noShade) {
        if (AVAILABLE) Angelica.set(t, ao, noShade);
    }

    static void reset(Tessellator t) {
        if (AVAILABLE) Angelica.set(t, false, false);
    }

    // Classes à parte para só carregarem quando o mod existe.
    private static final class Managed {

        static Tessellator get() {
            return TessellatorManager.get();
        }
    }

    private static final class Angelica {

        static void set(Tessellator t, boolean ao, boolean noShade) {
            if (!(t instanceof StateAwareTessellator aware)) return;
            aware.angelica$setAppliedAo(ao);
            aware.angelica$setNoDirectionalShading(noShade);
        }
    }
}
