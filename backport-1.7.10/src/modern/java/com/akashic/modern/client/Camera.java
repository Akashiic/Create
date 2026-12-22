package com.akashic.modern.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.material.FluidState;
import com.akashic.modern.world.phys.Vec3;

/** De onde a cena está sendo vista. O 1.7.10 espalha isso em campos estáticos; aqui é só a leitura deles. */
public class Camera {

    private static final Camera MAIN = new Camera();

    /** A câmera do quadro em andamento. */
    public static Camera main() {
        return MAIN;
    }

    public Entity getEntity() {
        return Minecraft.getMinecraft().renderViewEntity;
    }

    public Vec3 getPosition() {
        EntityLivingBase viewer = Minecraft.getMinecraft().renderViewEntity;
        if (viewer == null) return Vec3.ZERO;
        return Vec3.of(ActiveRenderInfo.projectViewFromEntity(viewer,
            Minecraft.getMinecraft().getTimer().getGameTimeDeltaPartialTick(true)));
    }

    public BlockPos getBlockPosition() {
        return BlockPos.containing(getPosition());
    }

    public float getXRot() {
        return RenderManager.instance.playerViewX;
    }

    public float getYRot() {
        return RenderManager.instance.playerViewY;
    }

    /** Gira algo que está de frente para o sul até ficar de frente para quem olha. */
    public Quaternionf rotation() {
        return new Quaternionf()
            .rotationYXZ((float) Math.PI - (float) Math.toRadians(getYRot()), -(float) Math.toRadians(getXRot()), 0);
    }

    public Vector3f getLookVector() {
        return rotation().transform(new Vector3f(0, 0, -1));
    }

    public Vector3f getUpVector() {
        return rotation().transform(new Vector3f(0, 1, 0));
    }

    public Vector3f getLeftVector() {
        return rotation().transform(new Vector3f(-1, 0, 0));
    }

    public boolean isDetached() {
        return Minecraft.getMinecraft().gameSettings.thirdPersonView != 0;
    }

    /** Fluido que cobre os olhos, ou o vazio. */
    public FluidState getFluidState() {
        Entity viewer = getEntity();
        if (viewer == null) return FluidState.EMPTY;
        Vec3 eye = getPosition();
        BlockPos pos = BlockPos.containing(eye);
        FluidState state = viewer.worldObj.getFluidState(pos);
        return eye.y < pos.getY() + state.getHeight(viewer.worldObj, pos) ? state : FluidState.EMPTY;
    }
}
