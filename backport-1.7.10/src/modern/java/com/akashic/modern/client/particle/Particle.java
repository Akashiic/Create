package com.akashic.modern.client.particle;

import java.util.List;
import java.util.Random;

import net.minecraft.client.multiplayer.WorldClient;

import com.akashic.modern.blaze3d.vertex.VertexConsumer;
import com.akashic.modern.client.Camera;
import com.akashic.modern.client.renderer.LevelRenderer;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.entity.EntityCollisions;
import com.akashic.modern.world.phys.AABB;
import com.akashic.modern.world.phys.Vec3;

/**
 * Partícula do jogo moderno. Ao contrário da do 1.7.10 não é uma entidade, então é bem mais leve. A posição é o meio da
 * base da caixa. As coordenadas anteriores têm o nome que a conversão dá a elas.
 */
public abstract class Particle {

    /** Rápido demais para compensar procurar no que bateria. */
    private static final double MAX_COLLIDING_SPEED_SQUARED = 100 * 100;
    private static final Random RANDOM = new Random();

    protected final WorldClient level;
    protected final Random rand = RANDOM;
    /** O mesmo, com o nome moderno: a conversão só troca o nome em parte dos lugares. */
    protected final Random random = RANDOM;
    protected double prevPosX;
    protected double prevPosY;
    protected double prevPosZ;
    protected double x;
    protected double y;
    protected double z;
    protected double xd;
    protected double yd;
    protected double zd;
    protected boolean onGround;
    protected boolean hasPhysics = true;
    protected boolean removed;
    protected float bbWidth = 0.6F;
    protected float bbHeight = 1.8F;
    protected int age;
    protected int lifetime;
    protected float gravity;
    protected float rCol = 1;
    protected float gCol = 1;
    protected float bCol = 1;
    protected float alpha = 1;
    protected float roll;
    protected float oRoll;
    /** Quanto da velocidade sobra a cada tick. */
    protected float friction = 0.98F;
    protected boolean speedUpWhenYMotionIsBlocked;
    /** Depois de bater no chão ou no teto a partícula não anda mais. O CubeParticle do Create desfaz isso. */
    protected boolean stoppedByCollision;
    private AABB box = new AABB(0, 0, 0, 0, 0, 0);

    protected Particle(WorldClient level, double x, double y, double z) {
        this.level = level;
        setSize(0.2F, 0.2F);
        setPos(x, y, z);
        prevPosX = x;
        prevPosY = y;
        prevPosZ = z;
        lifetime = (int) (4 / (rand.nextFloat() * 0.9F + 0.1F));
    }

    /** Espalha: a velocidade dada só entorta uma direção sorteada, e o tamanho dela é sorteado também. */
    public Particle(WorldClient level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
        this(level, x, y, z);
        Vec3 direction = new Vec3(xSpeed + jitter(0.4), ySpeed + jitter(0.4), zSpeed + jitter(0.4));
        double speed = (Math.random() + Math.random() + 1) * 0.15F * 0.4F / direction.length();
        xd = direction.x * speed;
        yd = direction.y * speed + 0.1F;
        zd = direction.z * speed;
    }

    /** Um número entre {@code -range} e {@code range}. */
    protected static double jitter(double range) {
        return (Math.random() * 2 - 1) * range;
    }

    public Particle setPower(float power) {
        xd *= power;
        yd = (yd - 0.1F) * power + 0.1F;
        zd *= power;
        return this;
    }

    public void setParticleSpeed(double x, double y, double z) {
        xd = x;
        yd = y;
        zd = z;
    }

    public Particle scale(float scale) {
        setSize(0.2F * scale, 0.2F * scale);
        return this;
    }

    public void setColor(float r, float g, float b) {
        rCol = r;
        gCol = g;
        bCol = b;
    }

    protected void setAlpha(float alpha) {
        this.alpha = alpha;
    }

    public void setLifetime(int lifetime) {
        this.lifetime = lifetime;
    }

    public int getLifetime() {
        return lifetime;
    }

    /** Guarda a posição de antes do movimento, de onde o desenho parte até a de agora. */
    protected final void rememberPosition() {
        prevPosX = x;
        prevPosY = y;
        prevPosZ = z;
    }

    public void tick() {
        rememberPosition();
        if (age++ >= lifetime) {
            remove();
            return;
        }
        yd -= 0.04 * gravity;
        move(xd, yd, zd);
        if (speedUpWhenYMotionIsBlocked && y == prevPosY) {
            xd *= 1.1;
            zd *= 1.1;
        }
        slowDown(friction);
        if (onGround) {
            xd *= 0.7F;
            zd *= 0.7F;
        }
    }

    protected final void slowDown(float kept) {
        xd *= kept;
        yd *= kept;
        zd *= kept;
    }

    public abstract void render(VertexConsumer buffer, Camera camera, float partialTicks);

    public abstract ParticleRenderType getRenderType();

    @Override
    public String toString() {
        return getClass().getSimpleName() + " em " + x + ", " + y + ", " + z + ", idade " + age + " de " + lifetime;
    }

    public void remove() {
        removed = true;
    }

    public boolean isAlive() {
        return !removed;
    }

    protected void setSize(float width, float height) {
        if (width == bbWidth && height == bbHeight) return;
        bbWidth = width;
        bbHeight = height;
        double left = (box.minX + box.maxX - width) / 2;
        double front = (box.minZ + box.maxZ - width) / 2;
        box = new AABB(left, box.minY, front, left + width, box.minY + height, front + width);
    }

    public void setPos(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
        double half = bbWidth / 2;
        box = new AABB(x - half, y, z - half, x + half, y + bbHeight, z + half);
    }

    public void move(double dx, double dy, double dz) {
        if (stoppedByCollision) return;
        Vec3 wanted = new Vec3(dx, dy, dz);
        Vec3 done = wanted;
        double length = wanted.lengthSqr();
        if (hasPhysics && length != 0 && length < MAX_COLLIDING_SPEED_SQUARED)
            done = EntityCollisions.collideBoundingBox(null, wanted, box, level, List.of());
        moveFreely(done.x, done.y, done.z);
        if (Math.abs(dy) >= 1E-5F && Math.abs(done.y) < 1E-5F) stoppedByCollision = true;
        onGround = dy < 0 && dy != done.y;
        if (dx != done.x) xd = 0;
        if (dz != done.z) zd = 0;
    }

    /** Anda sem bater em nada. */
    protected final void moveFreely(double dx, double dy, double dz) {
        if (dx == 0 && dy == 0 && dz == 0) return;
        box = box.move(dx, dy, dz);
        setLocationFromBoundingbox();
    }

    protected void setLocationFromBoundingbox() {
        x = (box.minX + box.maxX) / 2;
        y = box.minY;
        z = (box.minZ + box.maxZ) / 2;
    }

    protected int getLightColor(float partialTicks) {
        BlockPos pos = BlockPos.containing(x, y, z);
        return level.hasChunkAt(pos) ? LevelRenderer.getLightColor(level, pos) : 0;
    }

    public AABB getBoundingBoxAABB() {
        return box;
    }

    public void setBoundingBox(AABB box) {
        this.box = box;
    }

    /** Idade de 0 a 1, contando o pedaço do tick que já passou. */
    protected final float ageFraction(float partialTicks) {
        return (age + partialTicks) / lifetime;
    }
}
