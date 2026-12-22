package com.akashic.modern.client.model;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.Entity;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.blaze3d.vertex.VertexConsumer;
import com.akashic.modern.client.model.geom.ModelPart;

/** Modelo em que todas as partes saem de uma raiz e são achadas pelo nome. */
public class HierarchicalModel<E extends Entity> extends EntityModel<E> {

    private final ModelPart root;

    HierarchicalModel(ModelBase legacy, Map<String, ModelPart> parts) {
        super(legacy);
        root = new ModelPart(List.of(), parts);
    }

    public ModelPart root() {
        return root;
    }

    public Optional<ModelPart> getAnyDescendantWithName(String name) {
        return name.equals("root") ? Optional.of(root)
            : root.getAllParts()
                .filter(part -> part.hasChild(name))
                .findFirst()
                .map(part -> part.getChild(name));
    }

    @Override
    protected Iterable<ModelPart> parts() {
        return List.of(root);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer consumer, int light, int overlay, int color) {
        root.render(poseStack, consumer, light, overlay, color);
    }
}
