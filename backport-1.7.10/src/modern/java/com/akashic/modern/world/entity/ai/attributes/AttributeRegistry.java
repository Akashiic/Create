package com.akashic.modern.world.entity.ai.attributes;

import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.MappedRegistry;
import com.akashic.modern.core.Registry;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.resources.ResourceKey;

/**
 * Atributos pelo nome moderno. O 1.7.10 não tem uma lista deles, então os de outros mods entram na primeira vez em que
 * alguém pergunta o nome.
 */
public final class AttributeRegistry implements Registry<IAttribute> {

    private final Registry<IAttribute> known = new MappedRegistry<>(Registries.ATTRIBUTE);
    private final Map<IAttribute, ResourceLocation> foreign = new ConcurrentHashMap<>();

    /** Os atributos do jogo entram quando {@link Attributes} inicializa, e quem consulta o registro garante isso. */
    private Registry<IAttribute> known() {
        Attributes.init();
        return known;
    }

    @Override
    public ResourceKey<? extends Registry<IAttribute>> key() {
        return Registries.ATTRIBUTE;
    }

    @Override
    public void add(ResourceLocation name, IAttribute value) {
        known.add(name, value);
    }

    @Override
    public ResourceLocation getKey(IAttribute value) {
        ResourceLocation name = known().getKey(value);
        return name != null || value == null ? name : foreign.computeIfAbsent(
            value,
            v -> new ResourceLocation(
                v.getAttributeUnlocalizedName()
                    .toLowerCase(Locale.ROOT)));
    }

    @Override
    public IAttribute get(ResourceLocation name) {
        IAttribute found = known().get(name);
        if (found != null) return found;
        for (Map.Entry<IAttribute, ResourceLocation> e : foreign.entrySet()) if (e.getValue()
            .equals(name)) return e.getKey();
        return null;
    }

    @Override
    public boolean containsKey(ResourceLocation name) {
        return get(name) != null;
    }

    @Override
    public int getId(IAttribute value) {
        return known().getId(value);
    }

    @Override
    public IAttribute byId(int id) {
        return known().byId(id);
    }

    @Override
    public Set<ResourceLocation> keySet() {
        return known().keySet();
    }

    @Override
    public Iterator<IAttribute> iterator() {
        return known().iterator();
    }
}
