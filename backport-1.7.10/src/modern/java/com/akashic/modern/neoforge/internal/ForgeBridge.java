package com.akashic.modern.neoforge.internal;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.WorldEvent;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.neoforge.attachment.EntityAttachments;
import com.akashic.modern.neoforge.capabilities.CapabilityListeners;
import com.akashic.modern.neoforge.common.util.BlockSnapshot;
import com.akashic.modern.neoforge.event.entity.EntityEvent;
import com.akashic.modern.neoforge.event.entity.EntityJoinLevelEvent;
import com.akashic.modern.neoforge.event.entity.living.LivingDropsEvent;
import com.akashic.modern.neoforge.event.entity.living.LivingEvent;
import com.akashic.modern.neoforge.event.entity.player.AttackEntityEvent;
import com.akashic.modern.neoforge.event.entity.player.ItemTooltipEvent;
import com.akashic.modern.neoforge.event.entity.player.PlayerEvent;
import com.akashic.modern.neoforge.event.entity.player.PlayerInteractEvent;
import com.akashic.modern.neoforge.event.level.BlockEvent;
import com.akashic.modern.neoforge.event.level.ChunkEvent;
import com.akashic.modern.neoforge.event.level.LevelEvent;
import com.akashic.modern.neoforge.event.tick.LevelTickEvent;
import com.akashic.modern.neoforge.event.tick.PlayerTickEvent;
import com.akashic.modern.neoforge.event.tick.ServerTickEvent;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.world.level.Dimensions;
import com.akashic.modern.world.level.block.state.BlockState;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.EventBus;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.FMLLaunchHandler;
import cpw.mods.fml.relauncher.Side;

/**
 * Faz o Forge 1.7.10 disparar os eventos do jogo moderno que têm equivalente nele. Os que não têm saem dos mixins de
 * {@code mixin.event}. Os eventos só de cliente ficam na ponte do cliente.
 */
public final class ForgeBridge {

    /** Tempo de um tique, em nanossegundos. */
    private static final long TICK = 50_000_000;

    private static boolean started;
    private static long tickStart;
    private static boolean loadingFromDisk;
    /** Quem acabou de ganhar um corpo novo sem ter morrido, porque o aviso de renascimento não diz isso. */
    private static EntityPlayer returned;

    private ForgeBridge() {}

    /** Liga tudo. Deve ser chamado no carregamento, antes de qualquer mundo; da segunda vez em diante não faz nada. */
    public static void init() {
        if (started) return;
        started = true;
        ticks(
            FMLCommonHandler.instance()
                .bus());
        players(
            FMLCommonHandler.instance()
                .bus());
        world(MinecraftForge.EVENT_BUS);
        entities(MinecraftForge.EVENT_BUS);
        clicks(MinecraftForge.EVENT_BUS);
        if (FMLLaunchHandler.side()
            .isClient()) ClientBridge.init();
    }

    // Tiques

    private static void ticks(EventBus bus) {
        BooleanSupplier haveTime = () -> System.nanoTime() - tickStart < TICK;
        LegacyEvents.link(bus, TickEvent.ServerTickEvent.class, e -> {
            var server = FMLCommonHandler.instance()
                .getMinecraftServerInstance();
            if (e.phase == TickEvent.Phase.END) return new ServerTickEvent.Post(haveTime, server);
            tickStart = System.nanoTime();
            return new ServerTickEvent.Pre(haveTime, server);
        });
        // O do cliente o Forge 1.7.10 não dispara.
        LegacyEvents.link(
            bus,
            TickEvent.WorldTickEvent.class,
            e -> e.side == Side.CLIENT ? null
                : e.phase == TickEvent.Phase.START ? new LevelTickEvent.Pre(haveTime, e.world)
                    : new LevelTickEvent.Post(haveTime, e.world));
        LegacyEvents.link(
            bus,
            TickEvent.PlayerTickEvent.class,
            e -> e.phase == TickEvent.Phase.START ? new PlayerTickEvent.Pre(e.player)
                : new PlayerTickEvent.Post(e.player));
    }

    // Jogadores

    private static void players(EventBus bus) {
        LegacyEvents.link(
            bus,
            cpw.mods.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent.class,
            e -> new PlayerEvent.PlayerLoggedInEvent(e.player));
        LegacyEvents.link(
            bus,
            cpw.mods.fml.common.gameevent.PlayerEvent.PlayerLoggedOutEvent.class,
            e -> new PlayerEvent.PlayerLoggedOutEvent(e.player));
        LegacyEvents.link(bus, cpw.mods.fml.common.gameevent.PlayerEvent.PlayerRespawnEvent.class, e -> {
            boolean alive = e.player == returned;
            returned = null;
            return new PlayerEvent.PlayerRespawnEvent(e.player, alive);
        });
        LegacyEvents.link(
            bus,
            cpw.mods.fml.common.gameevent.PlayerEvent.PlayerChangedDimensionEvent.class,
            e -> new PlayerEvent.PlayerChangedDimensionEvent(
                e.player,
                Dimensions.key(e.fromDim),
                Dimensions.key(e.toDim)));
        LegacyEvents.link(
            bus,
            cpw.mods.fml.common.gameevent.PlayerEvent.ItemCraftedEvent.class,
            e -> new PlayerEvent.ItemCraftedEvent(e.player, e.crafting, e.craftMatrix));
    }

    // Mundo

    private static void world(EventBus bus) {
        LegacyEvents.link(bus, WorldEvent.Load.class, e -> new LevelEvent.Load(e.world));
        LegacyEvents.link(bus, WorldEvent.Unload.class, e -> new LevelEvent.Unload(e.world));
        LegacyEvents.link(bus, WorldEvent.Save.class, e -> new LevelEvent.Save(e.world));
        LegacyEvents.link(bus, net.minecraftforge.event.world.ChunkEvent.Load.class, e -> {
            Chunk chunk = e.getChunk();
            CapabilityListeners.invalidateChunk(e.world, chunk.xPosition, chunk.zPosition);
            // O 1.7.10 não conta se o pedaço acabou de ser gerado, mas um que ninguém visitou nem decorou é novo.
            return new ChunkEvent.Load(chunk, !chunk.isTerrainPopulated && chunk.inhabitedTime == 0);
        });
        LegacyEvents.link(bus, net.minecraftforge.event.world.ChunkEvent.Unload.class, e -> {
            Chunk chunk = e.getChunk();
            CapabilityListeners.invalidateChunk(e.world, chunk.xPosition, chunk.zPosition);
            return new ChunkEvent.Unload(chunk);
        });

        LegacyEvents.link(
            bus,
            net.minecraftforge.event.world.BlockEvent.BreakEvent.class,
            e -> new BlockEvent.BreakEvent(
                e.world,
                new BlockPos(e.x, e.y, e.z),
                BlockState.of(e.block, e.blockMetadata),
                e.getPlayer()));
        LegacyEvents.route(bus, BlockEvent.BreakEvent.class, e -> {
            if (e.getPlayer() == null || e.getLevel().isRemote) return null;
            BlockPos pos = e.getPos();
            BlockState state = e.getState();
            return new LegacyEvents.Pair<>(
                new net.minecraftforge.event.world.BlockEvent.BreakEvent(
                    pos.getX(),
                    pos.getY(),
                    pos.getZ(),
                    e.getLevel(),
                    state.getBlock(),
                    state.getMeta(),
                    e.getPlayer()),
                e);
        });

        // Traz também o de vários blocos, que é um tipo dele.
        LegacyEvents.link(bus, net.minecraftforge.event.world.BlockEvent.PlaceEvent.class, e -> {
            BlockState against = placedAgainst(e.blockSnapshot, e.placedAgainst);
            if (e instanceof net.minecraftforge.event.world.BlockEvent.MultiPlaceEvent multi)
                return new BlockEvent.EntityMultiPlaceEvent(
                    multi.getReplacedBlockSnapshots()
                        .stream()
                        .map(BlockSnapshot::of)
                        .toList(),
                    against,
                    e.player);
            return new BlockEvent.EntityPlaceEvent(BlockSnapshot.of(e.blockSnapshot), against, e.player);
        });
        LegacyEvents.route(
            bus,
            BlockEvent.EntityPlaceEvent.class,
            e -> e.getEntity() instanceof EntityPlayer player ? new LegacyEvents.Pair<>(
                new net.minecraftforge.event.world.BlockEvent.PlaceEvent(
                    e.getBlockSnapshot()
                        .toLegacy(),
                    e.getPlacedAgainst()
                        .getBlock(),
                    player),
                e) : null);
        LegacyEvents.route(
            bus,
            BlockEvent.EntityMultiPlaceEvent.class,
            e -> e.getEntity() instanceof EntityPlayer player ? new LegacyEvents.Pair<>(
                new net.minecraftforge.event.world.BlockEvent.MultiPlaceEvent(
                    e.getReplacedBlockSnapshots()
                        .stream()
                        .map(BlockSnapshot::toLegacy)
                        .toList(),
                    e.getPlacedAgainst()
                        .getBlock(),
                    player),
                e) : null);
    }

    /** O 1.7.10 só guarda o bloco em que o novo foi apoiado; o estado vem do vizinho que for desse bloco. */
    private static BlockState placedAgainst(net.minecraftforge.common.util.BlockSnapshot placed, Block against) {
        World world = placed.world;
        for (Direction side : Direction.values()) {
            int x = placed.x + side.getStepX();
            int y = placed.y + side.getStepY();
            int z = placed.z + side.getStepZ();
            if (world.getBlock(x, y, z) == against)
                return BlockState.of(against, world.getBlockMetadata(x, y, z));
        }
        return against.defaultBlockState();
    }

    // Entidades

    /** As entidades que entrarem no mundo até {@link #endLoading} vieram do arquivo dele. */
    public static void beginLoading() {
        loadingFromDisk = true;
    }

    public static void endLoading() {
        loadingFromDisk = false;
    }

    private static void entities(EventBus bus) {
        LegacyEvents.link(bus, net.minecraftforge.event.entity.EntityEvent.EntityConstructing.class, e -> {
            EntityAttachments.attach(e.entity);
            return new EntityEvent.EntityConstructing(e.entity);
        });
        LegacyEvents.link(
            bus,
            net.minecraftforge.event.entity.EntityJoinWorldEvent.class,
            e -> new EntityJoinLevelEvent(e.entity, e.world, loadingFromDisk && !e.world.isRemote));
        LegacyEvents.link(
            bus,
            net.minecraftforge.event.entity.living.LivingDropsEvent.class,
            e -> new LivingDropsEvent(e.entityLiving, e.source, e.drops, e.recentlyHit));
        LegacyEvents.link(
            bus,
            net.minecraftforge.event.entity.living.LivingEvent.LivingJumpEvent.class,
            e -> new LivingEvent.LivingJumpEvent(e.entityLiving));

        LegacyEvents.link(
            bus,
            net.minecraftforge.event.entity.player.PlayerEvent.StartTracking.class,
            e -> new PlayerEvent.StartTracking(e.entityPlayer, e.target));
        LegacyEvents.link(
            bus,
            net.minecraftforge.event.entity.player.PlayerEvent.StopTracking.class,
            e -> new PlayerEvent.StopTracking(e.entityPlayer, e.target));
        LegacyEvents.link(bus, net.minecraftforge.event.entity.player.PlayerEvent.Clone.class, e -> {
            EntityAttachments.copy(e.original, e.entityPlayer, e.wasDeath);
            returned = e.wasDeath ? null : e.entityPlayer;
            return new PlayerEvent.Clone(e.entityPlayer, e.original, e.wasDeath);
        });
        LegacyEvents.link(
            bus,
            net.minecraftforge.event.entity.player.AttackEntityEvent.class,
            e -> new AttackEntityEvent(e.entityPlayer, e.target));
        LegacyEvents.linkPairs(bus, net.minecraftforge.event.entity.player.ItemTooltipEvent.class, TooltipPair::new);
    }

    /** A descrição de um item: textos soltos no 1.7.10, componentes no jogo moderno. */
    private static final class TooltipPair
        extends LegacyEvents.Pair<net.minecraftforge.event.entity.player.ItemTooltipEvent, ItemTooltipEvent> {

        /** Texto de cada componente que veio do 1.7.10, para devolver igual o que ninguém mudou. */
        private final Map<Component, String> known = new IdentityHashMap<>();
        private List<String> last = List.of();

        TooltipPair(net.minecraftforge.event.entity.player.ItemTooltipEvent legacy) {
            super(legacy, new ItemTooltipEvent(legacy.itemStack, legacy.entityPlayer, new ArrayList<>()));
        }

        @Override
        void push() {
            if (legacy.toolTip.equals(last)) return;
            List<Component> lines = modern.getToolTip();
            List<Component> before = new ArrayList<>(lines);
            lines.clear();
            for (String text : legacy.toolTip) {
                int old = last.indexOf(text);
                Component line = old < 0 ? Component.literal(text) : before.get(old);
                known.put(line, text);
                lines.add(line);
            }
            last = new ArrayList<>(legacy.toolTip);
        }

        @Override
        void pull() {
            List<String> texts = new ArrayList<>();
            for (Component line : modern.getToolTip()) {
                String text = known.get(line);
                texts.add(text == null ? line.getLegacy() : text);
            }
            if (!texts.equals(last)) {
                legacy.toolTip.clear();
                legacy.toolTip.addAll(texts);
            }
            last = texts;
        }
    }

    // Cliques

    private static void clicks(EventBus bus) {
        LegacyEvents
            .linkPairs(bus, net.minecraftforge.event.entity.player.PlayerInteractEvent.class, Clicks::incoming);
        LegacyEvents.linkPairs(bus, net.minecraftforge.event.entity.player.EntityInteractEvent.class, Clicks::incoming);
        LegacyEvents.route(bus, PlayerInteractEvent.RightClickBlock.class, Clicks::outgoing);
        LegacyEvents.route(bus, PlayerInteractEvent.LeftClickBlock.class, Clicks::outgoing);
        LegacyEvents.route(bus, PlayerInteractEvent.RightClickItem.class, Clicks::outgoing);
        LegacyEvents.route(bus, PlayerInteractEvent.EntityInteract.class, Clicks::outgoing);
    }
}
