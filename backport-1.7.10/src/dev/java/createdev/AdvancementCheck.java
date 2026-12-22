package createdev;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.network.play.server.S37PacketStatistics;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.ItemInWorldManager;
import net.minecraft.stats.Achievement;
import net.minecraft.stats.StatisticsFile;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.AchievementPage;

import com.akashic.modern.advancements.ModernAdvancement;
import com.akashic.modern.core.Flattening;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.server.packs.DataFiles;
import com.akashic.modern.server.packs.DataFiles.DataFile;
import com.akashic.modern.tags.TagKey;
import com.akashic.modern.tags.TagManager;
import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;

import cpw.mods.fml.relauncher.ReflectionHelper;

/**
 * Compara os progressos do Create com os arquivos do jar oficial e os dá a um jogador. Rode duas vezes no mesmo mundo: a
 * segunda confere o que voltou do disco. Só faz sentido com o Create de verdade no jar.
 */
final class AdvancementCheck {

    private static final class Listener extends NetHandlerPlayServer {

        int chats;
        final Set<String> sent = new HashSet<>();

        Listener(MinecraftServer server, EntityPlayerMP player) {
            super(server, new NetworkManager(false), player);
        }

        @Override
        public void sendPacket(Packet packet) {
            if (packet instanceof S02PacketChat) chats++;
            if (packet instanceof S37PacketStatistics stats) for (Object stat : ((Map<?, ?>) ReflectionHelper
                .getPrivateValue(S37PacketStatistics.class, stats, "field_148976_a", "a")).keySet()) if (stat instanceof ModernAdvancement a) sent.add(a.statId);
        }
    }

    private AdvancementCheck() {}

    static EntityPlayerMP player(MinecraftServer server, int id) {
        WorldServer world = server.worldServers[0];
        EntityPlayerMP player = new EntityPlayerMP(
            server,
            world,
            new GameProfile(new UUID(7, id), "[Conquistas" + id + "]"),
            new ItemInWorldManager(world));
        player.playerNetServerHandler = new Listener(server, player);
        player.inventory.clearInventory(null, -1);
        player.addSelfToInternalCraftingInventory();
        return player;
    }

    private static Map<String, JsonObject> originals() {
        Map<String, JsonObject> found = new LinkedHashMap<>();
        for (DataFile file : DataFiles.json("advancement")) if (file.json() instanceof JsonObject o && o.has("display"))
            found.put(file.name()
                .toString(), o);
        return found;
    }

    private static boolean flag(JsonObject display, String name, boolean normal) {
        return display.has(name) ? display.get(name)
            .getAsBoolean() : normal;
    }

    static void run() {
        AchievementPage page = AchievementPage.getAchievementPage("Create");
        Prova.igual("página do Create", page != null, true);
        if (page == null) {
            Prova.resumo("progressos");
            return;
        }
        Map<String, ModernAdvancement> all = new LinkedHashMap<>();
        for (Achievement a : page.getAchievements()) all.put(a.statId, (ModernAdvancement) a);
        Map<String, JsonObject> originals = originals();
        Prova.igual("nomes dos progressos", all.keySet(), new HashSet<>(originals.keySet()));
        Set<List<Integer>> places = new HashSet<>();
        originals.forEach((id, json) -> {
            ModernAdvancement a = all.get(id);
            if (a != null) compare(id, a, json, places);
        });

        MinecraftServer server = MinecraftServer.getServer();
        restart(server, all);
        collected(server, all, originals);
        awarded(server, all);
        System.out.println("CREATEDEV progressos conferidos: " + all.size());
        Prova.resumo("progressos");
    }

    private static void compare(String id, ModernAdvancement a, JsonObject json, Set<List<Integer>> places) {
        JsonObject display = json.getAsJsonObject("display");
        String parent = json.has("parent") ? json.get("parent")
            .getAsString() : null;
        Prova.igual("anterior de " + id, a.parentAchievement == null ? null : a.parentAchievement.statId, parent);
        Prova.igual("figura de " + id, String.valueOf(Flattening.modernName(a.theItemStack)), display.getAsJsonObject("icon")
            .get("id")
            .getAsString());
        Prova.igual(
            "exibição de " + id,
            a.display(),
            new ModernAdvancement.Display(
                display.has("frame") && display.get("frame")
                    .getAsString()
                    .equals("goal"),
                flag(display, "show_toast", true),
                flag(display, "announce_to_chat", true),
                flag(display, "hidden", false)));
        for (String text : List.of("title", "description")) {
            String key = display.getAsJsonObject(text)
                .get("translate")
                .getAsString();
            Prova.igual("texto " + key, StatCollector.canTranslate(key), true);
        }
        Prova.igual("lugar de " + id + " livre", places.add(List.of(a.displayColumn, a.displayRow)), true);
        if (a.parentAchievement != null)
            Prova.igual("coluna de " + id, a.displayColumn > a.parentAchievement.displayColumn, true);
    }

    /** O que o jogador 1 tinha da outra vez que o servidor rodou. */
    private static void restart(MinecraftServer server, Map<String, ModernAdvancement> all) {
        EntityPlayerMP player = player(server, 1);
        long had = all.values()
            .stream()
            .filter(a -> a.isAwardedTo(player))
            .count();
        System.out.println("CREATEDEV progressos de antes de reiniciar: " + had);
        Prova.igual("todos ou nenhum depois de reiniciar", had == 0 || had == all.size(), true);
    }

    /** Os que se ganham juntando itens, pelo mesmo caminho do jogador. */
    @SuppressWarnings("unchecked")
    private static void collected(MinecraftServer server, Map<String, ModernAdvancement> all,
        Map<String, JsonObject> originals) {
        int next = 1000 + (int) (System.currentTimeMillis() / 1000 % 1000000);
        for (var entry : originals.entrySet()) {
            JsonObject criteria = entry.getValue()
                .getAsJsonObject("criteria");
            List<ItemStack> wanted = new ArrayList<>();
            boolean items = true;
            for (var criterion : criteria.entrySet()) {
                JsonObject c = criterion.getValue()
                    .getAsJsonObject();
                if (!c.get("trigger")
                    .getAsString()
                    .equals("minecraft:inventory_changed")) {
                    items = false;
                    continue;
                }
                if (!c.has("conditions")) continue;
                String item = c.getAsJsonObject("conditions")
                    .getAsJsonArray("items")
                    .get(0)
                    .getAsJsonObject()
                    .get("items")
                    .getAsString();
                wanted.add(
                    item.startsWith("#")
                        ? TagManager.stacks((TagKey<Item>) (Object) TagKey.create(Registries.ITEM, new ResourceLocation(item.substring(1))))
                            .getFirst()
                            .copy()
                        : Flattening.item(new ResourceLocation(item)).copy());
            }
            ModernAdvancement a = all.get(entry.getKey());
            if (!items || a == null) continue;
            EntityPlayerMP player = player(server, next++);
            Prova.igual(a.statId + " antes de pegar algo", a.isAwardedTo(player), false);
            if (!wanted.isEmpty()) {
                take(player, new ItemStack(net.minecraft.init.Blocks.dirt));
                Prova.igual(a.statId + " com um item qualquer", a.isAwardedTo(player), false);
            } else wanted.add(new ItemStack(net.minecraft.init.Blocks.dirt));
            for (int i = 0; i < wanted.size(); i++) {
                Prova.igual(a.statId + " antes do item " + (i + 1), a.isAwardedTo(player), false);
                // O que já foi juntado tem de ficar no arquivo, mesmo que o item vá embora.
                StatisticsFile stats = player.func_147099_x();
                stats.func_150883_b();
                stats.func_150882_a();
                player.inventory.clearInventory(null, -1);
                player.inventoryContainer.detectAndSendChanges();
                take(player, wanted.get(i));
            }
            Prova.igual(a.statId + " com os itens", a.isAwardedTo(player), true);
        }
    }

    private static void take(EntityPlayerMP player, ItemStack stack) {
        player.inventory.addItemStackToInventory(stack.copy());
        player.inventoryContainer.detectAndSendChanges();
    }

    /** Os que o código do mod dá: uma vez só, com o aviso no chat apenas de quem tem, e guardados no disco. */
    @SuppressWarnings("unchecked")
    private static void awarded(MinecraftServer server, Map<String, ModernAdvancement> all) {
        EntityPlayerMP player = player(server, 1);
        StatisticsFile stats = player.func_147099_x();
        Listener listener = (Listener) player.playerNetServerHandler;
        server.getConfigurationManager().playerEntityList.add(player);
        try {
            for (ModernAdvancement a : all.values()) {
                boolean had = a.isAwardedTo(player);
                listener.chats = 0;
                a.award(player);
                Prova.igual("ganhar " + a.statId, a.isAwardedTo(player), true);
                Prova.igual("avisos no chat de " + a.statId, listener.chats, !had && a.display()
                    .announce() ? 1 : 0);
                a.award(player);
                Prova.igual("ganhar duas vezes " + a.statId, stats.writeStat(a), 1);
                Prova.igual("avisos repetidos de " + a.statId, listener.chats <= 1, true);
            }
            stats.func_150884_b(player);
            Prova.igual("progressos enviados ao cliente", listener.sent, all.keySet());
        } finally {
            server.getConfigurationManager().playerEntityList.remove(player);
        }
        stats.func_150883_b();
        stats.func_150882_a();
        for (ModernAdvancement a : all.values())
            Prova.igual(a.statId + " depois de salvar", a.isAwardedTo(player), true);
    }
}
