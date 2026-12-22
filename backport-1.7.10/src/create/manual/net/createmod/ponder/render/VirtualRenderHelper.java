package net.createmod.ponder.render;

import com.akashic.modern.neoforge.client.model.data.ModelData;
import com.akashic.modern.neoforge.client.model.data.ModelProperty;

/** Marca os dados de modelo de quem é desenhado fora do mundo. Os modelos do Flywheel não existem aqui. */
public class VirtualRenderHelper {

    public static final ModelProperty<Boolean> VIRTUAL_PROPERTY = new ModelProperty<>();
    public static final ModelData VIRTUAL_DATA = ModelData.builder()
        .with(VIRTUAL_PROPERTY, true)
        .build();

    public static boolean isVirtual(ModelData data) {
        return Boolean.TRUE.equals(data.get(VIRTUAL_PROPERTY));
    }
}
