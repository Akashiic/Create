package com.akashic.modern.client.model.geom;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Random;
import java.util.stream.Stream;

import net.minecraft.client.model.ModelBox;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.PositionTextureVertex;
import net.minecraft.client.model.TexturedQuad;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.blaze3d.vertex.VertexConsumer;

/**
 * Uma parte de modelo, com caixas e outras partes presas a ela. Quando representa um {@link ModelRenderer} do 1.7.10,
 * os campos são uma cópia: {@link #pull()} os lê de lá e {@link #push()} devolve as mudanças.
 */
public final class ModelPart {

    private static final float PIXEL = 1 / 16F;

    public float x;
    public float y;
    public float z;
    public float xRot;
    public float yRot;
    public float zRot;
    public float xScale = 1;
    public float yScale = 1;
    public float zScale = 1;
    public boolean visible = true;
    public boolean skipDraw;

    public final List<Cube> cubes;
    public final Map<String, ModelPart> children;

    private final ModelRenderer legacy;
    private PartPose initialPose = PartPose.ZERO;

    public ModelPart(List<Cube> cubes, Map<String, ModelPart> children) {
        this(null, cubes, children);
    }

    private ModelPart(ModelRenderer legacy, List<Cube> cubes, Map<String, ModelPart> children) {
        this.legacy = legacy;
        this.cubes = cubes;
        this.children = children;
    }

    public static ModelPart of(ModelRenderer legacy) {
        return of(legacy, Map.of());
    }

    public static ModelPart of(ModelRenderer legacy, Map<String, ModelPart> children) {
        List<Cube> cubes = new ArrayList<>();
        for (Object box : legacy.cubeList) if (box instanceof ModelBox cube) cubes.add(new Cube(cube));
        ModelPart part = new ModelPart(legacy, cubes, children);
        part.pull();
        part.setInitialPose(part.storePose());
        return part;
    }

    /** @return {@code null} se a parte só existe no port */
    public ModelRenderer legacy() {
        return legacy;
    }

    public void pull() {
        if (legacy != null) {
            x = legacy.rotationPointX + legacy.offsetX * 16;
            y = legacy.rotationPointY + legacy.offsetY * 16;
            z = legacy.rotationPointZ + legacy.offsetZ * 16;
            xRot = legacy.rotateAngleX;
            yRot = legacy.rotateAngleY;
            zRot = legacy.rotateAngleZ;
            visible = legacy.showModel && !legacy.isHidden;
        }
        for (ModelPart child : children.values()) child.pull();
    }

    public void push() {
        if (legacy != null) {
            legacy.rotationPointX = x - legacy.offsetX * 16;
            legacy.rotationPointY = y - legacy.offsetY * 16;
            legacy.rotationPointZ = z - legacy.offsetZ * 16;
            legacy.rotateAngleX = xRot;
            legacy.rotateAngleY = yRot;
            legacy.rotateAngleZ = zRot;
            if (visible != (legacy.showModel && !legacy.isHidden)) {
                legacy.showModel = visible;
                legacy.isHidden = false;
            }
        }
        for (ModelPart child : children.values()) child.push();
    }

    public PartPose storePose() {
        return PartPose.offsetAndRotation(x, y, z, xRot, yRot, zRot);
    }

    public PartPose getInitialPose() {
        return initialPose;
    }

    public void setInitialPose(PartPose pose) {
        initialPose = pose;
    }

    public void resetPose() {
        loadPose(initialPose);
    }

    public void loadPose(PartPose pose) {
        setPos(pose.x(), pose.y(), pose.z());
        setRotation(pose.xRot(), pose.yRot(), pose.zRot());
        xScale = yScale = zScale = 1;
    }

    public void copyFrom(ModelPart other) {
        loadPose(other.storePose());
        xScale = other.xScale;
        yScale = other.yScale;
        zScale = other.zScale;
    }

    public void setPos(float x, float y, float z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public void setRotation(float x, float y, float z) {
        xRot = x;
        yRot = y;
        zRot = z;
    }

    public boolean hasChild(String name) {
        return children.containsKey(name);
    }

    public ModelPart getChild(String name) {
        ModelPart child = children.get(name);
        if (child == null) throw new NoSuchElementException("Não há a parte " + name);
        return child;
    }

    public boolean isEmpty() {
        return cubes.isEmpty();
    }

    public Cube getRandomCube(Random random) {
        return cubes.get(random.nextInt(cubes.size()));
    }

    /** Esta parte e todas as que estão presas a ela. */
    public Stream<ModelPart> getAllParts() {
        return Stream.concat(
            Stream.of(this),
            children.values()
                .stream()
                .flatMap(ModelPart::getAllParts));
    }

    public static void pullAll(Collection<ModelPart> parts) {
        for (ModelPart part : parts) part.pull();
    }

    public void translateAndRotate(PoseStack poseStack) {
        poseStack.translate(x * PIXEL, y * PIXEL, z * PIXEL);
        if (xRot != 0 || yRot != 0 || zRot != 0) poseStack.mulPose(new Quaternionf().rotationZYX(zRot, yRot, xRot));
        if (xScale != 1 || yScale != 1 || zScale != 1) poseStack.scale(xScale, yScale, zScale);
    }

    public void render(PoseStack poseStack, VertexConsumer consumer, int light, int overlay) {
        render(poseStack, consumer, light, overlay, -1);
    }

    public void render(PoseStack poseStack, VertexConsumer consumer, int light, int overlay, int color) {
        if (!visible || cubes.isEmpty() && children.isEmpty()) return;
        poseStack.pushPose();
        translateAndRotate(poseStack);
        if (!skipDraw) for (Cube cube : cubes) cube.compile(poseStack.last(), consumer, light, overlay, color);
        for (ModelPart child : children.values()) child.render(poseStack, consumer, light, overlay, color);
        poseStack.popPose();
    }

    /** Uma caixa. Os limites não contam o quanto ela foi inflada. */
    public static final class Cube {

        public final float minX;
        public final float minY;
        public final float minZ;
        public final float maxX;
        public final float maxY;
        public final float maxZ;

        private final TexturedQuad[] quads;

        Cube(ModelBox box) {
            minX = box.posX1;
            minY = box.posY1;
            minZ = box.posZ1;
            maxX = box.posX2;
            maxY = box.posY2;
            maxZ = box.posZ2;
            quads = box.modern$quads();
        }

        public void compile(PoseStack.Pose pose, VertexConsumer consumer, int light, int overlay, int color) {
            Vector3f normal = new Vector3f();
            for (TexturedQuad quad : quads) {
                PositionTextureVertex[] v = quad.vertexPositions;
                Vector3f a = corner(v[0]), b = corner(v[1]), c = corner(v[2]);
                c.sub(b)
                    .cross(a.sub(b), normal)
                    .normalize();
                // As faces sem espessura não têm uma das diagonais, e sobra um vetor inválido.
                if (!normal.isFinite()) normal.set(0, 1, 0);
                pose.transformNormal(normal.x, normal.y, normal.z, normal);
                for (PositionTextureVertex vertex : v) {
                    Vector3f p = corner(vertex).mul(PIXEL);
                    consumer.addVertex(pose, p)
                        .setColor(color)
                        .setUv(vertex.texturePositionX, vertex.texturePositionY)
                        .setOverlay(overlay)
                        .setLight(light)
                        .setNormal(normal.x, normal.y, normal.z);
                }
            }
        }

        private static Vector3f corner(PositionTextureVertex vertex) {
            return new Vector3f(
                (float) vertex.vector3D.xCoord,
                (float) vertex.vector3D.yCoord,
                (float) vertex.vector3D.zCoord);
        }
    }
}
