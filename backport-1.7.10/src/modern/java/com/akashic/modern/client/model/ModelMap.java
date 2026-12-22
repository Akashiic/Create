package com.akashic.modern.client.model;

import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.client.renderer.block.BlockModelShaper;
import com.akashic.modern.client.resources.model.BakedModel;
import com.akashic.modern.client.resources.model.ModelResourceLocation;
import com.akashic.modern.world.level.block.ModernBlock;
import com.akashic.modern.world.level.block.state.BlockState;

/**
 * Os modelos do {@link ModelManager} pelo nome moderno. O jogo moderno monta todos de uma vez; aqui cada um só é montado
 * quando alguém o pede, porque quem troca modelos mexe em poucos blocos.
 */
final class ModelMap extends AbstractMap<ModelResourceLocation, BakedModel> {

    private final ModelManager models;
    private final Map<ModernBlock, Map<String, BlockState>> states = new HashMap<>();
    private Set<ModelResourceLocation> names;

    ModelMap(ModelManager models) {
        this.models = models;
    }

    @Override
    public BakedModel get(Object key) {
        if (!(key instanceof ModelResourceLocation name)) return null;
        return switch (name.variant()) {
            case ModelResourceLocation.INVENTORY_VARIANT -> {
                Item item = item(name);
                yield item == null ? null : models.getItemModel(item);
            }
            case ModelResourceLocation.STANDALONE_VARIANT -> {
                String id = name.id()
                    .toString();
                yield models.standaloneModels()
                    .contains(id) ? models.getModel(id) : null;
            }
            default -> {
                BlockState state = state(name);
                yield state == null ? null : models.getModel(state);
            }
        };
    }

    @Override
    public boolean containsKey(Object key) {
        return get(key) != null;
    }

    @Override
    public BakedModel put(ModelResourceLocation name, BakedModel model) {
        BakedModel old = get(name);
        if (old == null) throw new IllegalArgumentException("Nenhum bloco ou item usa o modelo " + name);
        switch (name.variant()) {
            case ModelResourceLocation.INVENTORY_VARIANT -> models.swap(item(name), model);
            case ModelResourceLocation.STANDALONE_VARIANT -> models.swap(name.id(), model);
            default -> models.swap(state(name), model);
        }
        return old;
    }

    @Override
    public Set<Entry<ModelResourceLocation, BakedModel>> entrySet() {
        return new AbstractSet<>() {

            @Override
            public Iterator<Entry<ModelResourceLocation, BakedModel>> iterator() {
                return names().stream()
                    .<Entry<ModelResourceLocation, BakedModel>>map(Slot::new)
                    .iterator();
            }

            @Override
            public int size() {
                return names().size();
            }
        };
    }

    private Set<ModelResourceLocation> names() {
        if (names != null) return names;
        names = new LinkedHashSet<>();
        for (Object o : Block.blockRegistry) if (o instanceof ModernBlock block) {
            ResourceLocation id = new ResourceLocation(Block.blockRegistry.getNameForObject(block));
            for (String variant : states(block).keySet()) names.add(new ModelResourceLocation(id, variant));
        }
        for (Object o : Item.itemRegistry) if (ModelManager.hasItemModel((Item) o))
            names.add(ModelResourceLocation.inventory(new ResourceLocation(Item.itemRegistry.getNameForObject(o))));
        models.standaloneModels()
            .forEach(id -> names.add(ModelResourceLocation.standalone(new ResourceLocation(id))));
        return names;
    }

    private Map<String, BlockState> states(ModernBlock block) {
        return states.computeIfAbsent(block, b -> {
            Map<String, BlockState> found = new HashMap<>();
            for (BlockState state : b.getStateDefinition()
                .getPossibleStates()) found.put(BlockModelShaper.stateToVariant(state), state);
            return found;
        });
    }

    private BlockState state(ModelResourceLocation name) {
        String id = name.id()
            .toString();
        // Para um nome desconhecido o registro devolveria o ar.
        if (!Block.blockRegistry.containsKey(id)) return null;
        return Block.blockRegistry.getObject(id) instanceof ModernBlock block ? states(block).get(name.variant()) : null;
    }

    private Item item(ModelResourceLocation name) {
        Item item = (Item) Item.itemRegistry.getObject(
            name.id()
                .toString());
        return item != null && ModelManager.hasItemModel(item) ? item : null;
    }

    /** Um lugar do mapa, que só monta o modelo quando ele é lido. */
    private final class Slot implements Entry<ModelResourceLocation, BakedModel> {

        private final ModelResourceLocation name;

        Slot(ModelResourceLocation name) {
            this.name = name;
        }

        @Override
        public ModelResourceLocation getKey() {
            return name;
        }

        @Override
        public BakedModel getValue() {
            return get(name);
        }

        @Override
        public BakedModel setValue(BakedModel model) {
            return put(name, model);
        }

        @Override
        public int hashCode() {
            return name.hashCode() ^ getValue().hashCode();
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof Entry<?, ?> e && name.equals(e.getKey()) && getValue().equals(e.getValue());
        }
    }
}
