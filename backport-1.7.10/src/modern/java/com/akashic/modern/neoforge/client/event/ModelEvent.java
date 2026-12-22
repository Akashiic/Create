package com.akashic.modern.neoforge.client.event;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

import com.akashic.modern.client.model.ModelManager;
import com.akashic.modern.client.resources.model.BakedModel;
import com.akashic.modern.client.resources.model.ModelResourceLocation;
import com.akashic.modern.neoforged.bus.api.Event;
import com.akashic.modern.neoforged.fml.event.IModBusEvent;

/** A carga dos modelos, na primeira vez e a cada recarga de recursos. */
public abstract class ModelEvent extends Event {

    ModelEvent() {}

    /**
     * Os modelos estão prontos e ainda podem ser trocados. O mapa tem os de todos os estados de blocos e os de todos os
     * itens do port; percorrê-lo inteiro monta todos, e pedir um só monta aquele.
     */
    public static class ModifyBakingResult extends ModelEvent implements IModBusEvent {

        private final Map<ModelResourceLocation, BakedModel> models;

        public ModifyBakingResult(Map<ModelResourceLocation, BakedModel> models) {
            this.models = models;
        }

        public Map<ModelResourceLocation, BakedModel> getModels() {
            return models;
        }
    }

    /** Ninguém mais vai trocar os modelos desta carga. */
    public static class BakingCompleted extends ModelEvent implements IModBusEvent {

        private final ModelManager manager;
        private final Map<ModelResourceLocation, BakedModel> models;

        public BakingCompleted(ModelManager manager, Map<ModelResourceLocation, BakedModel> models) {
            this.manager = manager;
            this.models = Collections.unmodifiableMap(models);
        }

        public ModelManager getModelManager() {
            return manager;
        }

        public Map<ModelResourceLocation, BakedModel> getModels() {
            return models;
        }
    }

    /** A hora de pedir modelos que nenhum bloco ou item usa. */
    public static class RegisterAdditional extends ModelEvent implements IModBusEvent {

        private final Set<ModelResourceLocation> models;

        public RegisterAdditional(Set<ModelResourceLocation> models) {
            this.models = models;
        }

        public void register(ModelResourceLocation model) {
            if (!model.variant()
                .equals(ModelResourceLocation.STANDALONE_VARIANT))
                throw new IllegalArgumentException("Só modelos soltos podem ser pedidos: " + model);
            models.add(model);
        }
    }
}
