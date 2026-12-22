package createdev;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Queue;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityMinecartEmpty;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.WorldServer;
import net.minecraft.world.gen.ChunkProviderServer;

import com.akashic.modern.world.phys.Vec3;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * Prova no servidor o que o jogo faz com as entidades do port: vários passageiros, gravação e volta com o chunk,
 * colisão, explosão e fim. Rode com {@code dev/servidor.sh -Dcreatedev.entities=true} e {@code FICAR=15}.
 */
public final class EntityCheck {

    private static final int X = 1000;
    private static final int Y = 200;
    private static final int Z = 1000;

    private final WorldServer world;
    private final Queue<Runnable> steps = new ArrayDeque<>();
    private int right;
    private int wrong;
    private int waiting;
    private TestEntities.Bench bench;

    private EntityCheck(WorldServer world) {
        this.world = world;
    }

    static void run(WorldServer world) {
        ServerChecks.say("entidades: começou");
        EntityCheck check = new EntityCheck(world);
        check.plan();
        FMLCommonHandler.instance()
            .bus()
            .register(check);
    }

    @SubscribeEvent
    public void tick(TickEvent.WorldTickEvent event) {
        if (event.world != world || event.phase != TickEvent.Phase.END) return;
        if (waiting-- > 0) return;
        waiting = 0;
        Runnable step = steps.poll();
        if (step == null) return;
        try {
            step.run();
        } catch (RuntimeException e) {
            e.printStackTrace();
            check("sem erro: " + e, false);
        }
        if (steps.isEmpty()) ServerChecks.say("entidades: %d certas, %d erradas", right, wrong);
    }

    private void check(String what, boolean ok) {
        if (ok) right++;
        else wrong++;
        ServerChecks.say("%s %s", ok ? "certo " : "ERRADO", what);
    }

    private void then(int ticks, Runnable step) {
        steps.add(() -> waiting = ticks);
        steps.add(step);
    }

    private void loadChunks() {
        for (int cx = -3; cx <= 3; cx++)
            for (int cz = -3; cz <= 3; cz++) world.theChunkProviderServer.loadChunk((X >> 4) + cx, (Z >> 4) + cz);
    }

    private void unloadChunks() {
        ChunkProviderServer chunks = world.theChunkProviderServer;
        for (int cx = -3; cx <= 3; cx++)
            for (int cz = -3; cz <= 3; cz++) chunks.unloadChunksIfNotNearSpawn((X >> 4) + cx, (Z >> 4) + cz);
    }

    private <T extends Entity> T spawn(T entity, double x, double z) {
        entity.setPos(x, Y, z);
        world.spawnEntityInWorld(entity);
        return entity;
    }

    private List<TestEntities.Bench> benches() {
        return world.getEntitiesWithinAABB(
            TestEntities.Bench.class,
            AxisAlignedBB.getBoundingBox(X - 40, 0, Z - 40, X + 40, 256, Z + 40));
    }

    private void plan() {
        steps.add(() -> {
            loadChunks();
            for (int dx = -30; dx < 30; dx++) for (int dz = -30; dz < 30; dz++)
                world.setBlock(X + dx, Y - 1, Z + dz, Blocks.stone, 0, 2);
            for (Entity old : List.copyOf((List<Entity>) world.loadedEntityList)) old.setDead();
        });
        then(5, this::mountThree);
        then(20, this::ridersMoved);
        then(2, this::unloadChunks);
        then(10, () -> {
            check("saiu do mundo com o chunk", !world.loadedEntityList.contains(bench) && bench.calls.contains("saiu"));
            check("nada ficou para trás", world.loadedEntityList.stream()
                .noneMatch(e -> ((Entity) e).posX > X - 40 && ((Entity) e).posY > Y - 2));
            loadChunks();
        });
        then(10, this::cameBack);
        then(5, this::vehicleDied);
        then(5, this::onMinecart);
        then(5, this::unloadChunks);
        then(10, this::loadChunks);
        then(10, this::minecartCameBack);
        then(1, this::explosionAndCollision);
    }

    private void mountThree() {
        bench = spawn(TestEntities.BENCH.create(world), X, Z);
        check("onAddedToLevel", bench.calls.equals(List.of("entrou")));
        // Metade do banco e um passageiro ficam no chunk vizinho.
        bench.setPos(X + 7.5, Y, Z + 0.5);
        EntityPig pig = spawn(new EntityPig(world), X, Z + 3);
        EntityCow cow = spawn(new EntityCow(world), X, Z + 3);
        TestEntities.Beast beast = spawn(TestEntities.BEAST.create(world), X, Z + 3);
        check("montou o primeiro", pig.startRiding(bench));
        check("montou o segundo", cow.startRiding(bench));
        check("montou o terceiro", beast.startRiding(bench));
        check("o quarto não coube", !spawn(new EntityPig(world), X, Z + 6).startRiding(bench));
        check("ordem", bench.getPassengers().equals(List.of(pig, cow, beast)) && bench.riddenByEntity == pig);
        bench.getEntityData().setString("nota", "guardada");
        bench.getSynchedData().set(TestEntities.Bench.COLOR, 42);
        bench.setDeltaMovement(new Vec3(0.02, 0, 0));
        ages = bench.getPassengers().stream().mapToInt(e -> e.ticksExisted).toArray();
    }

    private int[] ages;

    private void ridersMoved() {
        List<Entity> riders = bench.getPassengers();
        check("continuam os três", riders.size() == 3);
        for (int i = 0; i < riders.size(); i++) {
            Entity rider = riders.get(i);
            Vec3 seat = bench.getPassengerRidingPosition(rider).subtract(rider.getVehicleAttachmentPoint(bench));
            check("lugar do passageiro " + i, rider.position().distanceTo(seat) < 1.0E-6);
            // Um tick por tick do mundo, nem mais nem menos.
            check("ticks do passageiro " + i, rider.ticksExisted - ages[i] == riders.get(0).ticksExisted - ages[0]
                && rider.ticksExisted - ages[i] >= 20);
        }
    }

    private void cameBack() {
        List<TestEntities.Bench> found = benches();
        check("voltou uma vez só, foram " + found.size(), found.size() == 1);
        if (found.isEmpty()) return;
        TestEntities.Bench before = bench;
        bench = found.get(0);
        check("é outra cópia com o mesmo UUID", bench != before && bench.getUniqueID().equals(before.getUniqueID()));
        check("dado sincronizado gravado", bench.getSynchedData().get(TestEntities.Bench.COLOR) == 42);
        check("dado do Forge gravado", bench.getEntityData().getString("nota").equals("guardada"));
        List<Entity> riders = bench.getPassengers();
        check("passageiros na ordem: " + riders, riders.size() == 3 && riders.get(0) instanceof EntityPig
            && riders.get(1) instanceof EntityCow && riders.get(2) instanceof TestEntities.Beast);
        check("nenhum repetido", count(EntityCow.class) == 1 && count(TestEntities.Beast.class) == 1);
        check("no mundo", world.loadedEntityList.containsAll(riders));
    }

    private int count(Class<? extends Entity> type) {
        return world.getEntitiesWithinAABB(type, AxisAlignedBB.getBoundingBox(X - 40, 0, Z - 40, X + 40, 256, Z + 40))
            .size();
    }

    private void vehicleDied() {
        List<Entity> riders = bench.getPassengers();
        bench.discard();
        check("desceram quando o banco sumiu", riders.stream().allMatch(e -> e.ridingEntity == null && !e.isDead));
        check("lista vazia", bench.getPassengers().isEmpty() && bench.riddenByEntity == null);
        check("espera para montar de novo", !riders.get(0).startRiding(spawn(TestEntities.BENCH.create(world), X, Z)));
        for (Entity e : riders) e.setDead();
        for (Entity e : benches()) e.setDead();
    }

    private void onMinecart() {
        EntityMinecartEmpty cart = new EntityMinecartEmpty(world);
        spawn(cart, X + 0.5, Z + 0.5);
        bench = spawn(TestEntities.BENCH.create(world), X + 0.5, Z + 0.5);
        check("montou no carrinho", bench.startRiding(cart, true) && cart.riddenByEntity == bench);
        EntityPig pig = spawn(new EntityPig(world), X, Z);
        check("porco em cima do banco do carrinho", pig.startRiding(bench, true));
    }

    private void minecartCameBack() {
        List<TestEntities.Bench> found = benches();
        check("banco do carrinho voltou uma vez", found.size() == 1);
        check("um carrinho e nenhum repetido", count(EntityMinecartEmpty.class) == 1);
        if (found.isEmpty()) return;
        bench = found.get(0);
        check("ainda no carrinho", bench.ridingEntity instanceof EntityMinecartEmpty);
        check("com o porco", bench.getPassengers().size() == 1 && bench.getPassengers().get(0) instanceof EntityPig);
    }

    private void explosionAndCollision() {
        for (Entity e : List.copyOf((List<Entity>) world.loadedEntityList)) if (e.posX > X - 40) e.setDead();
        bench = spawn(TestEntities.BENCH.create(world), X + 0.5, Z + 0.5);
        EntityPig pig = spawn(new EntityPig(world), X + 0.5, Z + 2.5);
        world.createExplosion(null, X + 0.5, Y + 0.5, Z + 1.5, 2, false);
        check("explosão empurrou o porco", pig.motionZ != 0);
        check("explosão não mexeu no banco", bench.motionX == 0 && bench.motionY == 0 && bench.motionZ == 0);
        pig.setPos(X + 0.5, Y + 2, Z + 0.5);
        check("para em cima do banco", !world.getCollidingBoundingBoxes(pig, bench.boundingBox.copy()).isEmpty());
        pig.startRiding(bench, true);
        int before = world.getCollidingBoundingBoxes(pig, bench.boundingBox.copy()).size();
        check("montado, não bate no banco", before == 0);
    }
}
