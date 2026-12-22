package com.akashic.modern.client.model;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.EntityLivingBase;

import com.akashic.modern.client.model.geom.ModelPart;

/**
 * Modelo de jogador, com a segunda camada da pele. No 1.7.10 ela não existe; as mangas daqui servem a quem desenha algo
 * por cima do braço com uma textura própria, no formato de 64 por 64.
 */
public class PlayerModel<T extends EntityLivingBase> extends HumanoidModel<T> {

    private static final float INFLATE = 0.25F;

    public final ModelPart leftSleeve = sleeve(48, 48, -1, 5);
    public final ModelPart rightSleeve = sleeve(40, 32, -3, -5);

    public PlayerModel(ModelBiped legacy) {
        super(legacy);
    }

    private static ModelPart sleeve(int u, int v, float left, float x) {
        ModelBiped owner = new ModelBiped(0, 0, 64, 64);
        ModelRenderer sleeve = new ModelRenderer(owner, u, v);
        sleeve.addBox(left, -2, -2, 4, 12, 4, INFLATE);
        sleeve.setRotationPoint(x, 2, 0);
        return part(sleeve, x, 2);
    }

    @Override
    public void pull() {
        super.pull();
        leftSleeve.copyFrom(leftArm);
        rightSleeve.copyFrom(rightArm);
    }
}
