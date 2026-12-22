package com.akashic.modern.client.sounds;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

import net.minecraft.client.audio.ISoundEventAccessor;
import net.minecraft.client.audio.SoundEventAccessorComposite;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.audio.SoundPoolEntry;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.sounds.LegacySoundNames;

/**
 * Acha no 1.7.10 os sons do jogo moderno. O Et Futurum baixa parte deles e os guarda num domínio com o número da versão;
 * para o que ele não traz vale o som mais parecido do 1.7.10.
 */
public final class SoundAliases {

    private static final String MINECRAFT = "minecraft";
    /** Começo do domínio do Et Futurum. O resto é a versão do jogo de onde vieram os sons. */
    private static final String DOWNLOADED = "minecraft_1.";

    /** De cada som para os outros que ele manda tocar. */
    private static final Map<ResourceLocation, Set<ResourceLocation>> REFERENCES = new LinkedHashMap<>();
    private static final Map<ResourceLocation, SoundEventAccessorComposite> FOUND = new HashMap<>();

    private SoundAliases() {}

    /** Diz que {@code event} toca {@code target}. */
    public static void refer(ResourceLocation event, ResourceLocation target) {
        REFERENCES.computeIfAbsent(event, k -> new LinkedHashSet<>())
            .add(target);
    }

    /** Põe as referências nos sons recém-lidos. */
    public static void reload(SoundHandler sounds) {
        FOUND.clear();
        REFERENCES.forEach((event, targets) -> {
            SoundEventAccessorComposite pool = sounds.getSound(event);
            if (pool != null) for (ResourceLocation target : targets) pool.addSoundToEventPool(new Reference(sounds, target));
        });
    }

    /**
     * O som do 1.7.10 que faz as vezes de um do jogo moderno.
     *
     * @param domains   os domínios de recursos carregados
     * @param registered acha um som pelo nome exato
     */
    public static SoundEventAccessorComposite find(ResourceLocation modern, Iterable<String> domains,
        Function<ResourceLocation, SoundEventAccessorComposite> registered) {
        if (!modern.getResourceDomain()
            .equals(MINECRAFT)) return null;
        // Guarda também o que não existe, para não procurar de novo a cada toque.
        if (FOUND.containsKey(modern)) return FOUND.get(modern);
        SoundEventAccessorComposite found = null;
        for (String domain : domains) if (found == null && domain.startsWith(DOWNLOADED))
            found = playable(registered.apply(new ResourceLocation(domain, modern.getResourcePath())));
        if (found == null) found = playable(registered.apply(new ResourceLocation(LegacySoundNames.get(modern))));
        FOUND.put(modern, found);
        return found;
    }

    /** Um som cujos arquivos não puderam ser baixados fica registrado, mas vazio. */
    private static SoundEventAccessorComposite playable(SoundEventAccessorComposite pool) {
        return pool == null || pool.func_148721_a() == 0 ? null : pool;
    }

    private record Reference(SoundHandler sounds, ResourceLocation target) implements ISoundEventAccessor {

        @Override
        public int func_148721_a() {
            SoundEventAccessorComposite pool = sounds.getSound(target);
            return pool == null ? 0 : pool.func_148721_a();
        }

        @Override
        public Object func_148720_g() {
            SoundEventAccessorComposite pool = sounds.getSound(target);
            return pool == null ? SoundHandler.missing_sound : pool.func_148720_g();
        }
    }
}
