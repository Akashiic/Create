package com.akashic.modern.client.renderer.block.model;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;

import com.akashic.modern.world.item.ItemDisplayContext;

/** As transformações de um modelo para cada lugar em que ele aparece como item. */
public final class ItemTransforms {

    public static final ItemTransforms NO_TRANSFORMS = new ItemTransforms(new EnumMap<>(ItemDisplayContext.class));

    private final Map<ItemDisplayContext, ItemTransform> transforms;

    public ItemTransforms(Map<ItemDisplayContext, ItemTransform> transforms) {
        this.transforms = transforms;
    }

    public static ItemTransforms of(Function<ItemDisplayContext, ItemTransform> source) {
        Map<ItemDisplayContext, ItemTransform> all = new EnumMap<>(ItemDisplayContext.class);
        for (ItemDisplayContext context : ItemDisplayContext.values()) all.put(context, source.apply(context));
        return new ItemTransforms(all);
    }

    public ItemTransform getTransform(ItemDisplayContext context) {
        ItemTransform found = transforms.get(context);
        // A mão esquerda usa a da direita quando o modelo não define uma própria.
        if (found == null && context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND)
            found = transforms.get(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND);
        if (found == null && context == ItemDisplayContext.FIRST_PERSON_LEFT_HAND)
            found = transforms.get(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND);
        return found == null ? ItemTransform.NO_TRANSFORM : found;
    }
}
