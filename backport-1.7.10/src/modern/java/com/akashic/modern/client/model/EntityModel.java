package com.akashic.modern.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

import com.akashic.modern.client.model.geom.ModelPart;
import com.akashic.modern.client.renderer.RenderType;

/**
 * Um modelo de entidade do 1.7.10 visto como moderno. Os campos são cópias: {@link #pull()} os lê do modelo do jogo e
 * {@link #push()} devolve as mudanças.
 */
public abstract class EntityModel<T extends Entity> extends Model {

    private static final float PIXEL = 1 / 16F;

    public float attackTime;
    public boolean riding;
    public boolean young;

    protected final ModelBase legacy;

    protected EntityModel(ModelBase legacy) {
        super(RenderType::entityCutoutNoCull);
        this.legacy = legacy;
    }

    public final ModelBase legacy() {
        return legacy;
    }

    protected abstract Iterable<ModelPart> parts();

    public void pull() {
        attackTime = legacy.onGround;
        riding = legacy.isRiding;
        young = legacy.isChild;
        for (ModelPart part : parts()) part.pull();
    }

    public void push() {
        legacy.onGround = attackTime;
        legacy.isRiding = riding;
        legacy.isChild = young;
        for (ModelPart part : parts()) part.push();
    }

    /** Põe o modelo na pose da entidade. */
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
        float headPitch) {
        push();
        legacy.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, PIXEL, entity);
        pull();
    }

    public void prepareMobModel(T entity, float limbSwing, float limbSwingAmount, float partialTick) {
        if (!(entity instanceof EntityLivingBase living)) return;
        push();
        legacy.setLivingAnimations(living, limbSwing, limbSwingAmount, partialTick);
        pull();
    }

    public void copyPropertiesTo(EntityModel<T> other) {
        other.attackTime = attackTime;
        other.riding = riding;
        other.young = young;
    }
}
