package createdev;

import java.util.ArrayDeque;
import java.util.Queue;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;

import com.akashic.modern.core.Holder;
import com.akashic.modern.world.effect.MobEffectInstances;
import com.akashic.modern.world.effect.MobEffects;
import com.akashic.modern.world.entity.ai.attributes.AttributeModifier;
import com.akashic.modern.world.entity.ai.attributes.Attributes;
import com.google.common.collect.ImmutableMultimap;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** Confere dos dois lados o alcance da mão, com e sem um modificador como o da garra extensora, e os efeitos. */
public class ReachScene {

    private static final AttributeModifier LONG_ARM = new AttributeModifier(
        new ResourceLocation("createdev:long_arm"),
        3,
        AttributeModifier.Operation.ADD_VALUE);
    private static final int FAR = 7;

    private final Minecraft mc = Minecraft.getMinecraft();
    private final Queue<Runnable> steps = new ArrayDeque<>();
    private int waiting;
    private boolean started;
    private int x;
    private int z;
    private int good;
    private int bad;

    ReachScene() {
        step(30, this::build);
        step(20, () -> {
            level().setBlock(x, 5, z - FAR, Blocks.stone);
            check(reach() == 5 && serverReach() == 5, "criativo alcança 5: " + reach() + " e " + serverReach());
            check(range() == 5 && serverRange() == 5, "atributo no criativo: " + range() + " e " + serverRange());
            server().setGameType(WorldSettings.GameType.SURVIVAL);
        });
        step(10, () -> {
            check(reach() == 4.5F && serverReach() == 5, "sobrevivência: " + reach() + " e " + serverReach());
            check(range() == 4.5 && serverRange() == 4.5, "atributo na sobrevivência: " + range() + " e " + serverRange());
            check(!aimsAtBlock(), "não mira um bloco a " + FAR);
            server().getAttributes()
                .addTransientAttributeModifiers(ImmutableMultimap.of(Attributes.BLOCK_INTERACTION_RANGE, LONG_ARM));
        });
        step(10, () -> {
            check(reach() == 7.5F && serverReach() == 8, "com o modificador: " + reach() + " e " + serverReach());
            check(aimsAtBlock(), "mira o bloco a " + FAR);
            KeyBinding.onTick(mc.gameSettings.keyBindUseItem.getKeyCode());
        });
        step(10, () -> {
            check(level().getBlock(x, 5, z - FAR + 1) == Blocks.planks, "o servidor aceitou pôr o bloco lá");
            server().getAttributes()
                .removeAttributeModifiers(ImmutableMultimap.of(Attributes.BLOCK_INTERACTION_RANGE, LONG_ARM));
        });
        step(10, () -> {
            check(reach() == 4.5F && !aimsAtBlock(), "voltou ao normal: " + reach());
            server().addEffect(MobEffectInstances.of(MobEffects.BLINDNESS, 200, 0, false, false));
            server().addEffect(MobEffectInstances.of(MobEffects.GLOWING, 200, 1, false, false));
        });
        step(5, () -> {
            check(mc.thePlayer.hasEffect(MobEffects.BLINDNESS), "cegueira chegou ao cliente");
            check(mc.thePlayer.hasEffect(MobEffects.GLOWING), "o efeito do port chegou ao cliente");
            check(
                amplifier(MobEffects.GLOWING) == 1 && duration(MobEffects.GLOWING) > 180,
                "nível e tempo: " + amplifier(MobEffects.GLOWING) + " e " + duration(MobEffects.GLOWING));
            check(swirls() == 0, "sem partículas quando nenhum efeito as mostra: " + swirls());
            server().addEffect(MobEffectInstances.of(MobEffects.DIG_SPEED, 40, 0, false, true));
        });
        step(5, () -> check(swirls() == Potion.digSpeed.getLiquidColor(), "só a cor do que se mostra: " + swirls()));
        step(50, () -> {
            check(!mc.thePlayer.hasEffect(MobEffects.DIG_SPEED) && swirls() == 0, "o curto acabou");
            server().curePotionEffects(new ItemStack(Items.milk_bucket));
        });
        step(5, () -> check(
            !mc.thePlayer.hasEffect(MobEffects.BLINDNESS) && !mc.thePlayer.hasEffect(MobEffects.GLOWING),
            "o leite tirou os dois"));
        step(5, () -> {
            System.out.println("CREATEDEV alcance e efeitos: " + good + " certas, " + bad + " erradas");
            FMLCommonHandler.instance()
                .exitJava(0, false);
        });
    }

    private void build() {
        WorldServer world = level();
        world.setWorldTime(6000);
        world.getGameRules()
            .setOrCreateGameRule("doMobSpawning", "false");
        x = (int) Math.floor(server().posX);
        z = (int) Math.floor(server().posZ);
        server().inventory.setInventorySlotContents(0, new ItemStack(Blocks.planks, 8));
        server().playerNetServerHandler.setPlayerLocation(x + 0.5, 4, z + 0.5, 180, 0);
    }

    private float reach() {
        return mc.playerController.getBlockReachDistance();
    }

    private double serverReach() {
        return server().theItemInWorldManager.getBlockReachDistance();
    }

    private double range() {
        return mc.thePlayer.getAttributeValue(Attributes.BLOCK_INTERACTION_RANGE);
    }

    private double serverRange() {
        return server().getAttributeValue(Attributes.BLOCK_INTERACTION_RANGE);
    }

    private boolean aimsAtBlock() {
        MovingObjectPosition hit = mc.objectMouseOver;
        return hit != null && hit.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK && hit.blockZ == z - FAR;
    }

    private int swirls() {
        return mc.thePlayer.getDataWatcher()
            .getWatchableObjectInt(7);
    }

    private int amplifier(Holder<Potion> effect) {
        PotionEffect found = mc.thePlayer.getEffect(effect);
        return found == null ? -1 : found.getAmplifier();
    }

    private int duration(Holder<Potion> effect) {
        PotionEffect found = mc.thePlayer.getEffect(effect);
        return found == null ? -1 : found.getDuration();
    }

    private static WorldServer level() {
        return MinecraftServer.getServer().worldServers[0];
    }

    private static EntityPlayerMP server() {
        return (EntityPlayerMP) level().playerEntities.get(0);
    }

    private void check(boolean ok, String what) {
        if (ok) good++;
        else bad++;
        System.out.println("CREATEDEV " + (ok ? "certo  " : "ERRADO ") + what);
    }

    private void step(int delay, Runnable action) {
        steps.add(() -> waiting = delay);
        steps.add(action);
    }

    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!started) {
            if (!(mc.currentScreen instanceof GuiMainMenu)) return;
            started = true;
            mc.gameSettings.pauseOnLostFocus = false;
            mc.gameSettings.renderDistanceChunks = 4;
            mc.launchIntegratedServer(
                "al" + System.currentTimeMillis(),
                "al",
                new WorldSettings(1, WorldSettings.GameType.CREATIVE, false, false, WorldType.FLAT));
            return;
        }
        if (mc.theWorld == null || mc.thePlayer == null || mc.currentScreen != null) return;
        if (waiting > 0 && --waiting > 0) return;
        Runnable next = steps.poll();
        if (next == null) return;
        try {
            next.run();
        } catch (RuntimeException | LinkageError e) {
            check(false, "passo interrompido: " + e);
            e.printStackTrace();
        }
    }
}
