package createdev;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityMinecartEmpty;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityEgg;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.world.WorldServer;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.neoforge.common.NeoForge;
import com.akashic.modern.neoforge.common.util.FakePlayer;
import com.akashic.modern.neoforge.common.util.TriState;
import com.akashic.modern.neoforge.event.entity.EntityEvent;
import com.akashic.modern.neoforge.event.entity.EntityJoinLevelEvent;
import com.akashic.modern.neoforge.event.entity.EntityLeaveLevelEvent;
import com.akashic.modern.neoforge.event.entity.EntityMountEvent;
import com.akashic.modern.neoforge.event.entity.ProjectileImpactEvent;
import com.akashic.modern.neoforge.event.entity.living.LivingBreatheEvent;
import com.akashic.modern.neoforge.event.entity.living.LivingChangeTargetEvent;
import com.akashic.modern.neoforge.event.entity.living.LivingDropsEvent;
import com.akashic.modern.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import com.akashic.modern.neoforge.event.entity.living.LivingEvent.LivingVisibilityEvent;
import com.akashic.modern.neoforge.event.entity.living.LivingExperienceDropEvent;
import com.akashic.modern.neoforge.event.entity.living.LivingIncomingDamageEvent;
import com.akashic.modern.neoforge.event.entity.living.LivingKnockBackEvent;
import com.akashic.modern.neoforge.event.entity.player.AttackEntityEvent;
import com.akashic.modern.neoforge.event.entity.player.PlayerInteractEvent;
import com.akashic.modern.neoforge.event.level.BlockEvent;
import com.akashic.modern.neoforge.event.tick.EntityTickEvent;
import com.akashic.modern.neoforge.event.tick.LevelTickEvent;
import com.akashic.modern.neoforge.event.tick.ServerTickEvent;
import com.akashic.modern.neoforge.internal.ForgeBridge;
import com.akashic.modern.neoforged.bus.api.Event;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.InteractionResult;
import com.akashic.modern.world.entity.EntityDimensions;
import com.akashic.modern.world.entity.EquipmentSlot;
import com.mojang.authlib.GameProfile;

/**
 * Provoca no servidor cada evento que o port promete e confere se ele chegou e se o jogo obedeceu à resposta.
 * Uso: {@code FICAR=20 dev/servidor.sh -Dcreatedev.events=true}.
 */
final class EventCheck {

    /** Altura da pista de provas, acima de qualquer terreno. */
    private static final int FLOOR = 200;

    private record Step(int pause, Runnable action) {}

    private final Deque<Step> steps = new ArrayDeque<>();
    private final List<String> failures = new ArrayList<>();
    private final WorldServer world;
    private final FakePlayer player;
    private final int x;
    private final int z;
    private int wait;
    private int passed;

    private EventCheck(MinecraftServer server) {
        world = server.worldServerForDimension(0);
        x = world.getSpawnPoint().posX;
        z = world.getSpawnPoint().posZ;
        player = new FakePlayer(
            world,
            new GameProfile(UUID.fromString("4ab4b8f2-9e0c-4b7e-a0a0-0c7d1f2b3a4c"), "[Prova]"));
    }

    static void run(MinecraftServer server) {
        ForgeBridge.init();
        EventCheck check = new EventCheck(server);
        check.plan();
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, e -> check.tick());
    }

    private void tick() {
        while (!steps.isEmpty() && wait-- <= 0) {
            Step step = steps.poll();
            try {
                step.action.run();
            } catch (Throwable e) {
                e.printStackTrace();
                failures.add("um passo quebrou: " + e);
            }
            wait = step.pause;
            if (!steps.isEmpty()) continue;
            failures.forEach(f -> System.out.println("CREATEDEV evento ERRADO: " + f));
            System.out.println("CREATEDEV eventos: " + passed + " certos, " + failures.size() + " errados");
        }
    }

    private void step(int waitAfter, Runnable action) {
        steps.add(new Step(waitAfter, action));
    }

    private void check(String what, boolean right) {
        if (right) passed++;
        else failures.add(what);
    }

    private void same(String what, Object expected, Object got) {
        check(what + ": esperado " + expected + ", veio " + got, Objects.equals(expected, got));
    }

    /** Um ouvinte que o roteiro liga e desliga, e que conta quantas vezes foi chamado. */
    private static final class Probe<E extends Event> {

        private final Consumer<E> listener;
        private int calls;
        private E last;

        Probe(Class<E> type, Consumer<E> reaction) {
            listener = e -> {
                calls++;
                last = e;
                reaction.accept(e);
            };
            NeoForge.EVENT_BUS.addListener(type, listener);
        }

        void close() {
            NeoForge.EVENT_BUS.unregister(listener);
        }
    }

    private <E extends Event> Probe<E> probe(Class<E> type, Consumer<E> reaction) {
        return new Probe<>(type, reaction);
    }

    private <T extends Entity> T spawn(T entity, double dx, double dz) {
        entity.setPosition(x + dx, FLOOR + 1, z + dz);
        world.spawnEntityInWorld(entity);
        return entity;
    }

    private void plan() {
        step(1, () -> {
            for (int dx = -8; dx <= 24; dx++)
                for (int dz = -8; dz <= 8; dz++) world.setBlock(x + dx, FLOOR, z + dz, Blocks.stone, 0, 2);
            player.setPosition(x, FLOOR + 1, z);
        });
        ticks();
        riding();
        damage();
        targets();
        equipment();
        breath();
        size();
        projectiles();
        blockClicks();
        entityClicks();
        blocks();
        step(0, () -> {
            for (Object e : world.getEntitiesWithinAABB(Entity.class, area())) ((Entity) e).setDead();
            for (int dx = -8; dx <= 24; dx++)
                for (int dz = -8; dz <= 8; dz++) for (int dy = 0; dy < 5; dy++)
                    world.setBlock(x + dx, FLOOR + dy, z + dz, Blocks.air, 0, 2);
        });
    }

    private AxisAlignedBB area() {
        return AxisAlignedBB.getBoundingBox(x - 10, FLOOR - 5, z - 10, x + 26, FLOOR + 10, z + 10);
    }

    private void ticks() {
        EntityCow[] cow = new EntityCow[1];
        Probe<?>[] probes = new Probe<?>[6];
        step(3, () -> {
            probes[0] = probe(EntityJoinLevelEvent.class, e -> {});
            cow[0] = spawn(new EntityCow(world), 0, 0);
            same("entrada da vaca no mundo", cow[0], ((EntityJoinLevelEvent) probes[0].last).getEntity());
            check("a vaca não veio do disco", !((EntityJoinLevelEvent) probes[0].last).loadedFromDisk());
            probes[0].close();
            int[] mine = new int[1];
            probes[1] = probe(EntityTickEvent.Pre.class, e -> {
                if (e.getEntity() == cow[0]) {
                    mine[0]++;
                    e.setCanceled(true);
                }
            });
            probes[2] = probe(EntityTickEvent.Post.class, e -> {
                if (e.getEntity() == cow[0]) mine[0] += 100;
            });
            probes[3] = probe(LevelTickEvent.Pre.class, e -> {});
            probes[4] = probe(EntityEvent.EnteringSection.class, e -> {});
            cow[0].getEntityData()
                .setIntArray("contagem", mine);
        });
        step(3, () -> {
            check(
                "tique de entidade cancelado sem o de depois",
                cow[0].getEntityData()
                    .getIntArray("contagem")[0] % 100 > 0
                    && cow[0].getEntityData()
                        .getIntArray("contagem")[0] < 100);
            check("tique do mundo", probes[3].calls > 0);
            probes[1].close();
            cow[0].setPosition(x + 20, FLOOR + 1, z);
        });
        step(2, () -> {
            check(
                "tique de depois da entidade",
                cow[0].getEntityData()
                    .getIntArray("contagem")[0] > 100);
            check("troca de pedaço ao andar 20 blocos", probes[4].calls > 0);
            check(
                "a troca foi de chunk",
                probes[4].last != null && ((EntityEvent.EnteringSection) probes[4].last).didChunkChange());
            probes[2].close();
            probes[3].close();
            probes[4].close();
            probes[5] = probe(EntityLeaveLevelEvent.class, e -> {});
            cow[0].setDead();
        });
        step(0, () -> {
            same("saída da vaca do mundo", cow[0], ((EntityLeaveLevelEvent) probes[5].last).getEntity());
            probes[5].close();
        });
    }

    private void riding() {
        step(2, () -> {
            EntityCow cow = spawn(new EntityCow(world), 0, 0);
            EntityMinecartEmpty cart = spawn(new EntityMinecartEmpty(world), 3, 0);
            Probe<EntityMountEvent> no = probe(EntityMountEvent.class, e -> e.setCanceled(true));
            cow.mountEntity(cart);
            check("montar cancelado", cow.ridingEntity == null && cart.riddenByEntity == null && no.calls == 1);
            no.close();
            Probe<EntityMountEvent> yes = probe(EntityMountEvent.class, e -> {});
            cow.mountEntity(cart);
            check("montar avisado", cow.ridingEntity == cart && yes.calls == 1 && yes.last.isMounting());
            cow.mountEntity(null);
            check("descer avisado", cow.ridingEntity == null && yes.calls == 2 && yes.last.isDismounting());
            cow.mountEntity(null);
            same("descer de nada não avisa", 2, yes.calls);
            yes.close();
            cow.setDead();
            cart.setDead();
        });
    }

    private void damage() {
        step(1, () -> {
            EntityZombie zombie = spawn(new EntityZombie(world), 5, 5);
            float health = zombie.getHealth();
            Probe<LivingIncomingDamageEvent> no = probe(LivingIncomingDamageEvent.class, e -> e.setCanceled(true));
            check("dano cancelado", !zombie.attackEntityFrom(DamageSource.generic, 4) && zombie.getHealth() == health);
            no.close();
            Probe<LivingIncomingDamageEvent> more = probe(LivingIncomingDamageEvent.class, e -> e.setAmount(6));
            zombie.attackEntityFrom(DamageSource.magic, 1);
            same("dano mudado", health - 6, zombie.getHealth());
            more.close();
            zombie.hurtResistantTime = 0;
            zombie.motionX = zombie.motionZ = 0;
            Probe<LivingKnockBackEvent> push = probe(LivingKnockBackEvent.class, e -> e.setStrength(2.4F));
            zombie.knockBack(player, 1, -1, 0);
            same("empurrão mais forte", 2.4F, (float) zombie.motionX);
            push.close();
            zombie.motionX = 0;
            Probe<LivingKnockBackEvent> still = probe(LivingKnockBackEvent.class, e -> e.setCanceled(true));
            zombie.knockBack(player, 1, -1, 0);
            same("empurrão cancelado", 0.0, zombie.motionX);
            still.close();
            zombie.setDead();
        });
        EntityZombie[] dying = new EntityZombie[1];
        Probe<?>[] probes = new Probe<?>[3];
        step(25, () -> {
            dying[0] = spawn(new EntityZombie(world), 5, -5);
            probes[0] = probe(LivingExperienceDropEvent.class, e -> e.setDroppedExperience(0));
            probes[1] = probe(LivingDropsEvent.class, e -> e.setCanceled(true));
            probes[2] = probe(AttackEntityEvent.class, e -> {});
            // A armadura natural do zumbi segura parte do soco, então ele fica com menos vida do que o soco tira.
            dying[0].setHealth(0.5F);
            player.attackTargetEntityWithCurrentItem(dying[0]);
            same("golpe de jogador", dying[0], ((AttackEntityEvent) probes[2].last).getTarget());
        });
        step(1, () -> {
            check("experiência avisada", probes[0].calls == 1);
            same(
                "quem matou",
                player,
                probes[0].last == null ? null : ((LivingExperienceDropEvent) probes[0].last).getAttackingPlayer());
            check("itens da morte avisados", probes[1].calls == 1);
            check(
                "nada caiu",
                world.getEntitiesWithinAABB(EntityXPOrb.class, area())
                    .isEmpty());
            for (Probe<?> p : probes) p.close();
        });
    }

    private void targets() {
        step(1, () -> {
            EntityZombie zombie = spawn(new EntityZombie(world), 6, 0);
            EntitySpider spider = spawn(new EntitySpider(world), 6, 3);
            Probe<LivingChangeTargetEvent> no = probe(LivingChangeTargetEvent.class, e -> e.setCanceled(true));
            zombie.setAttackTarget(player);
            check("alvo cancelado", zombie.getAttackTarget() == null && no.calls == 1);
            spider.attackEntityFrom(DamageSource.causePlayerDamage(player), 1);
            check("aranha não revida", spider.getEntityToAttack() == null && no.calls == 2);
            no.close();
            zombie.setAttackTarget(player);
            same("alvo permitido", player, zombie.getAttackTarget());
            spider.hurtResistantTime = 0;
            spider.attackEntityFrom(DamageSource.causePlayerDamage(player), 1);
            same("aranha revida", player, spider.getEntityToAttack());

            // O jogador falso não está na lista do mundo, então entra nela só para esta conta.
            player.setPosition(x, FLOOR + 1, z);
            world.playerEntities.add(player);
            player.capabilities.disableDamage = false;
            same("jogador visto", player, world.getClosestVulnerablePlayerToEntity(zombie, 16));
            Probe<LivingVisibilityEvent> hidden = probe(LivingVisibilityEvent.class, e -> e.modifyVisibility(0));
            same("jogador escondido", null, world.getClosestVulnerablePlayerToEntity(zombie, 16));
            same("quem procura", zombie, hidden.last.getLookingEntity());
            zombie.setPosition(x + 1.5, FLOOR + 1, z);
            same("escondido, mas perto demais", player, world.getClosestVulnerablePlayerToEntity(zombie, 16));
            hidden.close();
            world.playerEntities.remove(player);
            zombie.setDead();
            spider.setDead();
        });
    }

    private void equipment() {
        EntityZombie[] zombie = new EntityZombie[1];
        List<EquipmentSlot> slots = new ArrayList<>();
        Probe<?>[] probe = new Probe<?>[1];
        step(3, () -> {
            zombie[0] = spawn(new EntityZombie(world), 0, 5);
            for (int i = 0; i < 5; i++) zombie[0].setCurrentItemOrArmor(i, null);
        });
        step(2, () -> {
            probe[0] = probe(LivingEquipmentChangeEvent.class, e -> {
                if (e.getEntity() == zombie[0]) slots.add(e.getSlot());
            });
            zombie[0].setCurrentItemOrArmor(4, new ItemStack(Items.iron_helmet));
            zombie[0].setCurrentItemOrArmor(1, new ItemStack(Items.iron_boots));
        });
        step(1, () -> {
            same("equipamento trocado", List.of(EquipmentSlot.FEET, EquipmentSlot.HEAD), slots);
            probe[0].close();
            zombie[0].setDead();
        });
    }

    private void breath() {
        step(1, () -> {
            EntityCow cow = new EntityCow(world);
            for (int dy = 1; dy <= 3; dy++) world.setBlock(x - 4, FLOOR + dy, z, Blocks.water, 0, 2);
            cow.setPosition(x - 3.5, FLOOR + 1, z + 0.5);
            cow.setAir(100);
            Probe<LivingBreatheEvent> watch = probe(LivingBreatheEvent.class, e -> {});
            cow.onEntityUpdate();
            check("na água não respira", watch.calls == 1 && !watch.last.canBreathe());
            same("ar gasto na água", 99, cow.getAir());
            watch.close();
            Probe<LivingBreatheEvent> tank = probe(LivingBreatheEvent.class, e -> {
                e.setCanBreathe(true);
                e.setRefillAirAmount(300);
            });
            cow.onEntityUpdate();
            same("ar do tanque", 300, cow.getAir());
            tank.close();
            cow.setPosition(x - 1, FLOOR + 1, z);
            Probe<LivingBreatheEvent> choke = probe(LivingBreatheEvent.class, e -> {
                e.setCanBreathe(false);
                e.setConsumeAirAmount(5);
            });
            cow.onEntityUpdate();
            same("sem ar fora da água", 295, cow.getAir());
            choke.close();
            for (int dy = 1; dy <= 3; dy++) world.setBlock(x - 4, FLOOR + dy, z, Blocks.air, 0, 2);
        });
    }

    private void size() {
        step(1, () -> {
            Probe<EntityEvent.Size> small = probe(
                EntityEvent.Size.class,
                e -> e.setNewSize(
                    EntityDimensions.fixed(0.6F, 0.8F)
                        .withEyeHeight(0)));
            FakePlayer tiny = new FakePlayer(world, player.getGameProfile());
            same("altura do jogador pequeno", 0.8F, tiny.height);
            same("olhos no chão", 0F, tiny.getEyeHeight());
            check("o tamanho foi pedido ao nascer", small.calls >= 1);
            small.close();
            tiny.setPosition(x, FLOOR + 1, z);
            world.setBlock(x, FLOOR + 2, z, Blocks.stone, 0, 2);
            tiny.setSneaking(true);
            tiny.onUpdateEntity();
            same("sem espaço, continua pequeno", 0.8F, tiny.height);
            world.setBlock(x, FLOOR + 2, z, Blocks.air, 0, 2);
            tiny.onUpdateEntity();
            same("com espaço, cresce", 1.8F, tiny.height);
            same("olhos no lugar", 1.62F, tiny.getEyeHeight());
        });
    }

    private void projectiles() {
        Entity[] shots = new Entity[2];
        Probe<?>[] probe = new Probe<?>[1];
        step(6, () -> {
            probe[0] = probe(ProjectileImpactEvent.class, e -> e.setCanceled(true));
            shots[0] = new EntityEgg(world, x + 0.5, FLOOR + 2, z + 0.5);
            shots[0].motionY = -0.8;
            world.spawnEntityInWorld(shots[0]);
            shots[1] = new EntityArrow(world, x + 2.5, FLOOR + 2, z + 0.5);
            shots[1].motionY = -0.8;
            world.spawnEntityInWorld(shots[1]);
        });
        step(1, () -> {
            check("acertos avisados: " + probe[0].calls, probe[0].calls >= 2);
            check("o ovo atravessou", !shots[0].isDead && shots[0].posY < FLOOR + 0.5);
            check("a flecha atravessou", !shots[1].isDead && shots[1].posY < FLOOR + 0.5);
            probe[0].close();
            shots[0].setDead();
            shots[1].setDead();
        });
    }

    private boolean rightClick(ItemStack held, int bx, int by, int bz) {
        player.inventory.setInventorySlotContents(player.inventory.currentItem, held);
        return player.theItemInWorldManager.activateBlockOrUseItem(player, world, held, bx, by, bz, 1, 0.25F, 1, 0.75F);
    }

    private void blockClicks() {
        step(1, () -> {
            int y = FLOOR + 1;
            world.setBlock(x, y, z, Blocks.lever, 5, 2);
            Probe<PlayerInteractEvent.RightClickBlock> see = probe(PlayerInteractEvent.RightClickBlock.class, e -> {});
            rightClick(null, x, y, z);
            same("alavanca virada", 13, world.getBlockMetadata(x, y, z));
            same("mão do clique", InteractionHand.MAIN_HAND, see.last.getHand());
            same("ponto do clique", (double) x + 0.25, see.last.getHitVec()
                .getLocation().x);
            same("bloco do clique", new BlockPos(x, y, z), see.last.getPos());
            see.close();

            Probe<PlayerInteractEvent.RightClickBlock> no = probe(PlayerInteractEvent.RightClickBlock.class, e -> {
                e.setCanceled(true);
                e.setCancellationResult(InteractionResult.SUCCESS);
            });
            rightClick(null, x, y, z);
            same("clique cancelado", 13, world.getBlockMetadata(x, y, z));
            no.close();

            Probe<PlayerInteractEvent.RightClickBlock> deny = probe(
                PlayerInteractEvent.RightClickBlock.class,
                e -> e.setUseBlock(TriState.FALSE));
            rightClick(new ItemStack(Blocks.dirt), x, y, z);
            same("bloco proibido", 13, world.getBlockMetadata(x, y, z));
            same("o item ainda vale", Blocks.dirt, world.getBlock(x, y + 1, z));
            deny.close();
            world.setBlock(x, y + 1, z, Blocks.air, 0, 2);

            Probe<PlayerInteractEvent.RightClickBlock> force = probe(
                PlayerInteractEvent.RightClickBlock.class,
                e -> e.setUseBlock(TriState.TRUE));
            player.setSneaking(true);
            rightClick(new ItemStack(Blocks.dirt), x, y, z);
            same("bloco obrigado mesmo agachado", 5, world.getBlockMetadata(x, y, z));
            player.setSneaking(false);
            force.close();

            Probe<PlayerInteractEvent.LeftClickBlock> left = probe(
                PlayerInteractEvent.LeftClickBlock.class,
                e -> e.setCanceled(true));
            player.theItemInWorldManager.onBlockClicked(x, y, z, 1);
            same("começo da quebra", PlayerInteractEvent.LeftClickBlock.Action.START, left.last.getAction());
            check("quebra cancelada", world.getBlock(x, y, z) == Blocks.lever);
            left.close();
            world.setBlock(x, y, z, Blocks.air, 0, 2);
        });
    }

    private void entityClicks() {
        step(1, () -> {
            EntityCow cow = spawn(new EntityCow(world), 2, 2);
            player.inventory.setInventorySlotContents(player.inventory.currentItem, new ItemStack(Items.bucket));
            Probe<PlayerInteractEvent.EntityInteract> no = probe(PlayerInteractEvent.EntityInteract.class, e -> {
                e.setCanceled(true);
                e.setCancellationResult(InteractionResult.SUCCESS);
            });
            check("clique na vaca resolvido pelo port", player.interactWith(cow));
            same("vaca clicada", cow, no.last.getTarget());
            same("o balde continua vazio", Items.bucket, player.inventory.getCurrentItem()
                .getItem());
            no.close();
            Probe<PlayerInteractEvent.EntityInteract> pass = probe(
                PlayerInteractEvent.EntityInteract.class,
                e -> e.setCanceled(true));
            check("cancelado sem resultado, o item segue", !player.interactWith(cow));
            pass.close();
            player.interactWith(cow);
            same("sem ninguém, a vaca dá leite", Items.milk_bucket, player.inventory.getCurrentItem()
                .getItem());
            player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
            cow.setDead();
        });
    }

    private void blocks() {
        step(1, () -> {
            int y = FLOOR + 1;
            Probe<BlockEvent.EntityPlaceEvent> no = probe(
                BlockEvent.EntityPlaceEvent.class,
                e -> e.setCanceled(true));
            rightClick(new ItemStack(Blocks.dirt), x + 1, FLOOR, z);
            check("bloco posto avisado", no.calls == 1);
            same("bloco posto", Blocks.dirt, no.last.getPlacedBlock()
                .getBlock());
            same("colocação desfeita", Blocks.air, world.getBlock(x + 1, y, z));
            no.close();
            rightClick(new ItemStack(Blocks.dirt), x + 1, FLOOR, z);
            Block placed = world.getBlock(x + 1, y, z);
            same("colocação permitida", Blocks.dirt, placed);
            Probe<BlockEvent.BreakEvent> keep = probe(BlockEvent.BreakEvent.class, e -> e.setCanceled(true));
            player.theItemInWorldManager.tryHarvestBlock(x + 1, y, z);
            check("quebra avisada e desfeita", keep.calls == 1 && world.getBlock(x + 1, y, z) == Blocks.dirt);
            keep.close();
            player.theItemInWorldManager.tryHarvestBlock(x + 1, y, z);
            same("quebra permitida", Blocks.air, world.getBlock(x + 1, y, z));
        });
    }
}
