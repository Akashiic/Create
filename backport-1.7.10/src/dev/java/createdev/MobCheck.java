package createdev;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.entity.item.EntityFireworkRocket;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntitySmallFireball;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.WorldServer;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.ext.EntityExt.RemovalReason;
import com.akashic.modern.ext.FallingBlockExt;
import com.akashic.modern.ext.FireworkExt;
import com.akashic.modern.ext.HorseExt;
import com.akashic.modern.neoforge.common.NeoForge;
import com.akashic.modern.neoforge.common.util.FakePlayer;
import com.akashic.modern.neoforge.event.entity.EntityEvent;
import com.akashic.modern.stats.Stats;
import com.akashic.modern.world.entity.EntityType;
import com.akashic.modern.world.entity.projectile.Projectile;
import com.akashic.modern.world.level.GameType;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.phys.AABB;
import com.akashic.modern.world.phys.Vec3;
import com.mojang.authlib.GameProfile;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** Prova no servidor os métodos modernos das criaturas, do jogador falso e do que as máquinas atiram. */
public final class MobCheck {

    private static final int X = 1300;
    private static final int Y = 200;
    private static final int Z = 1000;

    private final WorldServer world;
    private final List<Entity> made = new ArrayList<>();
    private int ticks;
    private int right;
    private int wrong;

    private EntityZombie still;
    private EntityZombie falling;
    private EntityFireworkRocket straight;
    private EntityFireworkRocket upward;
    private EntitySmallFireball ball;
    private EntityFallingBlock anvil;
    private Vec3 ballBefore;

    private MobCheck(WorldServer world) {
        this.world = world;
    }

    static void run(WorldServer world) {
        FMLCommonHandler.instance()
            .bus()
            .register(new MobCheck(world));
    }

    private void check(String what, boolean ok) {
        if (ok) right++;
        else wrong++;
        ServerChecks.say("%s %s", ok ? "certo " : "ERRADO", what);
    }

    @SubscribeEvent
    public void tick(TickEvent.WorldTickEvent event) {
        if (event.world != world || event.phase != TickEvent.Phase.END) return;
        ticks++;
        try {
            if (ticks == 5) build();
            if (ticks == 6) targets();
            if (ticks == 7) horse();
            if (ticks == 8) fakePlayer();
            if (ticks == 9) hurt();
            if (ticks == 10) teleport();
            if (ticks == 11) launch();
            if (ticks == 21) flying();
            if (ticks == 60) landed();
        } catch (RuntimeException | LinkageError e) {
            e.printStackTrace();
            check("sem erro: " + e, false);
        }
        if (ticks == 61) {
            for (Entity e : made) e.setDead();
            ServerChecks.say("criaturas: %d certas, %d erradas", right, wrong);
        }
    }

    private void build() {
        for (int cx = -3; cx <= 4; cx++)
            for (int cz = -3; cz <= 3; cz++) world.theChunkProviderServer.loadChunk((X >> 4) + cx, (Z >> 4) + cz);
        for (int dx = -5; dx < 40; dx++) for (int dz = -8; dz < 9; dz++) {
            world.setBlock(X + dx, Y - 1, Z + dz, Blocks.stone, 0, 2);
            for (int y = 0; y < 14; y++) world.setBlockToAir(X + dx, Y + y, Z + dz);
        }
        for (Object e : new ArrayList<>(world.loadedEntityList)) if (e instanceof Entity old && Math.abs(old.posX - X) < 64
            && Math.abs(old.posZ - Z) < 64) old.setDead();
    }

    private <T extends Entity> T put(T entity, double x, double y, double z) {
        entity.setPos(x, y, z);
        if (entity instanceof EntityLiving mob) mob.func_110163_bv();
        world.spawnEntityInWorld(entity);
        made.add(entity);
        return entity;
    }

    private void targets() {
        EntityPig prey = put(new EntityPig(world), X + 1.5, Y, Z + 6.5);
        EntityZombie zombie = put(new EntityZombie(world), X + 3.5, Y, Z + 6.5);
        zombie.setTarget(prey);
        check("alvo de quem usa tarefas", zombie.getTarget() == prey && zombie.getAttackTarget() == prey);
        zombie.stopTargetGoals();
        check("as tarefas de alvo soltaram", zombie.getTarget() == null);

        EntityPigZombie pigman = put(new EntityPigZombie(world), X + 5.5, Y, Z + 6.5);
        NBTTagCompound anger = pigman.saveWithoutId(new NBTTagCompound());
        anger.setShort("Anger", (short) 300);
        pigman.load(anger);
        pigman.setTarget(prey);
        check("alvo de quem usa a inteligência antiga", pigman.getTarget() == prey);
        pigman.setTarget(null);
        pigman.stopBeingAngry();
        check(
            "porco zumbi esqueceu",
            pigman.getTarget() == null && pigman.saveWithoutId(new NBTTagCompound())
                .getShort("Anger") == 0);

        EntityWolf wolf = put(new EntityWolf(world), X + 7.5, Y, Z + 6.5);
        wolf.setAngry(true);
        wolf.stopBeingAngry();
        check("lobo se acalmou", !wolf.isAngry());
        wolf.setLeashedToEntity(prey, false);
        check("quem segura a guia", wolf.getLeashHolder() == prey);
        wolf.clearLeashed(false, false);

        check(
            "busca por tipo",
            world.getEntities(EntityType.of(prey), new AABB(X - 5, Y - 1, Z - 8, X + 30, Y + 3, Z + 9), e -> true)
                .equals(List.of(prey)));
        check("voando com élitros: não", !zombie.isFallFlying());
        zombie.startFallFlying();
        check("voando com élitros: sim, sem mexer nas outras marcas", zombie.isFallFlying() && !zombie.isSneaking());
    }

    private void horse() {
        EntityHorse horse = put(new EntityHorse(world), X + 9.5, Y, Z + 6.5);
        horse.setHorseType(0);
        horse.setHorseTamed(true);
        NBTTagCompound dressed = horse.saveWithoutId(new NBTTagCompound());
        dressed.setTag("ArmorItem", new ItemStack(Items.golden_horse_armor).writeToNBT(new NBTTagCompound()));
        horse.load(dressed);
        check("cavalo comum", horse.isPlainHorse());
        check("armadura do cavalo", horse.getBodyArmorItem().getItem() == Items.golden_horse_armor);
        EntityHorse skeleton = EntityType.SKELETON_HORSE.create(world);
        skeleton.deserializeNBT(HorseExt.asSkeleton(horse.saveWithoutId(new NBTTagCompound())));
        check(
            "virou esqueleto, domado, sem armadura e com outra identidade",
            skeleton.getHorseType() == HorseExt.SKELETON && skeleton.isTame()
                && skeleton.getBodyArmorItem().isEmpty()
                && !skeleton.getUUID().equals(horse.getUUID()));
        check("o tipo é o do esqueleto", skeleton.getType() == EntityType.SKELETON_HORSE);
    }

    private static final class Low extends FakePlayer {

        private RemovalReason removed;

        Low(WorldServer level) {
            super(level, new GameProfile(UUID.fromString("9e2faded-cafe-4ec2-c314-dad129ae971d"), "Baixo"));
        }

        @Override
        public void remove(RemovalReason reason) {
            removed = reason;
            super.remove(reason);
        }
    }

    private void fakePlayer() {
        FakePlayer common = new FakePlayer(world, new GameProfile(UUID.randomUUID(), "Comum"));
        check("olhos do jogador falso comum: " + common.getEyeHeight(), Math.abs(common.getEyeHeight() - 1.62) < 0.01);
        NeoForge.EVENT_BUS.addListener((EntityEvent.Size event) -> {
            if (event.getEntity() instanceof Low) event.setNewSize(
                event.getNewSize()
                    .withEyeHeight(0));
        });
        Low low = new Low(world);
        check("o evento baixou os olhos", low.getEyeHeight() == 0 && low.getEyePosition().equals(low.position()));
        BlockPos pos = new BlockPos(X, Y - 1, Z);
        check("sobrevivência quebra", !low.blockActionRestricted(world, pos, GameType.SURVIVAL));
        low.capabilities.allowEdit = false;
        check("aventura não quebra pedra na mão", low.blockActionRestricted(world, pos, GameType.ADVENTURE));
        check("espectador não quebra", low.blockActionRestricted(world, pos, GameType.SPECTATOR));
        check("ataque sempre inteiro", low.getAttackStrengthScale(0.5F) == 1);
        low.awardStat(Stats.BLOCK_MINED.get(Blocks.stone));
        low.awardStat(Stats.BELL_RING);
        check("estatística de pedra existe", Stats.BLOCK_MINED.get(Blocks.stone) != null);
        low.discard();
        check("remove foi chamado", low.removed == RemovalReason.DISCARDED && low.isDead);
        check(
            "lista de jogadores",
            world.func_73046_m()
                .getConfigurationManager()
                .getPlayer(UUID.randomUUID()) == null
                && world.func_73046_m()
                    .getConfigurationManager()
                    .getPlayers()
                    .isEmpty());
        EntityPlayerMP any = low;
        check("sem teclas apertadas", !any.port$isJumping());
    }

    private void hurt() {
        EntityPig pig = put(new EntityPig(world), X + 11.5, Y, Z + 6.5);
        float before = pig.getHealth();
        pig.causeFallDamage(9, 0, pig.damageSources().fall());
        check("queda sem multiplicador não machuca", pig.getHealth() == before);
        pig.causeFallDamage(7, 1, pig.damageSources().fall());
        check("queda de 7 tira 4: " + (before - pig.getHealth()), before - pig.getHealth() == 4);
        EntityPig second = put(new EntityPig(world), X + 12.5, Y, Z + 6.5);
        second.causeFallDamage(9, 0.5F, second.damageSources().fall());
        check("queda de 9 pela metade tira 3: " + (before - second.getHealth()), before - second.getHealth() == 3);
        second.hurtResistantTime = 0;
        second.setInvulnerable(true);
        float left = second.getHealth();
        second.attackEntityFrom(second.damageSources().generic(), 2);
        check("invulnerável", second.isInvulnerable() && second.getHealth() == left);
        check("dados só de operador", new EntityFallingBlock(world).onlyOpCanSetNbt() && !pig.onlyOpCanSetNbt());
        pig.setPortalCooldown();
        check("espera do portal", pig.timeUntilPortal == pig.getPortalCooldown());
        pig.absMoveTo(X + 13.5, Y, Z + 6.5, 370, 95);
        check("lugar e rotação", pig.getX() == X + 13.5 && pig.rotationYaw == 10 && pig.rotationPitch == 90);
    }

    private void teleport() {
        EntityLivingBase mob = put(new EntitySkeleton(world), X + 15.5, Y, Z);
        check(
            "caiu no chão mais próximo: " + mob.position(),
            mob.randomTeleport(X + 17.25, Y + 6.5, Z + 1.5, true) && mob.getX() == X + 17.25 && mob.getY() == Y + 0.5);
        Vec3 before = mob.position();
        world.setBlock(X + 19, Y, Z, Blocks.flowing_water, 0, 2);
        check("não entra na água", !mob.randomTeleport(X + 19.5, Y + 3, Z + 0.5, true) && mob.position().equals(before));
        world.setBlockToAir(X + 19, Y, Z);
        world.setBlock(X + 21, Y + 1, Z, Blocks.stone, 0, 2);
        check("não cabe com o teto baixo", !mob.randomTeleport(X + 21.5, Y + 0.2, Z + 0.5, false));
        world.setBlockToAir(X + 21, Y + 1, Z);
    }

    private void launch() {
        still = new EntityZombie(world);
        still.setNoAi(true);
        EntityZombie copy = new EntityZombie(world);
        copy.load(still.saveWithoutId(new NBTTagCompound()));
        check("sem inteligência foi salvo", copy.isNoAi());
        put(still, X + 25.5, Y + 8, Z + 3.5);
        falling = put(new EntityZombie(world), X + 27.5, Y + 8, Z + 3.5);

        ItemStack rocket = new ItemStack(Items.fireworks);
        straight = put(FireworkExt.shotAtAngle(world, rocket, X + 0.5, Y + 5, Z - 3.5), X + 0.5, Y + 5, Z - 3.5);
        ((Projectile) straight).shoot(1, 0, 0, 0.5F, 0);
        upward = put(new EntityFireworkRocket(world, X + 0.5, Y + 5, Z - 5.5, rocket), X + 0.5, Y + 5, Z - 5.5);
        ball = put(Projectile.smallFireball(world, X + 0.5, Y + 5, Z - 1.5, new Vec3(1, 0, 0)), X + 0.5, Y + 5, Z - 1.5);
        check("bola de fogo já sai andando", Math.abs(ball.motionX - 0.1) < 1.0E-6);
        ballBefore = ball.position();
        BlockState state = Blocks.anvil.defaultBlockState();
        anvil = FallingBlockExt.create(world, X + 30.5, Y + 4.25, Z + 0.5, state);
        check("bigorna caindo", anvil.getBlockState() == state && Math.abs(anvil.getY() - Y - 4.25) < 1.0E-6);
        anvil.field_145812_b = 1;
        world.addFreshEntity(anvil);
        made.add(anvil);
    }

    private void flying() {
        check("sem inteligência não cai: " + still.getY(), still.getY() == Y + 8);
        check("com inteligência cai: " + falling.getY(), falling.getY() < Y + 7);
        double far = straight.getX() - X - 0.5;
        check("fogo atirado de lado segue reto: " + far, Math.abs(far - 5) < 0.51 && straight.getY() == Y + 5);
        check("a marca foi salva", straight.saveWithoutId(new NBTTagCompound()).getBoolean("ShotAtAngle"));
        check("fogo comum sobe: " + upward.getY(), upward.getY() > Y + 6);
        // Em dez tiques, soma de velocidades que começam em 0,1 e viram (v + 0,1) × 0,95.
        double sum = 0, speed = 0.1;
        for (int i = 0; i < 10; i++) {
            sum += speed;
            speed = (speed + 0.1) * 0.95;
        }
        double gone = ball.getX() - ballBefore.x;
        check("bola de fogo acelera: " + gone + " de " + sum, Math.abs(gone - sum) < 0.01);
    }

    private void landed() {
        Block block = world.getBlock(X + 30, Y, Z);
        check("bigorna pousou: " + block.getUnlocalizedName(), block == Blocks.anvil && anvil.isDead);
    }
}
