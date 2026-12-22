package dev.engine_room.flywheel.lib.model.baked;

import java.util.concurrent.ConcurrentMap;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.client.model.ModelManager;
import com.akashic.modern.client.resources.model.BakedModel;
import com.google.common.collect.MapMaker;

/** Modelo que nenhum bloco ou item usa diretamente, como as peças móveis das máquinas. */
public final class PartialModel {

    private static final ConcurrentMap<ResourceLocation, PartialModel> ALL = new MapMaker().weakValues()
        .makeMap();

    private final ResourceLocation modelLocation;
    private BakedModel bakedModel;
    private int generation = -1;

    private PartialModel(ResourceLocation modelLocation) {
        this.modelLocation = modelLocation;
        ModelManager.INSTANCE.require(modelLocation.toString());
    }

    public static PartialModel of(ResourceLocation modelLocation) {
        return ALL.computeIfAbsent(modelLocation, PartialModel::new);
    }

    public BakedModel get() {
        int now = ModelManager.INSTANCE.generation();
        if (generation != now) {
            bakedModel = ModelManager.INSTANCE.getModel(modelLocation.toString());
            generation = now;
        }
        return bakedModel;
    }

    public ResourceLocation modelLocation() {
        return modelLocation;
    }
}
