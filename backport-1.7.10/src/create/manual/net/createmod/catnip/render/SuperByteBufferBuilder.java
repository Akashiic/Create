package net.createmod.catnip.render;

import org.joml.Vector3f;

import com.akashic.modern.blaze3d.vertex.MeshData;
import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.client.renderer.block.model.BakedQuad;
import com.akashic.modern.client.renderer.texture.OverlayTexture;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;

/** Como o original, mais a entrada direta de quads. */
public class SuperByteBufferBuilder {

    protected final MutableTemplateMesh mesh = new MutableTemplateMesh();
    protected final IntList shadeSwapVertices = new IntArrayList();

    protected boolean currentShade;

    public void prepare() {
        mesh.clear();
        shadeSwapVertices.clear();
        currentShade = true;
    }

    private void shade(boolean shaded) {
        if (shaded == currentShade) return;
        shadeSwapVertices.add(mesh.vertexCount());
        currentShade = shaded;
    }

    public void add(MeshData data, boolean shaded) {
        shade(shaded);
        mesh.copyFrom(mesh.vertexCount(), data);
    }

    public void add(PoseStack.Pose pose, BakedQuad quad) {
        shade(quad.isShade());
        int at = mesh.vertexCount();
        mesh.copyFrom(at, new TemplateMesh(4));
        Vector3f v = new Vector3f();
        for (int i = 0; i < 4; i++) {
            int o = at + i;
            pose.pose()
                .transformPosition(quad.x(i), quad.y(i), quad.z(i), v);
            mesh.x(o, v.x);
            mesh.y(o, v.y);
            mesh.z(o, v.z);
            mesh.color(o, -1);
            mesh.u(o, quad.u(i));
            mesh.v(o, quad.v(i));
            mesh.overlay(o, OverlayTexture.NO_OVERLAY);
            mesh.light(o, quad.light(i));
            int n = quad.normal(i);
            if (n == 0) n = BakedQuad.packNormal(
                quad.getDirection()
                    .getStepX(),
                quad.getDirection()
                    .getStepY(),
                quad.getDirection()
                    .getStepZ());
            pose.transformNormal((byte) n / 127F, (byte) (n >> 8) / 127F, (byte) (n >> 16) / 127F, v);
            mesh.normal(o, BakedQuad.packNormal(v.x, v.y, v.z));
        }
    }

    public SuperByteBuffer build() {
        return new ShadeSeparatingSuperByteBuffer(mesh.toImmutable(), shadeSwapVertices.toIntArray());
    }
}
