package com.akashic.modern.world.flag;

/** Recursos experimentais ligados no mundo. O 1.7.10 não tem nenhum, então só existe o conjunto de tudo o que há. */
public final class FeatureFlagSet {

    public static final FeatureFlagSet ALL = new FeatureFlagSet();

    private FeatureFlagSet() {}

    public static FeatureFlagSet of() {
        return ALL;
    }

    public boolean isSubsetOf(FeatureFlagSet other) {
        return true;
    }
}
