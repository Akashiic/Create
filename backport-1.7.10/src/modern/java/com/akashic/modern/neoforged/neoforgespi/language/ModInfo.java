package com.akashic.modern.neoforged.neoforgespi.language;

/** Informações prontas de um mod. */
public record ModInfo(String modId, String displayName, String description, Version version) implements IModInfo {

    public ModInfo(String modId, String displayName, String description, String version) {
        this(modId, displayName, description == null ? "" : description, new Version(version == null ? "" : version));
    }

    @Override
    public String getModId() {
        return modId;
    }

    @Override
    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public Version getVersion() {
        return version;
    }
}
