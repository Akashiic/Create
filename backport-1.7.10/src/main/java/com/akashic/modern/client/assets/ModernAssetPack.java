package com.akashic.modern.client.assets;

import java.awt.image.BufferedImage;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Set;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.resources.data.IMetadataSection;
import net.minecraft.client.resources.data.IMetadataSerializer;
import net.minecraft.util.ResourceLocation;

import org.apache.logging.log4j.LogManager;

import com.akashic.modern.client.model.ModelIds;

/**
 * Modelos e texturas do jogo moderno, no domínio {@link ModelIds#MODERN}, para os blocos e itens que o 1.7.10 não tem.
 * Os arquivos vêm do jar que a própria Mojang publica, baixado na primeira vez pelo Et Futurum, como os
 * {@link ModernSounds}. Sem ele, ou sem internet, o domínio fica vazio e a textura que falta aparece quadriculada.
 */
public class ModernAssetPack implements IResourcePack {

    private static final String VERSION = "1.21.1";
    /** Domínio em que o Et Futurum mostra o jar. */
    private static final String JAR = "minecraft_" + VERSION;

    /** Pede o jar. Chame na construção dos mods, no cliente. */
    public static void request() {
        try {
            Class<?> list = Class.forName(ModernSounds.DOWNLOADER + "ADConfig");
            Object wanted = list.getDeclaredConstructor()
                .newInstance();
            list.getMethod("addJar", String.class)
                .invoke(wanted, VERSION);
            Class.forName(ModernSounds.DOWNLOADER + "AssetDirectorAPI")
                .getMethod("register", list)
                .invoke(null, wanted);
        } catch (ClassNotFoundException e) {
            LogManager.getLogger("Create")
                .warn("Sem o Et Futurum, a fogueira, o sino e outros blocos do jogo moderno ficam sem textura");
        } catch (ReflectiveOperationException e) {
            LogManager.getLogger("Create")
                .warn("Não deu para pedir as texturas do jogo moderno: {}", e.toString());
        }
    }

    /** O atlas do 1.7.10 procura "textures/blocks/<nome>", e os nomes modernos já trazem a pasta ("block/bell_side"). */
    private static ResourceLocation inJar(ResourceLocation location) {
        String path = location.getResourcePath();
        for (String atlas : new String[] { "textures/blocks/", "textures/items/" })
            if (path.startsWith(atlas)) path = "textures/" + path.substring(atlas.length());
        return new ResourceLocation(JAR, path);
    }

    @Override
    public InputStream getInputStream(ResourceLocation location) throws IOException {
        return Minecraft.getMinecraft()
            .getResourceManager()
            .getResource(inJar(location))
            .getInputStream();
    }

    @Override
    public boolean resourceExists(ResourceLocation location) {
        if (!location.getResourceDomain()
            .equals(ModelIds.MODERN)) return false;
        try (InputStream in = getInputStream(location)) {
            return in != null;
        } catch (IOException e) {
            return false;
        }
    }

    @Override
    public Set<String> getResourceDomains() {
        return Set.of(ModelIds.MODERN);
    }

    @Override
    public IMetadataSection getPackMetadata(IMetadataSerializer serializer, String section) {
        return null;
    }

    @Override
    public BufferedImage getPackImage() throws IOException {
        throw new FileNotFoundException("pack.png");
    }

    @Override
    public String getPackName() {
        return "Create (jogo moderno)";
    }
}
